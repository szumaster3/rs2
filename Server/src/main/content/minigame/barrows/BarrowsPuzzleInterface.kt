package content.minigame.barrows

import core.api.sendMessage
import core.api.sendModelOnInterface
import core.game.component.Component
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import shared.consts.Components

/**
 * Handles the Barrows puzzle interface.
 * @author Emperor
 */
class BarrowsPuzzleInterface : InterfaceListener {
    private data class Puzzle(val type: BarrowsPuzzleType, val options: List<Int>, val door: Scenery)

    override fun defineInterfaceListeners() {
        onNative(Components.BARROWS_PUZZLE_25) { player, _, operation, button, _, _ ->
            if (operation != InterfaceOperation.OP1) return@onNative false
            val index = ANSWER_COMPONENTS.indexOf(button)
            if (index == -1 || !player.interfaceManager.hasMainComponent(Components.BARROWS_PUZZLE_25)) return@onNative false
            val puzzle = player.getAttribute<Puzzle>(PUZZLE_ATTRIBUTE) ?: return@onNative true
            if (!BarrowsDoors.canReach(player, puzzle.door)) {
                player.interfaceManager.close()
                return@onNative true
            }
            if (!player.interfaceManager.close()) return@onNative true
            if (puzzle.options[index] == puzzle.type.answer) {
                if (BarrowsDoors.solve(player, puzzle.door)) {
                    sendMessage(player, "You hear the doors' locking mechanism grind open.")
                }
            } else {
                BarrowsDoors.fail(player, puzzle.door)
            }
            return@onNative true
        }

        onClose(Components.BARROWS_PUZZLE_25) { player, _ ->
            player.removeAttribute(PUZZLE_ATTRIBUTE)
            return@onClose true
        }
    }

    companion object {
        private const val PUZZLE_ATTRIBUTE = "barrow:puzzle"
        private val ANSWER_COMPONENTS = intArrayOf(2, 3, 5)

        fun open(player: Player, door: Scenery) {
            val previous = player.getAttribute<BarrowsPuzzleType>("barrow:last-puzzle")
            val type = BarrowsPuzzleType.values().filter { it != previous }.random()
            val puzzle = Puzzle(type, type.options.toList().shuffled(), door)
            if (player.interfaceManager.open(Component(Components.BARROWS_PUZZLE_25)) == null) return
            player.setAttribute("barrow:last-puzzle", type)
            player.setAttribute(PUZZLE_ATTRIBUTE, puzzle)
            type.sequence.forEachIndexed { index, model -> sendModel(player, 6 + index, model) }
            puzzle.options.forEachIndexed { index, model -> sendModel(player, ANSWER_COMPONENTS[index], model) }
        }

        private fun sendModel(player: Player, component: Int, model: Int) {
            sendModelOnInterface(player, Components.BARROWS_PUZZLE_25, component, model)
        }
    }
}
