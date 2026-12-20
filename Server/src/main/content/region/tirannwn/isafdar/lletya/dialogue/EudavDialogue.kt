package content.region.tirannwn.isafdar.lletya.dialogue

import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.plugin.Initializable
import core.tools.END_DIALOGUE

/**
 * Represents the Gethin Meilyr dialogue.
 * @author qmqz (original EudavGethinDialogue)
 */
class EudavDialogue: DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player(Chathead.FRIENDLY, "Hello.").also { stage++ }
            1 -> npcl(Chathead.FRIENDLY, "Sorry, I cannot stop or Iona will catch me, we are playing tag!").also { stage = END_DIALOGUE }
        }
    }
}