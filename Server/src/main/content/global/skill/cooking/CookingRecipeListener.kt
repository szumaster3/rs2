package content.global.skill.cooking

import content.data.Quests
import core.api.*
import core.game.dialogue.SkillDialogueHandler
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.impl.PulseType
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillPulse
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.tools.RandomFunction
import shared.consts.Animations
import shared.consts.Items
import kotlin.math.min

/**
 * Handles cooking recipes.
 */
class CookingRecipeListener : InteractionListener {

    private val cakeIngredients = intArrayOf(Items.EGG_1944, Items.BUCKET_OF_MILK_1927, Items.POT_OF_FLOUR_1933)
    private val fishcakeIngredients = intArrayOf(Items.BREADCRUMBS_7515, Items.GROUND_COD_7528, Items.GROUND_KELP_7517, Items.GROUND_CRAB_MEAT_7527)

    override fun defineListeners() {
        onUseWith(IntType.SCENERY, RAW_FOODS, *COOKING_SCENERY_IDS) { player, used, with ->
            val item = used.asItem()
            val obj = with.asScenery()
            val isRange = isBakingRange(obj)

            when (item.id) {
                Items.RAW_BEEF_2132, Items.RAW_BEAR_MEAT_2136 -> {
                    if (isRange) {
                        player.dialogueInterpreter.open(CookingDialogue(item.id, Items.SINEW_9436, true, obj, item.id))
                        return@onUseWith true
                    }
                }

                Items.BREAD_DOUGH_2307, Items.PITTA_DOUGH_1863, Items.UNCOOKED_CAKE_1889 -> {
                    if (!isBakingRange(obj)) {
                        sendMessage(player, "You need to cook this on a range.")
                        return@onUseWith false
                    }
                }

                Items.BARLEY_6006 -> {
                    if (!isRange) {
                        sendMessage(player, "You need to cook this on a range.")
                        return@onUseWith false
                    }
                }

                Items.BOWL_OF_WATER_1921 -> {
                    cook(player, obj, Items.BOWL_OF_WATER_1921, Items.BOWL_OF_HOT_WATER_4456, 1)
                    return@onUseWith true
                }

                Items.CUP_OF_WATER_4458 -> {
                    cook(player, obj, Items.CUP_OF_WATER_4458, Items.CUP_OF_HOT_WATER_4460, 1)
                    return@onUseWith true
                }
            }

            if (amountInInventory(player, item.id) > 1) {
                player.dialogueInterpreter.open(CookingDialogue(item.id, obj))
            } else {
                val product =
                    if (Cookable.intentionalBurn(item.id)) {
                        Cookable.getIntentionalBurn(item.id).id
                    } else {
                        recipeFor(player, item.id)?.cooked ?: return@onUseWith false
                    }

                cook(player, obj, item.id, product, 1)
            }
            return@onUseWith true
        }

        for (index in fishcakeIngredients.indices) {
            for (other in index + 1 until fishcakeIngredients.size) {
                onUseWith(IntType.ITEM, fishcakeIngredients[index], fishcakeIngredients[other]) { player, _, _ ->
                    if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true
                    if (!hasLevelDyn(player, Skills.COOKING, 31)) {
                        sendMessage(player, "You need a Cooking level of at least 31 to make a fishcake.")
                        return@onUseWith true
                    }
                    if (fishcakeIngredients.any { !inInventory(player, it) }) {
                        sendMessage(player, "You need breadcrumbs, ground cod, ground kelp and ground crab meat to make a fishcake.")
                        return@onUseWith true
                    }
                    if (player.inventory.remove(*fishcakeIngredients.map { Item(it) }.toTypedArray())) {
                        addItem(player, Items.RAW_FISHCAKE_7529)
                        sendMessage(player, "You mix the ingredients to make a raw fishcake.")
                        delayClock(player, Clocks.SKILLING, 2)
                    }
                    return@onUseWith true
                }
            }
        }


        /*
         * Handles create single-ingredient recipes.
         */

        CookingRecipe.values().forEach { recipe ->
            onUseWith(IntType.ITEM, recipe.ingredientID, recipe.secondaryID) { player, used, with ->
                if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true

                if (!hasLevelDyn(player, Skills.COOKING, recipe.requiredLevel)) {
                    sendMessage(player, "You need a Cooking level of at least ${recipe.requiredLevel} to make this.")
                    return@onUseWith true
                }

                if (recipe.requiresKnife && !inInventory(player, Items.KNIFE_946)) {
                    sendMessage(player, "You need a knife to prepare this.")
                    return@onUseWith true
                }

                if (recipe.ingredientID == Items.CHEESE_1985 && recipe.secondaryID == Items.BAKED_POTATO_6701) {
                    sendMessage(player, "You must add butter to the baked potato before adding toppings.")
                    return@onUseWith true
                }

                val ingredientAmount = amountInInventory(player, recipe.ingredientID)
                val secondaryAmount = amountInInventory(player, recipe.secondaryID)
                val maxAmount = min(ingredientAmount, secondaryAmount)

                if (maxAmount <= 0) {
                    sendMessage(player, "You do not have the required ingredients to make this.")
                    return@onUseWith true
                }

                if (maxAmount == 1) {
                    if (!player.inventory.remove(Item(recipe.ingredientID), Item(recipe.secondaryID))) return@onUseWith true
                    addItemOrDrop(player, recipe.productID)
                    recipe.returnsContainer?.let { addItemOrDrop(player, it) }
                    recipe.xpReward?.let { rewardXP(player, Skills.COOKING, it) }
                    recipe.message?.let { sendMessage(player, it) }
                } else {
                    val handler = object : SkillDialogueHandler(player, SkillDialogue.ONE_OPTION, Item(recipe.productID)) {
                        override fun create(amount: Int, index: Int) {
                            val count = amount.coerceAtMost(getAll(index))
                            if (count < 1) return
                            player.pulseManager.run(object : SkillPulse<Item?>(player, Item(recipe.productID)) {
                                private var remaining = count
                                private var tick = 0

                                override fun checkRequirements(): Boolean {
                                    val hasIngredient = inInventory(player, recipe.ingredientID)
                                    val hasSecondary = inInventory(player, recipe.secondaryID)
                                    val hasKnife = !recipe.requiresKnife || inInventory(player, Items.KNIFE_946)
                                    return remaining > 0 && hasIngredient && hasSecondary && hasKnife &&
                                        hasLevelDyn(player, Skills.COOKING, recipe.requiredLevel)
                                }

                                override fun animate() {}

                                override fun reward(): Boolean {
                                    if (tick < 2) {
                                        tick++
                                        return false
                                    }

                                    if (!player.inventory.remove(Item(recipe.ingredientID), Item(recipe.secondaryID))) return true
                                    addItemOrDrop(player, recipe.productID)
                                    recipe.returnsContainer?.let { addItemOrDrop(player, it) }
                                    recipe.xpReward?.let { rewardXP(player, Skills.COOKING, it) }
                                    recipe.message?.let { sendMessage(player, it) }

                                    remaining--
                                    tick = 0
                                    delayClock(player, Clocks.SKILLING, 2)
                                    return remaining <= 0
                                }
                            })
                        }

                        override fun getAll(index: Int): Int {
                            val ingredientAmount = amountInInventory(player, recipe.ingredientID)
                            val secondaryAmount = amountInInventory(player, recipe.secondaryID)
                            return min(ingredientAmount, secondaryAmount)
                        }
                    }

                    handler.open()
                }

                return@onUseWith true
            }
        }


        /*
         * Handles create ugthanki kebab.
         */

        onUseWith(IntType.ITEM, Items.PITTA_BREAD_1865, Items.KEBAB_MIX_1881) { player, _, _ ->
            handleSpecialRecipe(player)
            return@onUseWith true
        }

        /*
         * Handles create a cake.
         */

        onUseWith(IntType.ITEM, Items.CAKE_TIN_1887, *cakeIngredients) { player, _, _ ->
            if (!hasLevelDyn(player, Skills.COOKING, 40)) {
                sendDialogue(player, "You need a Cooking level of at least 40 to make this cake.")
                return@onUseWith true
            }

            if (!inInventory(player, Items.CAKE_TIN_1887) || cakeIngredients.any { !inInventory(player, it) }) {
                sendMessage(player, "You don't have all the ingredients to make a cake.")
                return@onUseWith true
            }

            if (!player.inventory.remove(Item(Items.CAKE_TIN_1887), *cakeIngredients.map { Item(it) }.toTypedArray())) {
                return@onUseWith true
            }
            addItem(player, Items.EMPTY_POT_1931, 1)
            addItem(player, Items.BUCKET_1925, 1)
            addItem(player, Items.UNCOOKED_CAKE_1889, 1)
            sendMessage(player, "You mix the milk, flour, and egg together to make a raw cake mix.")

            return@onUseWith true
        }

        /*
         * Handles create uncooked curry.
         */

        onUseWith(IntType.ITEM, Items.CURRY_LEAF_5970, Items.UNCOOKED_STEW_2001) { player, _, _ ->
            if (!hasLevelDyn(player, Skills.COOKING, 60)) {
                sendDialogue(player, "You need a Cooking level of at least 60 to make that.")
                return@onUseWith true
            }

            val requiredAmount = 3
            val amount = amountInInventory(player, Items.CURRY_LEAF_5970)

            if (amount < requiredAmount) {
                sendMessage(player, "You need ${requiredAmount - amount} more curry leaves to mix with the stew.")
                return@onUseWith true
            }

            if (inInventory(player, Items.UNCOOKED_STEW_2001) &&
                player.inventory.remove(Item(Items.CURRY_LEAF_5970, requiredAmount), Item(Items.UNCOOKED_STEW_2001))) {
                addItem(player, Items.UNCOOKED_CURRY_2009, 1, Container.INVENTORY)
                sendMessage(player, "You mix the curry leaves with the stew.")
            }
            return@onUseWith true
        }

        /*
         * Handles carve the calquat fruit.
         */

        onUseWith(IntType.ITEM, Items.KNIFE_946, Items.CALQUAT_FRUIT_5980) { player, _, with ->
            val usedItem = with.asItem()
            if (removeItem(player, usedItem, Container.INVENTORY)) {
                animate(player, Animations.FARMING_KEG_SCOOP_2290)
                addItem(player, Items.CALQUAT_KEG_5769, 1, Container.INVENTORY)
                sendMessage(player, "You carve the calquat fruit into a keg.")
            }
            return@onUseWith true
        }

        /*
         * Handles cut the chocolate bar.
         */

        onUseWith(IntType.ITEM, Items.KNIFE_946, Items.CHOCOLATE_BAR_1973) { player, _, with ->
            val usedItem = with.asItem()
            if (removeItem(player, usedItem, Container.INVENTORY)) {
                animate(player, Animations.HUMAN_CHOCOLATE_FLETCHING_1989)
                addItem(player, Items.CHOCOLATE_DUST_1975, 1, Container.INVENTORY)
                sendMessage(player, "You cut the chocolate bar into chocolate dust.")
            }

            return@onUseWith true
        }
    }

    /**
     * Handles a special ugthanki kebab recipe.
     *
     * @param player The player.
     */
    private fun handleSpecialRecipe(player: Player) {
        if (!hasLevelDyn(player, Skills.COOKING, 58)) {
            sendDialogue(player, "You need a Cooking level of at least 58 to make that.")
            return
        }
        if (!inInventory(player, Items.PITTA_BREAD_1865) || !inInventory(player, Items.KEBAB_MIX_1881)) {
            sendMessage(player, "You don't have the required ingredients.")
            return
        }
        if (freeSlots(player) < 1) {
            sendMessage(player, "You don't have enough space in your inventory.")
            return
        }

        removeItem(player, Items.PITTA_BREAD_1865)
        removeItem(player, Items.KEBAB_MIX_1881)
        addItem(player, Items.BOWL_1923, 1)

        if (RandomFunction.roll(50)) {
            addItem(player, Items.UGTHANKI_KEBAB_1885)
            sendMessage(player, "Your kebab smells a bit off, but you keep it.")
        } else {
            rewardXP(player, Skills.COOKING, 40.0)
            addItem(player, Items.UGTHANKI_KEBAB_1883, 1)
            sendMessage(player, "You make a delicious ugthanki kebab.")
        }
    }

    companion object {
        private val RAW_FOODS by lazy {
            (Cookable.values().map { it.raw }.toIntArray() + intArrayOf(
                Items.COOKED_MEAT_2142,
                Items.COOKED_CHICKEN_2140,
                Items.RAW_BEEF_2132,
                Items.RAW_BEAR_MEAT_2136,
                Items.BARLEY_6006,
                Items.SEAWEED_401,
                Items.BOWL_OF_WATER_1921,
                Items.CUP_OF_WATER_4458
            )).filter { it > 0 }.distinct().toIntArray()
        }

        val COOKING_SCENERY_IDS = intArrayOf(
            // FIRES
            shared.consts.Scenery.FIRE_2732, shared.consts.Scenery.FIRE_3038, shared.consts.Scenery.FIRE_3769, shared.consts.Scenery.FIRE_3775, shared.consts.Scenery.FIRE_4265, shared.consts.Scenery.FIRE_4266, shared.consts.Scenery.FIRE_5249, shared.consts.Scenery.FIRE_5499, shared.consts.Scenery.FIRE_5631, shared.consts.Scenery.FIRE_5632, shared.consts.Scenery.FIRE_5981, shared.consts.Scenery.FIRE_10433, shared.consts.Scenery.FIRE_11404, shared.consts.Scenery.FIRE_11405, shared.consts.Scenery.FIRE_11406, shared.consts.Scenery.FIRE_12796, shared.consts.Scenery.FIRE_13337, shared.consts.Scenery.FIRE_13881, shared.consts.Scenery.FIRE_14169, shared.consts.Scenery.FIRE_15156, shared.consts.Scenery.FIRE_20000, shared.consts.Scenery.FIRE_20001, shared.consts.Scenery.FIRE_21620, shared.consts.Scenery.FIRE_23046, shared.consts.Scenery.FIRE_25155, shared.consts.Scenery.FIRE_25156, shared.consts.Scenery.FIRE_25465, shared.consts.Scenery.FIRE_27297, shared.consts.Scenery.FIRE_29139, shared.consts.Scenery.FIRE_32099, shared.consts.Scenery.FIRE_37597, shared.consts.Scenery.FIRE_37726,

            // FIREPLACES
            shared.consts.Scenery.FIREPLACE_2724, shared.consts.Scenery.FIREPLACE_2725, shared.consts.Scenery.FIREPLACE_2726, shared.consts.Scenery.FIREPLACE_4618, shared.consts.Scenery.FIREPLACE_4650, shared.consts.Scenery.FIREPLACE_5165, shared.consts.Scenery.FIREPLACE_6093, shared.consts.Scenery.FIREPLACE_6094, shared.consts.Scenery.FIREPLACE_6095, shared.consts.Scenery.FIREPLACE_6096, shared.consts.Scenery.FIREPLACE_8712, shared.consts.Scenery.FIREPLACE_9439, shared.consts.Scenery.FIREPLACE_9440, shared.consts.Scenery.FIREPLACE_9441, shared.consts.Scenery.FIREPLACE_10824, shared.consts.Scenery.FIREPLACE_17640, shared.consts.Scenery.FIREPLACE_17641, shared.consts.Scenery.FIREPLACE_17642, shared.consts.Scenery.FIREPLACE_17643, shared.consts.Scenery.FIREPLACE_18039, shared.consts.Scenery.FIREPLACE_21795, shared.consts.Scenery.FIREPLACE_24285, shared.consts.Scenery.FIREPLACE_24329, shared.consts.Scenery.FIREPLACE_27251, shared.consts.Scenery.FIREPLACE_33498, shared.consts.Scenery.FIREPLACE_35449, shared.consts.Scenery.FIREPLACE_36815, shared.consts.Scenery.FIREPLACE_36816, shared.consts.Scenery.FIREPLACE_37426,

            // RANGES
            shared.consts.Scenery.RANGE_2728, shared.consts.Scenery.RANGE_2729, shared.consts.Scenery.RANGE_2730, shared.consts.Scenery.RANGE_2731, shared.consts.Scenery.RANGE_3039, shared.consts.Scenery.RANGE_9682, shared.consts.Scenery.RANGE_12102, shared.consts.Scenery.RANGE_14919, shared.consts.Scenery.RANGE_22713, shared.consts.Scenery.RANGE_22714, shared.consts.Scenery.RANGE_24283, shared.consts.Scenery.RANGE_24284, shared.consts.Scenery.RANGE_25730, shared.consts.Scenery.RANGE_33500, shared.consts.Scenery.RANGE_34495, shared.consts.Scenery.RANGE_34546, shared.consts.Scenery.RANGE_36973, shared.consts.Scenery.RANGE_37629, shared.consts.Scenery.RANGE_40110,

            // COOKING RANGES
            shared.consts.Scenery.COOKING_RANGE_114, shared.consts.Scenery.COOKING_RANGE_2859, shared.consts.Scenery.COOKING_RANGE_4172, shared.consts.Scenery.COOKING_RANGE_5275, shared.consts.Scenery.COOKING_RANGE_8750, shared.consts.Scenery.COOKING_RANGE_16893, shared.consts.Scenery.COOKING_RANGE_22154, shared.consts.Scenery.COOKING_RANGE_34410, shared.consts.Scenery.COOKING_RANGE_34565,

            // STOVES
            shared.consts.Scenery.STOVE_9085, shared.consts.Scenery.STOVE_9086, shared.consts.Scenery.STOVE_9087, shared.consts.Scenery.STOVE_12269, shared.consts.Scenery.GOBLIN_STOVE_25440, shared.consts.Scenery.GOBLIN_STOVE_25441,

            // OVENS
            shared.consts.Scenery.CLAY_OVEN_10377, shared.consts.Scenery.CLAY_OVEN_21302, shared.consts.Scenery.OVEN_24313, shared.consts.Scenery.SMALL_OVEN_13533, shared.consts.Scenery.LARGE_OVEN_13536, shared.consts.Scenery.STEEL_RANGE_13539, shared.consts.Scenery.FANCY_RANGE_13542,

            // FIREPITS
            shared.consts.Scenery.FIREPIT_13528, shared.consts.Scenery.FIREPIT_WITH_HOOK_13529, shared.consts.Scenery.FIREPIT_WITH_POT_13531,

            // SPECIAL
            shared.consts.Scenery.SULPHUR_VENT_9374,
        )

        private val RANGE_OBJS = setOf(shared.consts.Scenery.RANGE_2728, shared.consts.Scenery.RANGE_2729, shared.consts.Scenery.RANGE_2730, shared.consts.Scenery.RANGE_2731, shared.consts.Scenery.RANGE_3039, shared.consts.Scenery.RANGE_9682, shared.consts.Scenery.RANGE_12102, shared.consts.Scenery.RANGE_14919, shared.consts.Scenery.RANGE_22713, shared.consts.Scenery.RANGE_22714, shared.consts.Scenery.RANGE_24283, shared.consts.Scenery.RANGE_24284, shared.consts.Scenery.RANGE_25730, shared.consts.Scenery.RANGE_33500, shared.consts.Scenery.RANGE_34495, shared.consts.Scenery.RANGE_34546, shared.consts.Scenery.RANGE_36973, shared.consts.Scenery.RANGE_37629, shared.consts.Scenery.RANGE_40110, shared.consts.Scenery.COOKING_RANGE_114, shared.consts.Scenery.COOKING_RANGE_2859, shared.consts.Scenery.COOKING_RANGE_4172, shared.consts.Scenery.COOKING_RANGE_5275, shared.consts.Scenery.COOKING_RANGE_8750, shared.consts.Scenery.COOKING_RANGE_16893, shared.consts.Scenery.COOKING_RANGE_22154, shared.consts.Scenery.COOKING_RANGE_34410, shared.consts.Scenery.COOKING_RANGE_34565
        )

        /**
         * Checks whether the scenery is a cooking range or stove.
         */
        fun isBakingRange(scenery: Scenery): Boolean =
            scenery.id in RANGE_OBJS || scenery.name.contains("range", ignoreCase = true) ||
                    scenery.name.endsWith("stove", ignoreCase = true) ||
                    scenery.name.endsWith("oven", ignoreCase = true)

        /**
         * Resolves the cooking recipe available to the player.
         */
        fun recipeFor(player: Player, raw: Int): Cookable? {
            if (raw == Items.RAW_KARAMBWAN_3142 &&
                (!hasLevelDyn(player, Skills.COOKING, 30) || !isQuestComplete(player, Quests.TAI_BWO_WANNAI_TRIO.questName))) {
                return Cookable.POISON_KARAMBWAN
            }
            return Cookable.forId(raw)
        }

        @JvmStatic
        fun cook(player: Player, scenery: Scenery?, initial: Int, product: Int, amount: Int) {
            val food = Item(initial)
            val foodName = food.name.lowercase()

            val cookingPulse =
                when {
                    product == Items.SINEW_9436 -> SinewCookingPulse(player, scenery, initial, product, amount)
                    foodName.contains("pizza") -> PizzaCookingPulse(player, scenery!!, initial, product, amount)
                    foodName.contains("pie") -> PieCookingPulse(player, scenery!!, initial, product, amount)
                    Cookable.intentionalBurn(initial) -> BurnPulse(player, scenery!!, initial, product, amount)
                    else -> CookingPulse(player, scenery!!, initial, product, amount)
                }

            submitIndividualPulse(player, cookingPulse, type = PulseType.STANDARD)
        }
    }
}
