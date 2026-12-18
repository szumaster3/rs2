package content.region.asgarnia.burthorpe.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE

/**
 * Represents the Unferth dialogue.
 * @author ovenbread
 * @author Trident101
 */
class UnferthDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        /*
         * when (stage) {
         * START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hi Unferth. How are you doing?").also { stage++ }
         * 1 -> npcl(Chathead.FRIENDLY, "It's just not the same without Bob around.").also { stage++ }
         * 2 -> playerl(Chathead.FRIENDLY, "I'm so sorry Unferth.").also { stage++ }
         * 3 -> npcl(Chathead.FRIENDLY, "Gertrude asked me if I'd like one of her new kittens. I don't think I'm ready for that yet.").also { stage++ }
         * 4 -> playerl(Chathead.FRIENDLY, "Give it time. Things will get better, I promise.").also { stage++ }
         * 5 -> npcl(Chathead.FRIENDLY, "Thanks ${player.name}.").also { stage = END_DIALOGUE }
         * }
         */

        when (stage) {
            START_DIALOGUE -> npcl(Chathead.GUILTY, "Hello.").also { stage++ }
            1 -> playerl(Chathead.HALF_ASKING, "What's wrong?").also { stage++ }
            2 -> npcl(Chathead.GUILTY, "It's fine. Nothing for you to worry about.").also { stage = END_DIALOGUE }
        }
    }
}
