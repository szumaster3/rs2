package content.minigame.blast_furnace.plugin

import content.global.skill.smithing.Bar
import core.api.animateInterface
import core.api.submitIndividualPulse
import core.game.interaction.InterfaceListener
import core.game.system.task.Pulse
import shared.consts.Components

class BlastFurnaceInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onOpen(Components.BLAST_FURNACE_BAR_STOCK_28) { player, _ ->
            val state = BlastFurnace.getPlayerState(player)
            state.setBarClaimVarbits()
            state.checkBars()
            return@onOpen true
        }

        onOpen(Components.BLAST_FURNACE_TEMP_GAUGE_30) { player, _ ->
            submitIndividualPulse(
                player,
                object : Pulse() {
                    override fun pulse(): Boolean {
                        val anim = BlastFurnace.state.furnaceTemp + 2452
                        animateInterface(player, Components.BLAST_FURNACE_TEMP_GAUGE_30, 4, anim)
                        return false
                    }
                },
            )
            return@onOpen true
        }

        onClose(Components.BLAST_FURNACE_TEMP_GAUGE_30) { player, _ ->
            player.pulseManager.clear()
            return@onClose true
        }

        onNative(Components.BLAST_FURNACE_BAR_STOCK_28) { player, _, operation, buttonID, _, _ ->
            if (operation != 0) return@onNative false
            val (isAll, bar) = getBarForButton(buttonID) ?: return@onNative false
            val state = BlastFurnace.getPlayerState(player)
            state.claimBars(bar, if (isAll) state.container.getBarAmount(bar) else 1)
            return@onNative true
        }
    }

    private fun getBarForButton(id: Int): Pair<Boolean, Bar>? =
        when (id) {
            42, 43, 44 -> Pair(id == 44, Bar.BRONZE)
            39, 40, 41 -> Pair(id == 41, Bar.IRON)
            36, 37, 38 -> Pair(id == 38, Bar.STEEL)
            33, 34, 35 -> Pair(id == 35, Bar.MITHRIL)
            30, 31, 32 -> Pair(id == 32, Bar.ADAMANT)
            27, 28, 29 -> Pair(id == 29, Bar.RUNITE)
            24, 25, 26 -> Pair(id == 26, Bar.SILVER)
            21, 22, 23 -> Pair(id == 23, Bar.GOLD)
            1, 2, 4 -> Pair(id == 4, Bar.PERFECT_GOLD)

            else -> null
        }
}
