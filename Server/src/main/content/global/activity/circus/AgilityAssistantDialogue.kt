package content.global.activity.circus

import core.api.getAttribute
import core.api.sendNPCDialogue
import core.api.setAttribute
import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.game.node.entity.player.Player
import shared.consts.NPCs

/**
 * Represents the Agility assistant dialogue.
 */
class AgilityAssistantDialogue : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        val p = player ?: return
        when (stage) {
            0 -> opening(p)
            2 -> options("Yes", "No", "Could you explain it to me again?", feedbackOption(p)).also { stage = 3 }
            3 -> when (buttonID) {
                1 -> {
                    end()
                    CircusActivityPlugin.finishAgility(p)
                }
                2 -> playerl(Chathead.FRIENDLY, "No.").also { stage = 99 }
                3 -> explain()
                4 -> feedback(p)
            }
            10 -> explain()
            11 -> npcl(Chathead.FRIENDLY, "The first ten of these moves are ordered by difficulty, but you're free to attempt any move you wish, regardless of your Agility level. You're just more likely to perform the trick right if you have the recommended Agility level is all.").also { stage++ }
            12 -> npcl(Chathead.FRIENDLY, "The final move shown is the juggling move. To juggle, select the object you want to juggle. The juggling equipment is also rated in the same way as the moves, however, so choose your object carefully!").also { stage++ }
            13 -> playerl(Chathead.FRIENDLY, "Okay, so I can either perform normal moves or juggling moves. I get it.").also { stage++ }
            14 -> npcl(Chathead.FRIENDLY, "Fabulous! Just a few more details: you can only perform 10 moves, whether juggling or normal. At the end of 10 moves you have finished your performance and must dismount.").also { stage++ }
            15 -> npcl(Chathead.FRIENDLY, "You can perform emotes in between moves for extra points! No need to rush through the performance; it's not timed. Finally, you can only perform on the tightrope once a week.").also { stage++ }
            16 -> npcl(Chathead.FRIENDLY, "If you decide you don't feel like completing your performance, you can leave any time by using the ladder, but that will be the end of your performance.").also { stage = 99 }
            30 -> options("Yes", "No").also { stage++ }
            31 -> when (buttonID) {
                1 -> { CircusActivityPlugin.setFeedback(p, ACT, false); end() }
                2 -> playerl(Chathead.FRIENDLY, "No.").also { stage = 99 }
            }
            99 -> end()
        }
    }

    private fun opening(p: Player) {
        when {
            !getAttribute(p, INTRODUCED, false) -> {
                setAttribute(p, INTRODUCED, true)
                npcl(Chathead.FRIENDLY, "Welcome! I'm going to be your assistant when you do your Agility performance.")
                stage = 10
            }
            CircusActivityPlugin.isActive(p, ACT) -> npcl(Chathead.FRIENDLY, "Do you want to end your performance early?").also { stage = 2 }
            CircusActivityPlugin.hasPerformed(p, ACT) -> {
                end()
                sendNPCDialogue(p, NPCs.CRCS_RINGMASTER_INSIDE_8085, CircusActivityPlugin.AGILITY_COMPLETED)
            }
            else -> explain()
        }
    }

    private fun explain() {
        npcl(Chathead.FRIENDLY, "This is a very simple performance. When you mount the rope, you will have access to some new moves.")
        stage = 11
    }

    private fun feedbackOption(p: Player) = if (CircusActivityPlugin.feedbackEnabled(p, ACT))
        "Could you stop telling me how I'm doing?" else "Could you tell me how I'm doing?"

    private fun feedback(p: Player) {
        if (CircusActivityPlugin.feedbackEnabled(p, ACT)) {
            npcl(Chathead.FRIENDLY, "I certainly can. I can't make them stop talking to you, though. I'll just stop telling you if they think your performance is repetitive or not. Do you still want me to stop telling you?")
            stage = 30
        } else {
            CircusActivityPlugin.setFeedback(p, ACT, true)
            npcl(Chathead.FRIENDLY, "Yes.")
            stage = 99
        }
    }

    private companion object {
        val ACT = CircusActivityPlugin.Act.AGILITY
        const val INTRODUCED = "/save:circus:agility-introduced"
    }
}
