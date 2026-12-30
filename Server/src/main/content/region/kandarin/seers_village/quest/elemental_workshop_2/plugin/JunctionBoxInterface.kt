package content.region.kandarin.seers_village.quest.elemental_workshop_2.plugin

import content.region.kandarin.seers_village.quest.elemental_workshop_2.EW2.Companion.EW2_JCTBOX1
import content.region.kandarin.seers_village.quest.elemental_workshop_2.EW2.Companion.EW2_JCTBOX2
import content.region.kandarin.seers_village.quest.elemental_workshop_2.EW2.Companion.EW2_JCTBOX3
import core.api.*
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import shared.consts.Components
import shared.consts.Sounds

class JunctionBoxInterface : InterfaceListener {

    companion object {
        private const val INTERFACE = Components.ELEM_MAGICPRESS_PIPES_262
        private const val PIPES_LEFT_VARBIT = 4835
        private const val PIPE_SELECT_VARBIT = 4834
        private const val FIRST_PIPE_CHILD = 5

        private val SLOTS = intArrayOf(EW2_JCTBOX1, EW2_JCTBOX2, EW2_JCTBOX3)
        private val SOLUTION = intArrayOf(4, 8, 13)
        private val BUTTONS = intArrayOf(24, 25, 20, 21, 22, 23)

        private val PIPES = listOf(
            1 to 4, 2 to 5, 3 to 6,
            4 to 5, 4 to 6, 5 to 6,
            1 to 5, 1 to 6,
            1 to 2, 1 to 3,
            2 to 4, 2 to 6,
            2 to 3, 3 to 4,
            3 to 5,
        )

        fun isSolutionCorrect(player: Player): Boolean {
            val placed = SLOTS.map { getVarbit(player, it) }
            return SOLUTION.all { it in placed }
        }
    }

    override fun defineInterfaceListeners() {
        onOpen(INTERFACE) { player, _ ->
            PIPES.indices.forEach { setPipeHidden(player, it, true) }

            val placed = SLOTS.map { getVarbit(player, it) - 1 }.filter { it in PIPES.indices }
            placed.forEach { setPipeHidden(player, it, false) }

            setVarbit(player, PIPES_LEFT_VARBIT, SLOTS.size - placed.size)
            setVarbit(player, PIPE_SELECT_VARBIT, 0)
            for (id in 162..167) setVarc(player, id, 0)

            return@onOpen true
        }

        onNative(INTERFACE) { player, _, operation, buttonID, _, _ ->
            if (buttonID !in BUTTONS || operation != InterfaceOperation.OP1) return@onNative false

            val button = BUTTONS.indexOf(buttonID) + 1
            val selected = getVarbit(player, PIPE_SELECT_VARBIT)

            if (selected == 0) {
                if (detachPipe(player, button)) return@onNative true
                setVarbit(player, PIPE_SELECT_VARBIT, button)
            } else {
                val pipe = PIPES.indexOfFirst { it == selected to button || it == button to selected }

                if (pipe != -1 && getVarbit(player, PIPES_LEFT_VARBIT) > 0) {
                    if (SLOTS.any { getVarbit(player, it) == pipe + 1 }) {
                        setVarbit(player, PIPE_SELECT_VARBIT, 0)
                        return@onNative true
                    }
                    attachPipe(player, pipe)
                }
                setVarbit(player, PIPE_SELECT_VARBIT, 0)
            }

            if (getVarbit(player, PIPES_LEFT_VARBIT) == 0) {
                lock(player, 3)
                runTask(player, 2) {
                    closeInterface(player)
                    sendPlayerDialogue(player, "I hope I got that right.")
                }
            }
            return@onNative true
        }
    }

    private fun attachPipe(player: Player, pipe: Int) {
        setPipeHidden(player, pipe, false)
        playAudio(player, Sounds.EW2_PLACE_PIPE_3179)

        val slot = SLOTS.firstOrNull { getVarbit(player, it) == 0 } ?: return
        setVarbit(player, slot, pipe + 1, true)
        setVarbit(player, PIPES_LEFT_VARBIT, getVarbit(player, PIPES_LEFT_VARBIT) - 1)
    }

    private fun detachPipe(player: Player, button: Int): Boolean {
        for (slot in SLOTS) {
            val pipe = getVarbit(player, slot) - 1
            val ends = PIPES.getOrNull(pipe) ?: continue
            if (button != ends.first && button != ends.second) continue

            setPipeHidden(player, pipe, true)
            setVarbit(player, slot, 0, true)
            setVarbit(player, PIPES_LEFT_VARBIT, getVarbit(player, PIPES_LEFT_VARBIT) + 1)
            playAudio(player, Sounds.EW2_REMOVE_PIPE_3181)
            return true
        }
        return false
    }

    private fun setPipeHidden(player: Player, pipe: Int, hidden: Boolean) {
        setComponentVisibility(player, INTERFACE, FIRST_PIPE_CHILD + pipe, hidden)
    }
}