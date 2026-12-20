package content.region.tirannwn.isafdar.lletya.dialogue

import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.tools.END_DIALOGUE

/**
 * Represents the Kelyn dialogue.
 * @author qmqz
 */
class KelynDialogue: DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player(Chathead.FRIENDLY, "Hello.").also { stage++ }
            1 -> npcl(Chathead.FRIENDLY, "Huh... Oh sorry, you made me jump. I was miles away, day dreaming.").also { stage++ }
            2 -> player(Chathead.HALF_ASKING, "About what may I ask?").also { stage++ }
            3 -> npcl(Chathead.FRIENDLY, "I was thinking about the crystal spires of Prifddinas.").also { stage++ }
            4 -> player(Chathead.FRIENDLY, "It must be beautiful, I've only seen the city walls.").also { stage++ }
            5 -> npcl(Chathead.FRIENDLY, "I have never seen it, all I know are the stories. I hope that changes one day.").also { stage = END_DIALOGUE }
        }
    }
}