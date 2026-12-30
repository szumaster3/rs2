package content.global.activity.treasure_trails.plugin

import content.data.Quests
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.ContainerContext
import shared.consts.Components
import shared.consts.Items
import shared.consts.Scenery
import shared.consts.Sounds
import shared.consts.Vars
import kotlin.math.absoluteValue

/**
 * Handles puzzle box interactions.
 */
class PuzzleBoxPlugin : InteractionListener, InterfaceListener {

    /**
     * Represents a puzzle box configuration.
     */
    data class PuzzleBox(val type: String, val id: Int, val tiles: List<Int>) {
        val fullSolution: List<Int> = tiles + -1
    }

    private data class PuzzleSession(
        val box: PuzzleBox,
        val board: MutableList<Int>,
        val previewOnly: Boolean = false,
        var showingHint: Boolean = false,
    )

    companion object {
        const val GLIDER_INTERFACE = 287
        private const val TRAIL_CONTAINER = 140
        private const val GLIDER_BOARD_CONTAINER = 221
        private const val GLIDER_PREVIEW_CONTAINER = 222
        private const val SESSION = "puzzle:session"
        private const val GLIDER_DONE = "MonkeyMadnessPuzzleSolved"

        /**
         * All available puzzle boxes.
         */
        private val puzzles = listOf(
            PuzzleBox("troll", Items.PUZZLE_BOX_3571, (Items.SLIDING_PIECE_3643..Items.SLIDING_PIECE_3666).toList()),
            PuzzleBox("castle", Items.PUZZLE_BOX_2795, (Items.SLIDING_PIECE_2749..Items.SLIDING_PIECE_2772).toList()),
            PuzzleBox("tree", Items.PUZZLE_BOX_3565, (Items.SLIDING_PIECE_3619..Items.SLIDING_PIECE_3642).toList()),
            PuzzleBox("glider", Items.SPARE_CONTROLS_4002, (Items.SLIDING_BUTTON_3904..Items.SLIDING_BUTTON_3950 step 2).toList()),
        )

        fun random() = puzzles.filter { it.type != "glider" }.random().id

        /**
         * Finds a puzzle by type.
         */
        fun forType(type: String) = puzzles.firstOrNull { it.type == type }

        /**
         * Finds a puzzle by item id.
         */
        fun forId(itemId: Int) = puzzles.firstOrNull { it.id == itemId }

        /**
         * Checks if the player has completed a puzzle.
         */
        fun isComplete(player: Player, type: String): Boolean {
            if (type == "glider") return isGliderComplete(player)
            val box = forType(type) ?: return false
            return inInventory(player, box.id) && getAttribute(player, "$type:puzzle:done", false) &&
                getAttribute(player, "$type:puzzle:board", "") == box.fullSolution.joinToString(",")
        }

        /**
         * Checks the saved Monkey Madness reinitialisation state.
         */
        fun isGliderComplete(player: Player): Boolean =
            getAttribute(player, GLIDER_DONE, false) || getAttribute(player, "mm:puzzle:done", false)

        /**
         * Clears the state of a consumed or newly issued treasure trail puzzle.
         */
        fun resetPuzzle(player: Player, type: String) {
            removeAttributes(player, "$type:puzzle:board", "$type:puzzle:done")
        }
    }

    override fun defineListeners() {
        puzzles.filter { it.type != "glider" }.forEach { box ->
            on(box.id, IntType.ITEM, "open") { player, _ ->
                openPuzzle(player, box)
                return@on true
            }
        }

        on(Items.SPARE_CONTROLS_4002, IntType.ITEM, "view") { player, _ ->
            val box = forType("glider") ?: return@on true
            openGlider(player, box, previewOnly = true)
            return@on true
        }

        on(Scenery.REINITIALISATION_PANEL_4871, IntType.SCENERY, "Operate") { player, _ ->
            val stage = getQuestStage(player, Quests.MONKEY_MADNESS.questName)
            if (stage > 22 || isGliderComplete(player)) {
                sendMessage(player, "You have already solved the puzzle.")
                return@on true
            }
            if (stage != 22) {
                sendMessage(player, "Nothing happens.")
                return@on true
            }
            val box = forType("glider") ?: return@on true
            openGlider(player, box, previewOnly = false)
            return@on true
        }
    }

    override fun defineInterfaceListeners() {
        onNative(Components.TRAIL_PUZZLE_363) { player, _, operation, buttonID, slot, itemID ->
            if (operation != InterfaceOperation.OP1) return@onNative true
            val session = getAttribute<PuzzleSession?>(player, SESSION, null) ?: return@onNative true
            if (session.box.type == "glider") return@onNative true
            if (!inInventory(player, session.box.id)) {
                closeInterface(player)
                return@onNative true
            }
            when (buttonID) {
                0, 7 -> if (slot == -1) {
                    session.showingHint = !session.showingHint
                    sendTrailPuzzle(player, session)
                }
                5 -> if (slot == -1) closeInterface(player)
                6 -> {
                    if (!session.showingHint && session.board != session.box.fullSolution &&
                        slot in session.board.indices && session.board[slot] != -1 && session.board[slot] == itemID &&
                        clickTile(session.board, slot)
                    ) {
                        saveSession(player, session.box.type, session.board)
                        playAudio(player, Sounds.SLIDE_PUZZLE_1859)
                        completeIfSolved(player, session)
                    }
                    sendTrailPuzzle(player, session)
                }
            }
            return@onNative true
        }
        onClose(Components.TRAIL_PUZZLE_363) { player, _ ->
            removeAttribute(player, SESSION)
            true
        }

        onNative(GLIDER_INTERFACE) { player, _, operation, buttonID, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative true
            val session = getAttribute<PuzzleSession?>(player, SESSION, null) ?: return@onNative true
            if (session.box.type != "glider") return@onNative true
            if (buttonID == 30) {
                closeInterface(player)
                return@onNative true
            }
            if (session.previewOnly || isGliderComplete(player) ||
                getQuestStage(player, Quests.MONKEY_MADNESS.questName) != 22
            ) return@onNative true
            if (buttonID in 5..29 && clickTile(session.board, buttonID - 5)) {
                saveSession(player, session.box.type, session.board)
                playAudio(player, Sounds.SLIDE_PUZZLE_1859)
                completeIfSolved(player, session)
                sendGliderPuzzle(player, session)
            }
            return@onNative true
        }
        onClose(GLIDER_INTERFACE) { player, _ ->
            removeAttribute(player, SESSION)
            true
        }
    }

    /**
     * Opens a treasure trail puzzle, restoring its saved layout.
     */
    private fun openPuzzle(player: Player, box: PuzzleBox) {
        if (!inInventory(player, box.id)) return
        openInterface(player, Components.TRAIL_PUZZLE_363)
        if (player.interfaceManager.opened?.id != Components.TRAIL_PUZZLE_363) return
        val session = PuzzleSession(box, loadSession(player, box.type))
        setAttribute(player, SESSION, session)
        saveSession(player, session.box.type, session.board)
        sendTrailPuzzle(player, session)
    }

    /**
     * Opens the reinitialisation panel or its read-only spare controls.
     */
    private fun openGlider(player: Player, box: PuzzleBox, previewOnly: Boolean) {
        setVarc(player, Vars.VARC_MONKEY_MADNESS_REINITIALISATION_BOARD_1032, if (previewOnly) 0 else 1)
        openInterface(player, GLIDER_INTERFACE)
        if (player.interfaceManager.opened?.id != GLIDER_INTERFACE) return
        val board = if (previewOnly) box.fullSolution.toMutableList() else loadSession(player, box.type)
        val session = PuzzleSession(box, board, previewOnly)
        setAttribute(player, SESSION, session)
        if (!previewOnly) saveSession(player, session.box.type, session.board)
        sendGliderPuzzle(player, session)
    }

    /**
     * Handles clicking a tile adjacent to the empty space.
     */
    private fun clickTile(puzzle: MutableList<Int>, slot: Int): Boolean {
        if (slot !in puzzle.indices || puzzle[slot] == -1) return false
        val emptyIndex = puzzle.indexOf(-1)
        if (emptyIndex == -1 || !adjacent(slot, emptyIndex)) return false
        puzzle[emptyIndex] = puzzle[slot]
        puzzle[slot] = -1
        return true
    }

    private fun adjacent(a: Int, b: Int): Boolean =
        (a / 5 - b / 5).absoluteValue + (a % 5 - b % 5).absoluteValue == 1

    /**
     * Sends the active puzzle or its read-only solution preview.
     */
    private fun sendTrailPuzzle(player: Player, session: PuzzleSession) {
        val canMove = !session.showingHint && session.board != session.box.fullSolution
        val mask = if (canMove) IfaceSettingsBuilder().enableOption(0).build() else 0
        sendIfaceSettings(player, mask, 6, Components.TRAIL_PUZZLE_363, 0, 24)
        sendBoard(player, TRAIL_CONTAINER, if (session.showingHint) session.box.fullSolution else session.board)
    }

    /**
     * Refreshes the static reinitialisation panel components through its native containers.
     */
    private fun sendGliderPuzzle(player: Player, session: PuzzleSession) {
        val mask = if (!session.previewOnly && session.board != session.box.fullSolution) {
            IfaceSettingsBuilder().enableOption(0).build()
        } else 0
        for (child in 5..29) {
            sendIfaceSettings(player, mask, child, GLIDER_INTERFACE, -1, -1)
        }
        val container = if (session.previewOnly) GLIDER_PREVIEW_CONTAINER else GLIDER_BOARD_CONTAINER
        sendBoard(player, container, session.board)
    }

    private fun sendBoard(player: Player, container: Int, board: List<Int>) {
        PacketRepository.send(
            Encoders578.CONTAINER_PACKET,
            ContainerContext(player, -1, -1, container, board.map { if (it == -1) null else Item(it) }.toTypedArray(), false),
        )
    }

    /**
     * Generates a solvable randomized puzzle using legal moves only.
     */
    fun generatePuzzle(solution: List<Int>): MutableList<Int> {
        val puzzle = solution.toMutableList()
        var empty = puzzle.indexOf(-1)
        var previous = -1
        repeat(200) {
            val target = puzzle.indices.filter { it != previous && adjacent(it, empty) }.random()
            val oldEmpty = empty
            clickTile(puzzle, target)
            empty = target
            previous = oldEmpty
        }
        if (puzzle == solution) clickTile(puzzle, puzzle.indices.first { adjacent(it, empty) })
        return puzzle
    }

    /**
     * Restores a saved board if it is a valid, solvable permutation.
     * Generates a new board if the saved layout is missing or invalid.
     *
     * @param player The player whose puzzle is being restored.
     * @param type The puzzle box type.
     * @return The restored or newly generated board.
     */
    fun loadSession(player: Player, type: String): MutableList<Int> {
        val box = requireNotNull(forType(type)) { "Unknown puzzle type: $type" }
        val saved = getAttribute(player, "${box.type}:puzzle:board", "")
        val values = saved.split(',')
        val board = values.mapNotNull { it.toIntOrNull() }
        if (values.size == 25 && board.size == 25 && board.toSet() == box.fullSolution.toSet()) {
            val order = board.filter { it != -1 }.map { box.tiles.indexOf(it) }
            val inversions = order.indices.sumOf { i -> (i + 1 until order.size).count { j -> order[i] > order[j] } }
            if (inversions % 2 == 0) return board.toMutableList()
        }
        removeAttribute(player, "${box.type}:puzzle:done")
        return generatePuzzle(box.fullSolution)
    }

    /**
     * Persists the current puzzle layout for the given player and type.
     *
     * @param player The player whose puzzle is being saved.
     * @param type The puzzle box type.
     * @param board The current puzzle layout.
     */
    fun saveSession(player: Player, type: String, board: List<Int>) {
        setAttribute(player, "/save:$type:puzzle:board", board.joinToString(","))
    }

    /**
     * Persists completion only after a legal move reaches the full solution.
     */
    private fun completeIfSolved(player: Player, session: PuzzleSession) {
        if (session.previewOnly || session.showingHint || session.board != session.box.fullSolution) return
        if (session.box.type == "glider") {
            setAttribute(player, "/save:$GLIDER_DONE", true)
        } else {
            setAttribute(player, "/save:${session.box.type}:puzzle:done", true)
        }
        sendMessage(player, "Congratulations! You've solved the puzzle!")
    }
}
