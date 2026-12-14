package content.region.fremennik.pirates_cove.plugin

import content.region.fremennik.pirates_cove.dialogue.CaptainBentleyDialogue
import content.region.fremennik.rellekka.dialogue.LokarSearunnerDialogue
import content.region.fremennik.rellekka.plugin.FremennikBoat
import core.api.addItem
import core.api.replaceScenery
import core.api.sendMessage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.world.map.RegionManager
import core.game.world.update.flag.context.Animation
import core.tools.RandomFunction
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Scenery

/**
 * @author Woah, with love (original TarBarrelListener)
 */
class PiratesCovePlugin : InteractionListener {

    override fun defineListeners() {
        on(intArrayOf(NPCs.CAPTAIN_BENTLEY_414, NPCs.LUNAR_PIRATE_CAPTAIN_2OPS_408), IntType.NPC, "travel") { player, node ->
            if (node.asNpc().definition.getVisibleMorphId(player) != NPCs.LUNAR_PIRATE_CAPTAIN_2OPS_408) return@on false
            val route = CaptainBentleyDialogue.route(node.location.regionId) ?: return@on false
            FremennikBoat.sail(player, route)
            return@on true
        }

        on(intArrayOf(NPCs.LOKAR_SEARUNNER_413, NPCs.LOKAR_SEARUNNER_4537), IntType.NPC, "travel") { player, node ->
            if (node.asNpc().definition.getVisibleMorphId(player) != NPCs.LOKAR_SEARUNNER_4537) return@on false
            LokarSearunnerDialogue.travelFrom(player, node.location.regionId)
            return@on true
        }

        /*
         * Handles looting the rotten apple, cooking apple, or swamp tar from barrels.
         */

        on(FULL_BARREL, IntType.SCENERY, "take-from") { player, node ->
            val loc = node.location
            val scenery = RegionManager.getObject(loc.z, loc.x, loc.y, node.id) ?: return@on true
            if (scenery.id != node.id) return@on true
            val item = when (node.id) {
                Scenery.BARREL_16884 -> Items.ROTTEN_APPLE_1984
                Scenery.BARREL_16885 -> Items.COOKING_APPLE_1955
                Scenery.TAR_BARREL_16860 -> Items.SWAMP_TAR_1939
                else -> return@on false
            }
            if (!addItem(player, item)) {
                sendMessage(player, "Not enough space in your inventory.")
                return@on true
            }
            player.animate(Animation(Animations.HUMAN_PICKUPTABLE_832))
            if (RandomFunction.random(1, 3) == 1) {
                val empty = if (node.id == Scenery.TAR_BARREL_16860) Scenery.TAR_BARREL_16688 else Scenery.BARREL_16886
                replaceScenery(scenery, empty, 40)
                sendMessage(player, "The barrel became empty!")
            }
            return@on true
        }
    }

    companion object {
        private val FULL_BARREL = intArrayOf(Scenery.TAR_BARREL_16860, Scenery.BARREL_16884, Scenery.BARREL_16885)
    }
}
