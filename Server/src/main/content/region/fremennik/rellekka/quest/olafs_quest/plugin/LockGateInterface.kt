package content.region.fremennik.rellekka.quest.olafs_quest.plugin

import core.api.*
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.global.action.DoorActionHandler
import core.game.interaction.InterfaceListener
import core.game.world.map.Location
import core.game.world.map.RegionManager.getObject
import shared.consts.Components
import shared.consts.Items
import shared.consts.Scenery

class LockGateInterface : InterfaceListener {

    companion object {
        private const val IFACE = Components.OLAF2_LOCK_GATE_252
        private const val GATE = "olafs-quest:lock-gate"

        fun open(player: Player, location: Location) {
            if (!player.location.withinDistance(location, 1)) return
            openInterface(player, IFACE)
            if (player.interfaceManager.opened?.id == IFACE) setAttribute(player, GATE, location)
        }
    }

    override fun defineInterfaceListeners() {
        onNative(IFACE) { player, _, operation, buttonID, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            if (buttonID == 1) {
                closeInterface(player)
                return@onNative true
            }
            if (buttonID !in 9..13) return@onNative false
            val location = getAttribute<Location?>(player, GATE, null) ?: return@onNative false
            closeInterface(player)
            if (!player.location.withinDistance(location, 1)) return@onNative true
            val gate = getObject(location.z, location.x, location.y, Scenery.GATE_23216) ?: return@onNative true
            // Only the existing lock/key pair is known.
            if (buttonID != 13 || !inInventory(player, Items.KEY_11043)) {
                sendMessage(player, "The door is locked.")
            } else if (DoorActionHandler.handleAutowalkDoor(player, gate)) {
                removeItem(player, Items.KEY_11043)
            }
            true
        }
        onClose(IFACE) { player, _ ->
            removeAttribute(player, GATE)
            true
        }
    }
}
