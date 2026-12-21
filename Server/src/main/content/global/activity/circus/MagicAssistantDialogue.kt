package content.global.activity.circus

import core.api.getAttribute
import core.api.setAttribute
import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.game.node.entity.player.Player

/**
 * Represents the Magic assistant dialogue.
 */
class MagicAssistantDialogue : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        val p = player ?: return
        when (stage) {
            0 -> opening(p)
            1 -> playerl(Chathead.FRIENDLY, "Okay.").also { stage = 10 }
            2 -> options("Yes", "No", "Could you explain it to me again?", feedbackOption(p)).also { stage = 3 }
            3 -> when (buttonID) {
                1 -> { end(); CircusActivityPlugin.startMagic(p) }
                2 -> playerl(Chathead.FRIENDLY, "No.").also { stage = 99 }
                3 -> playerl(Chathead.ASKING, "Can you explain it to me again?").also { stage = 10 }
                4 -> feedback(p)
            }
            10 -> npcl(Chathead.FRIENDLY, "Course I can. There are four kinds of spells ya can perform. Levitation, teleportation, alchemy and elemental.").also { stage++ }
            11 -> npcl(Chathead.FRIENDLY, "The ring is filled with animals and props for ya to perform them spells on. Certain spells will only work on certain props and animals though.").also { stage++ }
            12 -> npcl(Chathead.FRIENDLY, "Give 'em a try and see what happens. Oh, but I'd best tell ya, the props and animals all have different difficulty ratings,").also { stage++ }
            13 -> npcl(Chathead.FRIENDLY, "which suggest the skill level most likely to grant ya success, but ya welcome to try any ya like.").also { stage++ }
            14 -> npcl(Chathead.FRIENDLY, "Last thing: you can only perform 10 spells. At the end of 'em I'll tell ya how ya done.").also { stage++ }
            15 -> npcl(Chathead.FRIENDLY, "Oh, and ya can do emotes in between moves to keep things fresh. The audience love that.").also { stage++ }
            16 -> npcl(Chathead.FRIENDLY, "No need to speed through 'em though, the performance ain't timed. If ya wanna finish yar performance early, just come speak to me.").also { stage++ }
            17 -> npcl(Chathead.FRIENDLY, "Ya can only do one performance at a time.").also { stage++ }
            18 -> opening(p)
            20 -> options("Yes", "No", feedbackOption(p)).also { stage++ }
            21 -> when (buttonID) {
                1 -> {
                    end()
                    CircusActivityPlugin.finishMagic(p)
                }
                2 -> playerl(Chathead.FRIENDLY, "No.").also { stage = 99 }
                3 -> feedback(p)
            }
            30 -> npcl(Chathead.FRIENDLY, "I certainly can. I can't make them stop yakking to ya, though.").also { stage++ }
            31 -> npcl(Chathead.FRIENDLY, "I'll just stop tellin' ya if they think yar performance is repetitive or not. Do ya still want me to stop telling you?").also { stage++ }
            32 -> options("Yes", "No").also { stage++ }
            33 -> when (buttonID) {
                1 -> { CircusActivityPlugin.setMagicFeedback(p, false); end() }
                2 -> playerl(Chathead.FRIENDLY, "No.").also { stage = 99 }
            }
            99 -> end()
        }
    }

    private fun opening(p: Player) {
        when {
            CircusActivityPlugin.isMagicActive(p) -> npcl(Chathead.FRIENDLY, "Do ya wanna end yar performance early?").also { stage = 20 }
            CircusActivityPlugin.hasPerformedMagic(p) -> npcl(Chathead.FRIENDLY, "Ya've already done yar Magic performance this week. Ya should speak to the ringmaster and see if there's anything else ya can do.").also { stage = 99 }
            !getAttribute(p, "/save:circus:magic-introduced", false) -> {
                setAttribute(p, "/save:circus:magic-introduced", true)
                npcl(Chathead.FRIENDLY, "Howdy! I'm your assistant for the Magic performance. As it's yar first time I'm gunna give ya a run down on what happens.")
                stage = 1
            }
            else -> npcl(Chathead.FRIENDLY, "Do ya want to start yar Magic performance?").also { stage = 2 }
        }
    }

    private fun feedbackOption(p: Player) = if (CircusActivityPlugin.magicFeedback(p))
        "Could you stop telling me how I'm doing?" else "Could you tell me how I'm doing?"

    private fun feedback(p: Player) {
        if (CircusActivityPlugin.magicFeedback(p)) {
            playerl(Chathead.FRIENDLY, "Could you stop telling me what the audience thinks of my performance? It's distracting.")
            stage = 30
        } else {
            CircusActivityPlugin.setMagicFeedback(p, true)
            npcl(Chathead.FRIENDLY, "Yes.")
            stage = 99
        }
    }
}
