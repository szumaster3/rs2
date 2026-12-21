package content.global.activity.circus

import core.api.getAttribute
import core.api.setAttribute
import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.game.node.entity.player.Player

/**
 * Represents the Ranged assistant dialogue.
 */
class RangedAssistantDialogue : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        val p = player ?: return
        when (stage) {
            0 -> opening(p)
            2 -> options("Yes", "No", "Could you explain it to me again?", feedbackOption(p)).also { stage = 3 }
            3 -> when (buttonID) {
                1 -> askWeapon()
                2 -> playerl(Chathead.FRIENDLY, "No.").also { stage = 99 }
                3 -> playerl(Chathead.ASKING, "Can you explain it to me again?").also { stage = 10 }
                4 -> feedback(p)
            }
            4 -> options("Bow and arrow", "Throwing knives", "Throwing axes").also { stage = 5 }
            5 -> {
                end()
                if (buttonID in 1..3) CircusActivityPlugin.startRanged(p, buttonID - 1)
            }
            10 -> npcl(Chathead.FRIENDLY, "Please choose the target you wish to shoot at, either the bullseye or the popinjay, then the shooting spot from which you will attempt to hit the target.").also { stage++ }
            11 -> npcl(Chathead.FRIENDLY, "You can shoot from any shooting spot you like, regardless of your Ranged level, but you're more likely to score a hit if you have the recommended Ranged level.").also { stage++ }
            12 -> npcl(Chathead.FRIENDLY, "You may take 10 shots for the duration of your performance. 5 shots must be at the bullseye and the other 5 must be at the popinjay.").also { stage++ }
            13 -> npcl(Chathead.FRIENDLY, "Once 10 shots have been made, I will ask you to desist, and I will analyse and relay your score to you.").also { stage++ }
            14 -> npcl(Chathead.FRIENDLY, "You may also perform emotes during said performance to 'enliven' said performance. Participate at your leisure; the performance is not timed.").also { stage++ }
            15 -> npcl(Chathead.FRIENDLY, "Should you wish to terminate your performance early, speak to me. You may only do one performance at a time.").also { stage++ }
            // After the explanation only the initial yes and no options are offered.
            16 -> npcl(Chathead.FRIENDLY, UNDERSTAND).also { stage++ }
            17 -> options("Yes", "No").also { stage++ }
            18 -> when (buttonID) {
                1 -> askWeapon()
                2 -> playerl(Chathead.FRIENDLY, "No.").also { stage = 99 }
            }
            20 -> options("Yes", "No").also { stage++ }
            21 -> when (buttonID) {
                1 -> {
                    end()
                    CircusActivityPlugin.finishRanged(p)
                }
                2 -> playerl(Chathead.FRIENDLY, "No.").also { stage = 99 }
            }
            30 -> npcl(Chathead.FRIENDLY, "Certainly. I cannot prevent them from talking, though. I'll simply stop telling you if they think your performance is repetitive or not. Do you still want me to stop telling you?").also { stage++ }
            31 -> options("Yes", "No").also { stage++ }
            32 -> when (buttonID) {
                1 -> { CircusActivityPlugin.setFeedback(p, ACT, false); end() }
                2 -> playerl(Chathead.FRIENDLY, "No.").also { stage = 99 }
            }
            99 -> end()
        }
    }

    private fun opening(p: Player) {
        when {
            CircusActivityPlugin.isActive(p, ACT) -> npcl(Chathead.FRIENDLY, "Do you wish to terminate your performance early?").also { stage = 20 }
            CircusActivityPlugin.hasPerformed(p, ACT) -> npcl(Chathead.FRIENDLY, "You've already done your Ranged performance this week. You should speak to the ringmaster and see if there's anything else you can do.").also { stage = 99 }
            !getAttribute(p, INTRODUCED, false) -> {
                setAttribute(p, INTRODUCED, true)
                npcl(Chathead.FRIENDLY, "Greetings. I am your assistant for the ranged performance. For safety reasons I must now explain to you the rules of the performance.")
                stage = 10
            }
            else -> npcl(Chathead.FRIENDLY, UNDERSTAND).also { stage = 2 }
        }
    }

    private fun askWeapon() {
        npcl(Chathead.FRIENDLY, "Which weapon would you like to use?")
        stage = 4
    }

    private fun feedbackOption(p: Player) = if (CircusActivityPlugin.feedbackEnabled(p, ACT))
        "Could you stop telling me how I'm doing?" else "Could you tell me how I'm doing?"

    private fun feedback(p: Player) {
        if (CircusActivityPlugin.feedbackEnabled(p, ACT)) {
            playerl(Chathead.FRIENDLY, "Could you stop telling me what the audience thinks of my performance? It's distracting.")
            stage = 30
        } else {
            CircusActivityPlugin.setFeedback(p, ACT, true)
            npcl(Chathead.FRIENDLY, "Yes.")
            stage = 99
        }
    }

    private companion object {
        val ACT = CircusActivityPlugin.Act.RANGED
        const val INTRODUCED = "/save:circus:ranged-introduced"
        const val UNDERSTAND = "Do you understand the terms and conditions, and wish to continue with the Ranged performance?"
    }
}
