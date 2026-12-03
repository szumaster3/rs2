package content.global.plugins.iface.ge

import core.api.getAttribute
import core.api.removeAttribute
import core.api.sendMessage
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.system.task.Pulse
import shared.consts.Components

/**
 * Handles the inventory item selector.
 */
class GenericItemSelect : InterfaceListener {

    override fun defineInterfaceListeners() {
        onOpen(Components.ITEM_SELECT_12) { player, component ->
            player.pulseManager.run(
                object : Pulse() {
                    override fun pulse(): Boolean = false

                    override fun stop() {
                        super.stop()
                        if (player.interfaceManager.singleTab === component) {
                            player.interfaceManager.closeSingleTab()
                        }
                    }
                },
            )
            return@onOpen true
        }

        onNative(Components.ITEM_SELECT_12, 18) { player, component, operation, _, slot, itemId ->
            val item = player.inventory.get(slot)?.takeIf { it.id == itemId } ?: return@onNative false
            // interface_inv_draw_slot_big appends Examine as operation 10.
            if (operation == InterfaceOperation.OP10) {
                sendMessage(player, item.definition.examine)
                return@onNative true
            }
            val callback = getAttribute<((Int, Int) -> Unit)?>(player, "itemselect-callback", null)
                ?: return@onNative false
            callback(slot, operation)
            if (player.interfaceManager.singleTab === component && !getAttribute(player, "itemselect-keepalive", false)) {
                player.interfaceManager.closeSingleTab()
            }
            true
        }

        onClose(Components.ITEM_SELECT_12) { player, _ ->
            removeAttribute(player, "itemselect-callback")
            removeAttribute(player, "itemselect-keepalive")
            return@onClose true
        }
    }
}
