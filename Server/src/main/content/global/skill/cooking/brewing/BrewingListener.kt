package content.global.skill.cooking.brewing

import core.api.*
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Items
import shared.consts.Scenery


const val KeladgrimRegion = 11679
const val PortPhasmatysRegion = 14747

val regionToVarbitMap = mapOf(
    PortPhasmatysRegion to BrewingVat.PORT_PHAS,
    KeladgrimRegion to BrewingVat.KELDAGRIM
)

class BrewingListener : InteractionListener {

    private val aleIngredientsId = BrewProduct.getIngredients()

    private val vatsNeedingYeast = intArrayOf(
        Scenery.FERMENTING_VAT_7444,
        Scenery.FERMENTING_VAT_7449,
        Scenery.FERMENTING_VAT_7454,
        Scenery.FERMENTING_VAT_7459,
        Scenery.FERMENTING_VAT_7464,
        Scenery.FERMENTING_VAT_7469,
        Scenery.FERMENTING_VAT_7474,
        Scenery.FERMENTING_VAT_7479,
        Scenery.FERMENTING_VAT_7484,
        Scenery.FERMENTING_VAT_7489,
        Scenery.FERMENTING_VAT_8871
    )

    private val vatStates = intArrayOf(
        Scenery.FERMENTING_VAT_7437,
        Scenery.FERMENTING_VAT_7438,
        Scenery.FERMENTING_VAT_7441,
        *(Scenery.FERMENTING_VAT_7444..Scenery.FERMENTING_VAT_7493).toList().toIntArray(),
        Scenery.FERMENTING_VAT_7439,
        Scenery.FERMENTING_VAT_7440,
        *(Scenery.FERMENTING_VAT_8871..Scenery.FERMENTING_VAT_8874).toList().toIntArray()
    )

    private val drainBarrels = intArrayOf(
        Scenery.BARREL_7408,
        Scenery.BARREL_7409,
        Scenery.BARREL_7410,
    )

    private val barrels = intArrayOf(
        Scenery.KELDA_STOUT_8870,
        Scenery.DWARVEN_STOUT_7411,
        Scenery.ASGARNIAN_ALE_7413,
        Scenery.GREENMANS_ALE_7415,
        Scenery.WIZARDS_MIND_BOMB_7417,
        Scenery.DRAGON_BITTER_7419,
        Scenery.MOONLIGHT_MEAD_7421,
        Scenery.AXEMANS_FOLLY_7423,
        Scenery.CHEFS_DELIGHT_7425,
        Scenery.SLAYERS_RESPITE_7427,
        Scenery.CIDER_7429,
        Scenery.MATURE_DWARVEN_STOUT_7412,
        Scenery.MATURE_ASGARNIAN_ALE_7414,
        Scenery.MATURE_GREENMANS_ALE_7416,
        Scenery.MATURE_WIZARDS_MIND_BOMB_7418,
        Scenery.MATURE_DRAGON_BITTER_7420,
        Scenery.MATURE_MOONLIGHT_MEAD_7422,
        Scenery.MATURE_AXEMANS_FOLLY_7424,
        Scenery.MATURE_CHEFS_DELIGHT_7426,
        Scenery.MATURE_SLAYERS_RESPITE_7428,
        Scenery.MATURE_CIDER_7430
    )

    override fun defineListeners() {

        /*
         * Handles filling an empty fermenting vat with water using buckets.
         */

        onUseWith(SCENERY, Items.BUCKET_OF_WATER_1929, Scenery.FERMENTING_VAT_7437) { player, _, _ ->
            getVat(player).addWater()
            return@onUseWith true
        }

        /*
         * Handles filling an empty vat with apple mush.
         */

        onUseWith(SCENERY, Items.APPLE_MUSH_5992, Scenery.FERMENTING_VAT_7437) { player, used, _ ->
            getVat(player).addIngredient(used as Item)
            return@onUseWith true
        }

        /*
         * Handles adding barley malt to a water-filled fermenting vat.
         */

        onUseWith(SCENERY, Items.BARLEY_MALT_6008, Scenery.FERMENTING_VAT_7438) { player, _, _ ->
            getVat(player).addMalt()
            return@onUseWith true
        }

        /*
         * Handles adding "The Stuff" to a partially prepared fermenting vat.
         */

        onUseWith(SCENERY, Items.THE_STUFF_8988, *vatStates) { player, _, _ ->
            if (inInventory(player, Items.THE_STUFF_8988, 1)) {
                getVat(player).addTheStuff()
            }
            return@onUseWith true
        }

        /*
         * Handles adding brewing ingredients to fermenting vats.
         */

        onUseWith(SCENERY, aleIngredientsId, Scenery.FERMENTING_VAT_7441) { player, used, _ ->

            if (used.id == Items.APPLE_MUSH_5992) {
                sendDialogue(player, "Apple mush needs to be added to an empty vat.")
                return@onUseWith false
            }

            if (used.id == Items.KELDA_HOPS_6113 && player.location.regionId != KeladgrimRegion) {
                sendMessage(player, "Nothing interesting happens.")
                return@onUseWith false
            }

            if (used.id == Items.KELDA_HOPS_6113 && player.location.regionId == KeladgrimRegion) {
                KeldaBypasses.keldaAddHops(player)
                return@onUseWith true
            }

            getVat(player).addIngredient(used as Item)
            return@onUseWith true
        }

        /*
         * Handles adding yeast to fermenting vats that are ready for brewing.
         */

        onUseWith(SCENERY, Items.ALE_YEAST_5767, *vatsNeedingYeast) { player, _, with ->

            if (inInventory(player, Items.ALE_YEAST_5767, 1)) {

                if (with.id == Scenery.FERMENTING_VAT_8871 &&
                    player.location.regionId == KeladgrimRegion &&
                    getVarbit(player, 736) == 68
                ) {
                    KeldaBypasses.keldaAddYeast(player)
                    return@onUseWith true
                }

                getVat(player).addYeast()
            }
            return@onUseWith true
        }

        /*
         * Handles turning the valve to complete fermentation and fill barrels.
         */

        on(intArrayOf(Scenery.VALVE_7442, Scenery.VALVE_7443), SCENERY, "turn") { player, _ ->

            when {
                player.location.regionId == KeladgrimRegion && KeldaBypasses.keldaIsBrewing(player) ->
                    sendMessage(player, "The contents of the vat haven't finished fermenting yet.")

                player.location.regionId == KeladgrimRegion && KeldaBypasses.keldaIsComplete(player) ->
                    KeldaBypasses.keldaTurnValve(player)

                else ->
                    getVat(player).turnValve()
            }

            return@on true
        }

        /*
         * Handles draining a barrel that contains bad ale
         */

        on(drainBarrels, SCENERY, "Drain") { player, _ ->
            getVat(player).drainBarrel()
            return@on true
        }

        /*
         * Handles leveling a barrel using a drink container.
         */

        on(barrels, SCENERY, "Level") { player, _ ->
            queueScript(player, 1) {

                val goAgain: Boolean = when {
                    inInventory(player, Items.BEER_GLASS_1919) ->
                        getVat(player).levelBarrel(Items.BEER_GLASS_1919)

                    inInventory(player, Items.CALQUAT_KEG_5769) ->
                        getVat(player).levelBarrel(Items.CALQUAT_KEG_5769)

                    else -> {
                        sendDialogue(player, "You need a container to level the barrel.")
                        false
                    }
                }

                if (goAgain) delayScript(player, 1) else stopExecuting(player)
            }
            return@on true
        }

        /*
         * Handles leveling a barrel using a container on it.
         */

        onUseWith(
            SCENERY,
            intArrayOf(Items.BEER_GLASS_1919, Items.CALQUAT_KEG_5769),
            *barrels
        ) { player, used, _ ->
            getVat(player).levelBarrel(used.id)
            return@onUseWith true
        }
    }

    private fun getVat(player: Player): FermentingVat {
        return regionToVarbitMap.getValue(player.location.regionId).getVat(player)
    }
}