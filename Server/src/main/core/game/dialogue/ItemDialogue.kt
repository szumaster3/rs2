package core.game.dialogue

import core.cache.def.impl.ItemDefinition
import core.game.component.CloseEvent
import core.game.component.Component
import core.game.node.entity.player.Player
import core.net.IoSession

/** Native interface 389 / CS2 objdialog_reset, objdialog_select and objdialog_close. */
object ItemDialogue {
    private const val ATTRIBUTE = "objdialog:pending"
    private const val INTERFACE = 389

    private class Pending(val session: IoSession, val component: Component, val handler: (Int) -> Unit)

    fun open(player: Player, prompt: String, handler: (Int) -> Unit): Boolean {
        val session = player.session ?: return false
        if (!session.isActive) return false
        val component = Component(INTERFACE)
        component.closeEvent = CloseEvent { owner, closed ->
            cancel(owner, closed)
            true
        }
        player.interfaceManager.openChatbox(component)
        if (player.interfaceManager.chatbox !== component) return false
        player.setAttribute(ATTRIBUTE, Pending(session, component, handler))
        player.packetDispatch.sendRunScript(570, "s", prompt)
        return true
    }

    /** Invoke the close script while interface 389 is still attached. */
    fun cancel(player: Player, component: Component) {
        val pending = player.getAttribute<Pending?>(ATTRIBUTE, null) ?: return
        if (pending.component !== component) return
        player.removeAttribute(ATTRIBUTE)
        if (player.session === pending.session && pending.session.isActive &&
            player.interfaceManager.chatbox === component) {
            player.packetDispatch.sendRunScript(571, "")
        }
    }

    fun resume(player: Player, itemId: Int) {
        val pending = player.getAttribute<Pending?>(ATTRIBUTE, null) ?: return
        if (player.session !== pending.session || !pending.session.isActive ||
            player.interfaceManager.chatbox !== pending.component || pending.component.isHidden) return
        if (player.locks.isInteractionLocked() || player.locks.isComponentLocked()) return
        if (itemId !in 0..65534 || ItemDefinition.getDefinitions()[itemId]?.id != itemId) return
        // CS2 closes the search locally after resume_objdialog. Close the matching
        // server attachment and consume the registration before invoking content.
        player.interfaceManager.closeChatbox()
        if (player.interfaceManager.chatbox === pending.component) return
        pending.handler(itemId)
    }
}
