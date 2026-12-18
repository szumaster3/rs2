package content.region.asgarnia.falador.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE

/**
 * Represents the Narfs dialogue.
 * @author 'Vexia
 */
class NarfsDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> playerl(Chathead.LAUGH, "That's a funny name you've got.").also { stage++ }
            1 -> npc(Chathead.ASKING, "'Narf'? You think that's funny?", "At least I Don't call myself '" + player?.username + "' ", "Where did you get a name like that?").also { stage++ }
            2 -> player(Chathead.FRIENDLY, "It seemed like a good idea at the time!").also { stage++ }
            3 -> npc(Chathead.ANGRY, "Bah!").also { stage = END_DIALOGUE }
        }
    }
}
