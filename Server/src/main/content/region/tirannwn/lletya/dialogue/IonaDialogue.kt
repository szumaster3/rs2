package content.region.tirannwn.lletya.dialogue

import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.tools.END_DIALOGUE

/**
 * Represents the Iona dialogue.
 * @author qmqz
 */
class IonaDialogue: DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player(Chathead.FRIENDLY, "Hello.").also { stage++ }
            1 -> npcl(Chathead.FRIENDLY, "I can never catch Eoin, he is just too fast, I am always 'It'.").also { stage = END_DIALOGUE }
        }
    }
}