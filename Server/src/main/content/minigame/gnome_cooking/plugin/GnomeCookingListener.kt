package content.minigame.gnome_cooking.plugin

import content.global.skill.cooking.cookables.GnomeCooking
import content.global.skill.cooking.cookables.GnomeCooking.XP
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.update.flag.context.Animation
import shared.consts.Animations
import shared.consts.Components
import shared.consts.Items
import shared.consts.Scenery

// TODO:
//  You just need to bake these crunchies and garnish with chocolate dust to complete.

/**
 * @author Ceikry (original GnomeBattaCooker)
 * @author Ceikry (original GnomeBattaDishFiller)
 * @author Ceikry (original GnomeBattaGarnisher)
 * @author Ceikry (original GnomeBattaPrepareHandler)
 * @author Ceikry (original GnomeBowlGarnisher)
 * @author Ceikry (original CocktailCooker)
 * @author Ceikry (original CocktailFinisher)
 * @author Ceikry (original CocktailShakerHandler)
 * @author Ceikry (original PourMixerPlugin)
 * @author Ceikry (original GnomeCrunchyCooker)
 * @author Ceikry (original GnomeCrunchyGarnisher)
 * @author Ceikry (original GnomeCrunchyTrayFiller)
 */
class GnomeCookingListener : InteractionListener {

    private val cookLoc = intArrayOf(Scenery.GNOME_COOKER_17131, Scenery.RANGE_2728)

    private val recipes = GnomeCooking()

    override fun defineListeners() {
        on(Items.ALUFT_ALOFT_BOX_9477, IntType.ITEM, "check") { player, _, ->
            val jobId = player.getAttribute("$GC_BASE_ATTRIBUTE:$GC_JOB_ORDINAL", -1)
            if (jobId == -1) {
                sendDialogue(player, "You do not currently have a job.")
                return@on true
            }
            val job = GnomeCookingJob.values()[jobId]
            val item = player.getAttribute("$GC_BASE_ATTRIBUTE:$GC_NEEDED_ITEM", Item(0))
            val npcName = NPC(job.npc_id).name.lowercase()
            val itemName = item.name.lowercase()
            sendDialogueLines(
                player,
                "I need to deliver a $itemName to $npcName,",
                "who is ${job.tip}"
            )
            return@on true
        }

        on(Items.HALF_BAKED_BATTA_2249, IntType.ITEM, "prepare") { player, _ ->
            openInterface(player, Components.GNOME_RESTAURANT_BATTAS_434)
            return@on true
        }

        on(Items.HALF_BAKED_BOWL_2177, IntType.ITEM, "prepare") { player, _ ->
            openInterface(player, Components.GNOME_RESTAURANT_BOWL_435)
            return@on true
        }

        on(Items.COCKTAIL_SHAKER_2025, IntType.ITEM, "mix-cocktail") { player, _ ->
            openInterface(player, Components.GNOME_RESTAURANT_COCKTAIL_436)
            return@on true
        }

        on(Items.HALF_BAKED_CRUNCHY_2201, IntType.ITEM, "prepare") { player, _ ->
            openInterface(player, Components.GNOME_RESTAURANT_CRUNCHY_437)
            return@on true
        }

        cookLoc.forEach { loc ->
            recipes.battaCookMap.forEach { (raw, product) ->
                onUseWith(IntType.SCENERY, raw, loc) { player, _, _ ->
                    val xp = if (product == Items.TOAD_BATTA_2255) XP.BATTA_TOAD else XP.BATTA
                    cookItem(player, raw, product, xp, container = if (raw != Items.RAW_BATTA_2250) Items.BATTA_TIN_2164 else null)
                    return@onUseWith true
                }
            }
        }

        cookLoc.forEach { loc ->
            recipes.bowlCookMap.forEach { (raw, product) ->
                onUseWith(IntType.SCENERY, raw, loc) { player, _, _ ->
                    val xp = if (product == Items.TANGLED_TOADS_LEGS_2187) 155.0 else XP.BOWL
                    cookItem(player, raw, product, xp, container = if (raw != Items.RAW_GNOMEBOWL_2178) Items.GNOMEBOWL_MOULD_2166 else null)
                    return@onUseWith true
                }
            }
        }

        cookLoc.forEach { loc ->
            recipes.crunchyCookMap.forEach { (raw, product) ->
                onUseWith(IntType.SCENERY, raw, loc) { player, _, _ ->
                    val xp = if (raw == Items.RAW_CRUNCHIES_2202) XP.CRUNCHY_SPECIAL else XP.CRUNCHY
                    cookItem(player, raw, product, xp, container = if (raw != Items.RAW_CRUNCHIES_2202) Items.CRUNCHY_TRAY_2165 else null)
                    return@onUseWith true
                }
            }
        }

        recipes.equaBattasMap.forEach { (unfinished, finished) ->
            onUseWith(IntType.ITEM, Items.EQUA_LEAVES_2128, unfinished) { player, used, with ->
                if (removeBoth(player, used.asItem(), with.asItem())) {
                    addItem(player, finished)
                    rewardXP(player, Skills.COOKING, when (finished) {
                        Items.WORM_BATTA_2253 -> 34.0
                        Items.VEGETABLE_BATTA_2281 -> 36.0
                        else -> 38.0
                    })
                }
                return@onUseWith true
            }
        }

        onUseWith(IntType.ITEM, Items.GNOME_SPICE_2169, Items.UNFINISHED_BATTA_9481) { player, used, with ->
            if (removeBoth(player, used.asItem(), with.asItem())) {
                addItem(player, Items.FRUIT_BATTA_2277)
                rewardXP(player, Skills.COOKING, 30.0)
            }
            return@onUseWith true
        }

        recipes.crunchyRecipeMap.forEach { (pair, product) ->
            val (garnish, base) = pair
            onUseWith(IntType.ITEM, garnish, base) { player, _, _ ->
                if (removeBoth(player, Item(garnish), Item(base))) {
                    addItem(player, product)
                    rewardXP(player, Skills.COOKING, XP.GARNISH_CRUNCHY)
                }
                return@onUseWith true
            }
        }

        recipes.bowlRecipeMap.forEach { (pair, product) ->
            val (garnish, base) = pair
            onUseWith(IntType.ITEM, garnish, base) { player, _, _ ->
                if (removeBoth(player, Item(garnish), Item(base))) {
                    addItem(player, product)
                    rewardXP(player, Skills.COOKING, if (product == Items.WORM_HOLE_2191) 110.0 else 115.0)
                }
                return@onUseWith true
            }
        }

        cookLoc.forEach { loc ->
            recipes.cocktailMap.forEach { (raw, cooked) ->
                onUseWith(IntType.SCENERY, raw, loc) { player, _, _ ->
                    cookItem(player, raw, cooked, 0.0)
                    return@onUseWith true
                }
            }
        }

        recipes.chocolateBombBases.forEach { base ->
            onUseWith(IntType.ITEM, base, recipes.chocolateBombRecipe.first) { player, _, _ ->
                val requiredCream = Item(Items.POT_OF_CREAM_2130, 2)
                val requiredChocDust = Item(Items.CHOCOLATE_DUST_1975)
                if (!inInventory(player, requiredCream.id, requiredCream.amount) || !inInventory(player, requiredChocDust.id) || !inInventory(player, recipes.chocolateBombRecipe.first)) {
                    sendDialogueLines(player, "You need two pots of cream and chocolate dust to finish this bowl.")
                    return@onUseWith true
                }
                removeItem(player, requiredCream)
                removeItem(player, requiredChocDust)
                removeItem(player, recipes.chocolateBombRecipe.first)
                addItem(player, recipes.chocolateBombRecipe.second)
                addItemOrDrop(player, Items.EMPTY_POT_1931, 2)
                rewardXP(player, Skills.COOKING, 130.0)
                return@onUseWith true
            }
        }

        recipes.doughFillRecipeMap.forEach { (mould, product) ->
            onUseWith(IntType.ITEM, Items.GIANNE_DOUGH_2171, mould) { player, used, with ->
                if (removeBoth(player, used.asItem(), with.asItem())) {
                    addItem(player, product)
                }
                return@onUseWith true
            }
        }

        recipes.mixerMap.forEach { (mixerId, data) ->
            on(mixerId, IntType.ITEM, "pour") { player, node ->
                if (!inInventory(player, Items.COCKTAIL_GLASS_2026)) {
                    sendDialogue(player, "You need a glass to pour this into.")
                    return@on true
                }

                for (reqId in data.requiredItems) {
                    if (!inInventory(player, reqId)) {
                        sendDialogue(player, "You don't have the garnishes for this.")
                        return@on true
                    }
                }

                if (!inInventory(player, node.id)) return@on true
                for (reqId in data.requiredItems) removeItem(player, reqId)
                removeItem(player, node.asItem())
                removeItem(player, Items.COCKTAIL_GLASS_2026)
                addItem(player, data.productId)
                addItem(player, Items.COCKTAIL_SHAKER_2025)
                return@on true
            }
        }

        recipes.finishCocktails.forEach { (unfinishedId, data) ->
            val (finishedId, requiredItems) = data
            on(unfinishedId, IntType.ITEM, "add-ingreds") { player, node ->
                var hasAll = true
                for (item in requiredItems) {
                    if (!inInventory(player, item)) {
                        hasAll = false
                        break
                    }
                }

                if (!hasAll) {
                    sendDialogue(player, "You don't have the ingredients for this.")
                    return@on true
                }

                if (!inInventory(player, node.id)) return@on true
                for (item in requiredItems) removeItem(player, item)
                removeItem(player, node.asItem())
                addItem(player, finishedId)
                if (Items.POT_OF_CREAM_2130 in requiredItems) addItemOrDrop(player, Items.EMPTY_POT_1931)
                return@on true
            }
        }

    }

    private fun cookItem(player: Player, rawId: Int, productId: Int, xp: Double, container: Int? = null) {
        if (!removeItem(player, rawId)) return
        player.animate(Animation(Animations.HUMAN_POTTERYWHEEL_883))
        addItem(player, productId)
        if (container != null) addItemOrDrop(player, container)
        if (xp > 0.0) rewardXP(player, Skills.COOKING, xp)
    }

    private fun removeBoth(player: Player, a: Item, b: Item): Boolean {
        val inv = player.inventory
        if (!inv.contains(a.id, a.amount) || !inv.contains(b.id, b.amount)) return false
        return inv.remove(a) && inv.remove(b)
    }
}
