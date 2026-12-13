package content.global.plugins.inter.with_scenery

import core.api.getScenery
import core.api.isInInventorySlot
import core.api.removeItemFromSlot
import core.api.sendDialogue
import core.api.sendItemDialogue
import core.game.global.action.ClimbActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.link.warning.WarningManager
import core.game.node.entity.player.link.warning.WarningType
import core.game.world.map.Location
import shared.consts.Items
import shared.consts.Scenery

/**
 * @author Byte (original SwampHoleRopeListener)
 */
class SwampHoleRopePlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles using rope on dark hole (Lumbridge swamp).
         */

        onUseWith(IntType.SCENERY, Items.ROPE_954, Scenery.DARK_HOLE_5947) { player, used, _ ->
            if (!isInInventorySlot(player, used.asItem())) return@onUseWith true
            if (player.savedData.globalData.hasTiedLumbridgeRope()) {
                sendDialogue(player, "There is already a rope tied to the entrance.")
                return@onUseWith true
            }
            if (!removeItemFromSlot(player, used.asItem())) {
                return@onUseWith false
            }
            sendItemDialogue(player, used, "You tie the rope to the top of the entrance and throw it down.")
            player.savedData.globalData.setLumbridgeRope(true)
            return@onUseWith true
        }

        on(Scenery.DARK_HOLE_5947, IntType.SCENERY, "climb-down") { player, node ->
            if (!player.getSavedData().globalData.hasTiedLumbridgeRope()) {
                sendDialogue(player, "There is a sheer drop below the hole. You will need a rope.")
            } else {
                val start = player.location
                WarningManager.trigger(player, WarningType.LUMBRIDGE_SWAMP_CAVE_ROPE) {
                    if (player.location != start || !node.isActive || getScenery(node.location) !== node ||
                        !player.savedData.globalData.hasTiedLumbridgeRope()) return@trigger
                    val insideCave = Location.create(3168, 9572, 0)
                    ClimbActionHandler.climb(player, ClimbActionHandler.CLIMB_DOWN, insideCave)
                }
            }

            return@on true
        }
    }
}
