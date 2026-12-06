package content.global.plugins.iface

import core.api.openInterface
import core.api.setVarbit
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import shared.consts.Components
import shared.consts.Vars

/**
 * Handles quick chat tutorial.
 * @author szu
 */
class QuickChatTutorialInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onOpen(Components.QUICKCHAT_TUTORIAL_157) { player, _ ->
            setVarbit(player, Vars.VARBIT_IFACE_QUICKCHAT_TUTORIAL_4762, 1)
            return@onOpen true
        }
        onClose(Components.QUICKCHAT_TUTORIAL_157) { player, _ ->
            setVarbit(player, Vars.VARBIT_IFACE_QUICKCHAT_TUTORIAL_4762, 0)
            return@onClose true
        }

        onNative(Components.CHATDEFAULT_137, 5) { player, _, operation, _, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            openInterface(player, Components.QUICKCHAT_TUTORIAL_157)
            return@onNative true
        }
    }
}
