package content.region.tirannwn.isafdar.lletya.dialogue

import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.tools.END_DIALOGUE

/**
 * Represents the Goreu dialogue.
 * @author qmqz
 */
class GoreuDialogue: DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player(Chathead.FRIENDLY, "Hello.").also { stage++ }
            1 -> npcl(Chathead.FRIENDLY, "Good day, can I help you?").also { stage++ }
            2 -> playerl(Chathead.FRIENDLY, "No thanks I'm just watching the world go by.").also { stage++ }
            3 -> npcl(Chathead.FRIENDLY, "Well I can think of no better place to do it, it is beautiful here is it not?").also { stage++ }
            4 -> playerl(Chathead.FRIENDLY, "Indeed it is.").also { stage = END_DIALOGUE }
        }
    }
}