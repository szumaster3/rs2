package content.global.plugins.iface

import core.api.sendString
import core.api.setComponentVisibility
import core.game.component.Component
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import shared.consts.Components

// TODO Base only
class AdvisorInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        // The 578 roots and the Objective panel each expose Advisor as OP1.
        onNative(Components.TOPLEVEL_548, 135, ::openAdvisor)
        onNative(Components.TOPLEVEL_FULLSCREEN_746, 167, ::openAdvisor)
        onNative(891, 4, ::openAdvisor)
    }

    private fun openAdvisor(
        player: Player,
        component: Component,
        operation: Int,
        button: Int,
        slot: Int,
        item: Int,
    ): Boolean {
        if (operation != InterfaceOperation.OP1 || slot != -1) return false
        if (player.interfaceManager.openComponent(ADVISOR) == null) return true
        setComponentVisibility(player, ADVISOR, SCROLLBAR, true)
        for (i in 33..52) {
            sendString(player, "", 891, i)
        }
        return true
    }

    private companion object {
        const val ADVISOR = 895
        const val FIRST_ROW = 21
        const val LAST_ROW = 80
        const val FIRST_ICON = 81
        const val SCROLLBAR = 141
    }
}
