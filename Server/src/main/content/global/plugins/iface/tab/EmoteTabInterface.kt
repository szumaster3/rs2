package content.global.plugins.iface.tab

import core.api.inEquipment
import core.api.sendMessage
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.link.emote.Emotes
import shared.consts.Components
import shared.consts.Items

/**
 * Handles the emote tab interface.
 * @author Vexia
 */
class EmoteTabInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onNative(Components.EMOTES_464) { player, _, operation, buttonID, slot, _ ->
            if (slot != -1 || Emotes.forId(buttonID) == null) return@onNative true
            // CS2 1626 swaps Bow and Curtsy on component 4 based on appearance.
            val emoteOperation = if (buttonID == Emotes.BOW.buttonId && !player.appearance.isMale) {
                InterfaceOperation.OP2
            } else {
                InterfaceOperation.OP1
            }
            if (operation != emoteOperation) return@onNative true
            if (inEquipment(player, Items.SLED_4084)) {
                sendMessage(player, "You can't do that on a sled.")
            } else {
                Emotes.handle(player, buttonID)
            }
            true
        }
    }
}
