package content.region.misthalin.barbarian_village.stronghold_of_security

import core.api.*
import core.game.interaction.InterfaceListener
import core.game.node.entity.player.Player
import shared.consts.Components
import shared.consts.Items

/**
 * @author Tyler Telis (original PlayerSafetyTest)
 * @author Vexia (original PlayerSafetyTest)
 * @author gregf36665 (original PlayerSafetyTest)
 */
class PlayerSafetyTestInterface : InterfaceListener {
    companion object {
        private const val ANSWER_ATTRIBUTE = "player-safety:exam-answer"

        /*
         * List of test questions for the player safety exam.
         */

        private val testQuestions =
            listOf(
                TestQuestion(Components.PLAYER_SAFETY_EXAM_697, 26, mapOf(4 to 37, 3 to 40, 5 to 43), 4, 48),
                TestQuestion(Components.PLAYER_SAFETY_EXAM_699, 20, mapOf(4 to 31, 3 to 34), 4, 39),
                TestQuestion(Components.PLAYER_SAFETY_EXAM_707, 20, mapOf(3 to 31, 4 to 35), 3, 40),
                TestQuestion(Components.PLAYER_SAFETY_EXAM_710, 20, mapOf(9 to 31, 10 to 34), 9, 39),
                TestQuestion(Components.PLAYER_SAFETY_EXAM_704, 26, mapOf(10 to 37, 12 to 43, 11 to 40), 10, 48),
                TestQuestion(Components.PLAYER_SAFETY_EXAM_708, 29, mapOf(12 to 43, 13 to 40), 13, 48),
                TestQuestion(Components.PLAYER_SAFETY_EXAM_696, 20, mapOf(4 to 31, 3 to 34), 4, 39),
                TestQuestion(Components.PLAYER_SAFETY_EXAM_705, 26, mapOf(10 to 40, 11 to 43, 12 to 37), 12, 48),
            )
    }

    private class TestQuestion(
        val interfaceId: Int,
        val baseChild: Int,
        val answers: Map<Int, Int>,
        val correctOption: Int,
        val nextButton: Int,
    )

    /*
     * Finalizes the test for the player.
     */

    private fun completedTest(player: Player) {
        closeInterface(player)
        player.savedData.globalData.setTestStage(2)
        sendMessage(player, "Well done! You completed the exam.")
        sendDialogueLines(
            player,
            "Congratulations! The test has been completed. Hand the paper in to",
            "Professor Henry for marking.",
        )
    }

    override fun defineInterfaceListeners() {
        testQuestions.forEachIndexed { index, question ->
            onClose(question.interfaceId) { player, _ ->
                removeAttribute(player, ANSWER_ATTRIBUTE)
                return@onClose true
            }
            onNative(question.interfaceId) { player, component, operation, buttonID, slot, _ ->
                if (operation != 0 || slot != -1 || player.interfaceManager.opened !== component) return@onNative false
                if (player.savedData.globalData.getTestStage() != 1 || !inInventory(player, Items.TEST_PAPER_12626)) {
                    closeInterface(player)
                    return@onNative true
                }

                val answer = getAttribute(player, ANSWER_ATTRIBUTE, -1)
                val feedback = question.answers[buttonID]
                if (feedback != null) {
                    if (answer == -1) {
                        setAttribute(player, ANSWER_ATTRIBUTE, buttonID)
                        setComponentVisibility(player, question.interfaceId, question.baseChild, false)
                        setComponentVisibility(player, question.interfaceId, feedback, false)
                    }
                    return@onNative true
                }
                if (buttonID != question.nextButton || answer == -1) return@onNative false

                val nextIndex = if (answer == question.correctOption) index + 1 else index
                val nextQuestion = testQuestions.getOrNull(nextIndex)
                if (nextQuestion == null) completedTest(player) else openInterface(player, nextQuestion.interfaceId)
                return@onNative true
            }
        }
    }
}
