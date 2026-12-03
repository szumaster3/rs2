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

        // interface_895 contains placeholder text in its advice rows.
        for (row in FIRST_ROW..LAST_ROW) {
            val tip = tips.getOrNull(row - FIRST_ROW)
            setComponentVisibility(player, ADVISOR, row, tip == null)
            setComponentVisibility(player, ADVISOR, FIRST_ICON + row - FIRST_ROW, true)
            if (tip != null) sendString(player, tip, ADVISOR, row)
        }
        setComponentVisibility(player, ADVISOR, SCROLLBAR, true)
        return true
    }

    private companion object {
        const val ADVISOR = 895
        const val FIRST_ROW = 21
        const val LAST_ROW = 80
        const val FIRST_ICON = 81
        const val SCROLLBAR = 141
        const val RODDECK_TIP = "<col=66ccff>Speak to Roddeck for more advice.</col>"

        val tips = listOf(
            "<col=ffffff>Advice for your character</col>",
            null,
            "<col=ffcc00>Where can I pick up free supplies?</col>",
            "<col=66ccff>Check nearby shops for free supplies.</col>",
            RODDECK_TIP,
            null,
            "<col=ffffff>Advice about nearby places</col>",
            null,
            "<col=ffcc00>What can I do with this fire?</col>",
            "<col=66ccff>Catch crayfish and cook them over a fire (Fishing, Firemaking, Cooking).</col>",
            "<col=66ccff>Chop logs and burn them to train Firemaking (Woodcutting, Firemaking).</col>",
            RODDECK_TIP,
            null,
            "<col=ffcc00>What can I do at this bank?</col>",
            RODDECK_TIP,
            null,
            "<col=ffcc00>What can I do with this tree?</col>",
            "<col=66ccff>Chop the tree and sell the logs to earn coins (Woodcutting).</col>",
            RODDECK_TIP,
        )
    }
}
