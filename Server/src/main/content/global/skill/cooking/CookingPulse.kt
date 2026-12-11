package content.global.skill.cooking

import content.data.Quests
import content.region.kandarin.west_ardougne.diary.ArdougneAchievementDiary

import core.api.*
import core.game.event.ResourceProducedEvent
import core.game.node.entity.impl.Animator
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.update.flag.context.Animation
import core.tools.RandomFunction
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Sounds

open class CookingPulse(open val player: Player, open val scenery: Scenery, open val initial: Int, open val product: Int, open var amount: Int) : Pulse() {
    private var experience = 0.0
    private var burned = false

    var properties: Cookable? = null

    override fun start() {
        properties = if (initial == Items.RAW_KARAMBWAN_3142 && product == Items.POISON_KARAMBWAN_3146) {
            Cookable.POISON_KARAMBWAN
        } else {
            Cookable.forId(initial)
        }
        if (!checkRequirements()) {
            stop()
            return
        }
        super.start()
        if (cook(player, scenery, properties != null && burned, initial, product)) {
            amount--
        } else {
            stop()
        }
    }

    override fun pulse(): Boolean {
        if (amount < 1 || !checkRequirements()) {
            return true
        }
        return reward()
    }

    fun animate() {
        player.animate(getAnimation(scenery))
    }

    open fun checkRequirements(): Boolean {
        this.experience = 0.0
        if (amount < 1 || !scenery.isActive || !inInventory(player, initial)) return false
        if (initial == Items.BREAD_DOUGH_2307 || initial == Items.PITTA_DOUGH_1863 || initial == Items.UNCOOKED_CAKE_1889) {
            if (!CookingRecipeListener.isBakingRange(scenery)) {
                sendMessage(player, "You need to cook this on a range.")
                return false
            }
            if (initial == Items.UNCOOKED_CAKE_1889 && freeSlots(player) < 1) {
                sendMessage(player, "You need a free inventory slot for the cake tin.")
                return false
            }
        }
        if (initial == Items.UNCOOKED_EGG_7076 || initial == Items.CHOPPED_ONION_1871 || initial == Items.SLICED_MUSHROOMS_7080 || initial == Items.BARLEY_6006) {
            if (!CookingRecipeListener.isBakingRange(scenery)) {
                sendMessage(player, "You need to cook this on a range.")
                return false
            }
        }
        if ((initial == Items.SPIDER_ON_STICK_6293 || initial == Items.SPIDER_ON_SHAFT_6295) &&
            !scenery.name.contains("fire", ignoreCase = true)) {
            sendMessage(player, "You need to roast this over a fire.")
            return false
        }
        if (initial == Items.RAW_KARAMBWAN_3142 && product == Items.COOKED_KARAMBWAN_3144 &&
            !isQuestComplete(player, Quests.TAI_BWO_WANNAI_TRIO.questName)) {
            sendMessage(player, "You have not learned how to cook karambwan properly.")
            return false
        }
        if (properties != null) {
            if (scenery.id == LUMBRIDGE_RANGE && !isQuestComplete(player, Quests.COOKS_ASSISTANT.questName)) {
                sendDialogue(player, "That requires completion of the Cook's Assistant quest in order to use it.")
                return false
            }

            val cookingLevel = getDynLevel(player, Skills.COOKING)
            if (cookingLevel < properties!!.level) {
                sendDialogue(player, "You need a Cooking level of " + properties!!.level + " to cook this.")
                return false
            }

            this.experience = properties!!.experience
            this.burned = isBurned(player, scenery, initial)
        }
        return true
    }

    open fun reward(): Boolean {
        if (delay == 1) {
            val delay = if (CookingRecipeListener.isBakingRange(scenery)) 5 else 4
            setDelay(delay)
            return false
        }

        if (cook(player, scenery, burned, initial, product)) {
            amount--
        } else {
            return true
        }
        return amount < 1
    }

    open fun isBurned(player: Player, scenery: Scenery, food: Int): Boolean {
        val hasGauntlets = player.equipment.contains(Items.COOKING_GAUNTLETS_775, 1)
        val effectiveCookingLevel = player.getSkills().getLevel(Skills.COOKING)

        val item = if (food == Items.RAW_KARAMBWAN_3142 && product == Items.POISON_KARAMBWAN_3146) {
            Cookable.POISON_KARAMBWAN
        } else {
            Cookable.forId(food)!!
        }
        if (item == Cookable.RAW_OOMLIE) return true
        if (item.cooked == item.burnt) return false
        val isFire = scenery.name.lowercase().contains("fire")
        if (item == Cookable.BAKED_POTATO && !CookingRecipeListener.isBakingRange(scenery)) return true
        val surfaceStopBurning = when {
            scenery.id == LUMBRIDGE_RANGE -> item.lumbridgeStopBurning
            isFire -> item.stopBurning
            else -> item.rangeStopBurning
        }
        val stopBurning = if (hasGauntlets) item.gauntletStopBurning ?: surfaceStopBurning else surfaceStopBurning
        if (stopBurning != null && effectiveCookingLevel >= stopBurning) return false
        if (item == Cookable.ROCKTAIL && hasGauntlets) {
            val burnChance = 45.0 / 6145.0 * 100.0 * (95 - effectiveCookingLevel).coerceIn(0, 2) / 2.0
            return RandomFunction.randomDouble(100.0) < burnChance
        }
        val low: Int
        val high: Int

        val gauntletValues = if (hasGauntlets) Cookable.gauntletValues[food] else null
        if (gauntletValues != null) {
            low = gauntletValues[0]
            high = gauntletValues[1]
        } else if (scenery.id == LUMBRIDGE_RANGE) {
            val rangeItem = item
            val successValues = Cookable.lumbridgeRangeValues[food]
            low = successValues?.get(0) ?: rangeItem.lowRange
            high = successValues?.get(1) ?: rangeItem.highRange
        } else {
            low = if (isFire) item.low else item.lowRange
            high = if (isFire) item.high else item.highRange
        }
        val chance = RandomFunction.getSkillSuccessChance(low.toDouble(), high.toDouble(), effectiveCookingLevel)
        val rolls = (chance * 256 / 100).toInt()
        val successRolls = if (stopBurning != null || item == Cookable.ROCKTAIL || item == Cookable.CAVEFISH) {
            rolls.coerceAtMost(255)
        } else {
            rolls
        }
        return RandomFunction.random(256) >= successRolls
    }

    open fun cook(player: Player, sceneryId: Scenery?, burned: Boolean, initial: Int, product: Int): Boolean {
        val initialItem = Item(initial)
        val productItem = Item(product)
        if (player.inventory.remove(initialItem)) {
            animate()
            if (!burned) {
                val produced = player.inventory.add(productItem)
                if (produced && product == Items.SINEW_9436 && (initial == Items.RAW_BEEF_2132 || initial == Items.RAW_BEAR_MEAT_2136)) {
                    ArdougneAchievementDiary.makeRuneCrossbowFromScratch(player, product, scenery.location, initial)
                }
                player.dispatch(ResourceProducedEvent(productItem.id, 1, sceneryId!!, initialItem.id))
                player.getSkills().addExperience(Skills.COOKING, experience, true)
            } else {
                val burntItem = Cookable.getBurnt(initial)
                player.dispatch(
                    ResourceProducedEvent(
                        itemId = burntItem.id,
                        amount = 1,
                        source = sceneryId!!,
                        original = initialItem.id,
                    ),
                )
                player.inventory.add(burntItem)
            }
            when (initial) {
                Items.SKEWERED_CHOMPY_7230, Items.SKEWERED_RABBIT_7224, Items.SKEWERED_BIRD_MEAT_9984, Items.SKEWERED_BEAST_9992 ->
                    if (RandomFunction.random(15) == 5) {
                        sendMessage(player, "Your iron spit seems to have broken in the process.")
                    } else {
                        addItemOrDrop(player, Items.IRON_SPIT_7225)
                    }
            }
            if (initial == Items.UNCOOKED_CAKE_1889 && !player.inventory.add(Item(Items.CAKE_TIN_1887))) {
                GroundItemManager.create(Item(Items.CAKE_TIN_1887), player)
            }
            getMessage(initialItem, productItem, burned)?.let { sendMessage(player, it) }
            playAudio(player, Sounds.FRY_2577)
            return true
        }
        return false
    }

    open fun getMessage(food: Item, product: Item, burned: Boolean): String {
        // Handle soda ash special case
        if (product.id == Items.SODA_ASH_1781 && (food.id == Items.SEAWEED_401 || food.id == Items.SWAMP_WEED_10978)) {
            return "You burn the ${food.name.lowercase()} into soda ash."
        }

        if (product.id == Items.BARLEY_MALT_6008) {
            return "The barley roasts into barley malt."
        }

        // Handle boiling water
        if (product.id == Items.BOWL_OF_HOT_WATER_4456 || product.id == Items.CUP_OF_HOT_WATER_4460) {
            return if (burned) "You accidentally let the water boil over." else "You boil the water."
        }

        // Handle intentional burn
        if (Cookable.intentionalBurn(food.id)) {
            return "You deliberately burn the nicely cooked meat."
        }

        if (burned && food.id != Items.RAW_OOMLIE_2337 && product.id != Items.NETTLE_TEA_4239) {
            return "You accidentally burn some ${food.name.replace("Raw ", "").lowercase()}."
        }

        // Handle product-specific messages.
        when (product.id) {
            Items.BURNT_OOMLIE_2426 -> return "The meat is far too delicate to cook like this. Perhaps you should wrap something around it to protect it from the heat."
            Items.BURNT_OOMLIE_WRAP_2345 -> return "The meat is far too delicate to cook like this. Perhaps you should wrap something around it to protect it from the heat."
            Items.BURNT_PIE_2329 -> return "You accidentally burn the pie."
            Items.BURNT_CHOMPY_7226 -> return "You accidentally burn the skewered chompy."
            Items.RUINED_CHOMPY_2880 -> return "You accidentally burn the chompy."
            Items.NETTLE_TEA_4239 -> return if (burned) "You accidentally let the water boil over." else "You boil the water and make nettle tea."
            Items.COOKED_CHICKEN_2140 -> return "You cook some chicken."
            Items.BAKED_POTATO_6701 -> return "You successfully bake a potato."
            Items.REDBERRY_PIE_2325 -> return "You successfully bake a delicious redberry pie."
            Items.MEAT_PIE_2327 -> return "You successfully bake a tasty meat pie."
            Items.APPLE_PIE_2323 -> return "You successfully bake a traditional apple pie."
            Items.MUD_PIE_7170 -> return "You successfully bake a mucky mud pie."
            Items.SCRAMBLED_EGG_7078 -> return "You successfully scramble the egg."
        }

        // Default message
        val foodName = food.name.replace("Raw ", "").lowercase()
        return if (burned) "You accidentally burn some $foodName." else "You manage to cook some $foodName."
    }

    private fun getAnimation(scenery: Scenery): Animation =
        if (scenery.name.contains("fire", ignoreCase = true)) FIRE_ANIMATION else RANGE_ANIMATION

    companion object {
        private val RANGE_ANIMATION = Animation(Animations.HUMAN_POTTERYWHEEL_883, Animator.Priority.HIGH)
        private val FIRE_ANIMATION = Animation(Animations.HUMAN_FIRECOOKING_897, Animator.Priority.HIGH)
        private const val LUMBRIDGE_RANGE = 114
    }
}
