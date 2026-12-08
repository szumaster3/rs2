package content.global.plugins.iface

import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.link.request.assist.AssistSessionPulse
import shared.consts.Components

/**
 * Represents the Request assist interface.
 * @see AssistSessionPulse
 * @author 'Vexia
 */
class RequestAssistInterface : InterfaceListener {
    override fun defineInterfaceListeners() {

        /*
         * Handles request assist interface.
         */

        onNative(Components.ASSISTER_INTERFACE_301) { player, _, operation, buttonID, slot, _ ->
            // 578 interface_301 and assist_get_stat_var list 74..82 in getSkillIndex order.
            if (operation != InterfaceOperation.OP1 || slot != -1 || buttonID !in 74..82) return@onNative false
            val session = player.getExtension<AssistSessionPulse>(AssistSessionPulse::class.java) ?: return@onNative true
            if (player != session.player) return@onNative true

            session.toggleButton((buttonID - 74).toByte())
            session.refresh()
            true
        }
    }
}
