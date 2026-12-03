package content.global.plugins.iface

import core.api.sendString
import core.api.setComponentVisibility
import core.game.component.Component
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import shared.consts.Components

class AdvisorInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        // The 578 roots and the Objective panel each expose Advisor as OP1.
        onNative(Components.TOPLEVEL_548, 135, ::openAdvisor)
        onNative(Components.TOPLEVEL_FULLSCREEN_746, 167, ::openAdvisor)
        onNative(891, 4, ::openAdvisor)

        onNative(ADVISOR) { player, _, operation, button, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            val tip = tips.getOrNull(button - FIRST_ROW) ?: return@onNative false
            if (player.interfaceManager.close()) player.interfaceManager.setViewedTab(tip.tab)
            true
        }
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

        // interface_895 contains placeholder text in its advice rows.
        for (row in FIRST_ROW..LAST_ROW) {
            val tip = tips.getOrNull(row - FIRST_ROW)
            setComponentVisibility(player, ADVISOR, row, tip == null)
            setComponentVisibility(player, ADVISOR, FIRST_ICON + row - FIRST_ROW, tip == null)
            if (tip != null) sendString(player, tip.text, ADVISOR, row)
        }
        setComponentVisibility(player, ADVISOR, SCROLLBAR, true)
        return true
    }

    private data class Tip(val text: String, val tab: Int)

    private companion object {
        const val ADVISOR = 895
        const val FIRST_ROW = 21
        const val LAST_ROW = 80
        const val FIRST_ICON = 81
        const val SCROLLBAR = 141
        val tips = listOf(
            Tip("Open your skills to see your levels and training guides.", 1),
            Tip("Open your quest list to find an adventure to work on.", 2),
            Tip("Open the Objective tab to review your current goal.", 7),
        )
    }
}
