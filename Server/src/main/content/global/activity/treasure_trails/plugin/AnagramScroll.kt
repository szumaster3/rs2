package content.global.activity.treasure_trails.plugin

import content.global.activity.treasure_trails.ClueLevel
import content.global.activity.treasure_trails.ClueScroll
import content.global.activity.treasure_trails.TreasureTrailManager
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.interaction.Option
import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.NPCs

/**
 * Represents an anagram clue scroll.
 */
abstract class AnagramScroll(
    name: String?,
    clueId: Int,
    private val anagram: String?,
    val npcId: Int,
    level: ClueLevel?,
    val challenge: Int? = null
) : ClueScroll(name, clueId, level, 345) {

    override fun interact(e: Entity, target: Node, option: Option): Boolean {
        val player = e.asPlayer()
        val npc = target.asNpc()
        return handleClue(player, npc)
    }

    override fun read(player: Player) {
        repeat(8) { sendString(player, "", interfaceId, it + 1) }
        super.read(player)
        sendString(player, "<br><br><br><br>This anagram reveals<br>who to speak to next:<br><br><br>$anagram", interfaceId, 1)
    }

    companion object {

        /**
         * Gets the active anagram scroll for a player and NPC.
         */
        fun getClueForNpc(player: Player, npc: NPC): AnagramScroll? {
            player.inventory.toArray()
                .filterNotNull()
                .mapNotNull { getClueScrolls()[it.id] as? AnagramScroll }
                .firstOrNull { it.npcId == npc.id }
                ?.let { return it }

            val clueId = getAttribute(player, "anagram_clue_active", -1)
            val activeClue = getClueScrolls()[clueId] as? AnagramScroll ?: return null
            if (activeClue.npcId != npc.id) return null
            val puzzle = PuzzleBoxPlugin.forId(getAttribute(player, "anagram_puzzle_id", -1))
            return activeClue.takeIf { (puzzle != null && puzzle.type != "glider") || inInventory(player, it.clueId) }
        }

        /**
         * Handles interaction with NPC for clue logic.
         */
        fun handleClue(player: Player, npc: NPC): Boolean {
            val clue = getClueForNpc(player, npc) ?: return false
            val facial = faceAnim(npc.id)

            val activePuzzleId = if (getAttribute(player, "anagram_clue_active", -1) == clue.clueId) {
                getAttribute(player, "anagram_puzzle_id", -1)
            } else -1
            val puzzle = (PuzzleBoxPlugin.forId(activePuzzleId) ?: clue.challenge?.let { PuzzleBoxPlugin.forId(it) })
                ?.takeUnless { it.type == "glider" }
            return if (puzzle != null) {
                handlePuzzleBox(player, npc, clue, puzzle, facial)
            } else {
                if (freeSlots(player) == 0) {
                    sendNPCDialogue(player, npc.id, "Your inventory is full, make some room first.", facial)
                    return true
                }
                handleChallengeScroll(player, npc, clue, facial)
            }
        }

        private fun faceAnim(npcId: Int) = when (npcId) {
            NPCs.ZOGRE_UGLUG_NAR_2039, NPCs.GNOME_BALL_COACH_2802, NPCs.GNOMEREFEREE_635 -> Chathead.OLD_DEFAULT
            else -> Chathead.HALF_ASKING
        }

        /**
         * Handles puzzle box logic.
         */
        private fun handlePuzzleBox(player: Player, npc: NPC, clue: AnagramScroll, puzzle: PuzzleBoxPlugin.PuzzleBox, chatAnim: Chathead): Boolean {
            val active = getAttribute(player, "anagram_clue_active", -1) == clue.clueId &&
                getAttribute(player, "anagram_puzzle_id", -1) == puzzle.id
            val puzzleItem = player.inventory.getItem(Item(puzzle.id))
            if (!active || puzzleItem == null) {
                if (active && inBank(player, puzzle.id)) {
                    sendNPCDialogue(player, npc.id, "Bring me your puzzle box.", chatAnim)
                    return true
                }
                val clueItem = player.inventory.getItem(Item(clue.clueId))
                if (clueItem != null) {
                    player.inventory.replace(Item(puzzle.id), clueItem.slot)
                } else {
                    if (!active) return false
                    if (!addItem(player, puzzle.id)) {
                        sendNPCDialogue(player, npc.id, "Your inventory is full, make some room first.", chatAnim)
                        return true
                    }
                }
                PuzzleBoxPlugin.resetPuzzle(player, puzzle.type)
                setAttribute(player, "/save:anagram_clue_active", clue.clueId)
                setAttribute(player, "/save:anagram_puzzle_id", puzzle.id)
                sendNPCDialogue(player, npc.id, getPuzzleDialogue(npc.id), chatAnim)
                addDialogueAction(player) { p, _ ->
                    sendItemDialogue(p, puzzle.id, "${npc.name} has given you a puzzle box!")
                }
                return true
            }

            if (!PuzzleBoxPlugin.isComplete(player, puzzle.type)) {
                sendNPCDialogue(player, npc.id, "You haven't completed the puzzle yet!", chatAnim)
                return true
            }

            val level = clue.level ?: return false
            val manager = TreasureTrailManager.getInstance(player)
            if (manager.clueId != clue.clueId || manager.trailLength <= 0 || manager.isCompleted) {
                manager.startTrail(clue)
            } else {
                manager.setClue(clue)
            }
            manager.incrementStage()
            val nextClue = if (manager.isCompleted) null else getClue(level)
            val reward = nextClue ?: Item(level.casketId)
            player.inventory.replace(reward, puzzleItem.slot)
            if (nextClue != null) getClueScrolls()[nextClue.id]?.let { manager.setClue(it) }
            PuzzleBoxPlugin.resetPuzzle(player, puzzle.type)
            removeAttributes(player, "anagram_clue_active", "anagram_puzzle_id")
            sendNPCDialogue(player, npc.id, getPuzzleCompleteDialogue(npc.id), chatAnim)
            addDialogueAction(player) { p, _ ->
                sendItemDialogue(p, reward.id, if (nextClue == null) "You've found a casket!" else "You receive another clue scroll.")
            }
            return true
        }

        /**
         * Handles challenge scroll logic.
         */
        private fun handleChallengeScroll(player: Player, npc: NPC, clue: AnagramScroll, chatAnim: Chathead): Boolean {
            val challengeId = clue.challenge ?: return false
            if (inInventory(player, challengeId, 1)) return false

            val clueId = Item(challengeId)
            openDialogue(player, object : DialogueFile() {
                override fun handle(componentID: Int, buttonID: Int) {
                    when (stage) {
                        0 -> npc(chatAnim, "Ah! Here you go!").also { stage++ }
                        1 -> player("What?").also { stage++ }
                        2 -> npc(chatAnim, "I need you to answer this for me.").also { stage++ }
                        3 -> {
                            end()
                            setAttribute(player, "anagram_clue_active", challengeId)
                            addItem(player, clueId.id, 1)
                            val name = getItemName(challengeId).lowercase()
                            sendItemDialogue(player, clueId, "${npc.name} has given you a $name!")
                        }
                    }
                }
            })

            return true
        }

        /**
         * Gets the unique dialogue assigned to clue npc.
         */
        private fun getPuzzleDialogue(npcId: Int) = when (npcId) {
            NPCs.RAMARA_DU_CROISSANT_3827 -> "I've ze puzzle for you to solve."
            NPCs.ZOGRE_UGLUG_NAR_2039 -> "You want puzzle?"
            NPCs.GENERAL_BENTNOZE_RED_4493 -> "Human do puzzle for me!"
            else -> listOf("Oh, I have a puzzle for you to solve.", "Oh, I've been expecting you.", "The solving of this puzzle could be the key to your treasure.").random()
        }

        /**
         * Gets unique completion dialogue.
         */
        private fun getPuzzleCompleteDialogue(npcId: Int) = when (npcId) {
            NPCs.RAMARA_DU_CROISSANT_3827 -> "Zat's wonderful!"
            NPCs.ZOGRE_UGLUG_NAR_2039 -> "Dere you go!"
            NPCs.GENERAL_BENTNOZE_RED_4493 -> "Thank you human!"
            else -> listOf("Here is your reward!", "Well done, traveller.").random()
        }
    }
}
