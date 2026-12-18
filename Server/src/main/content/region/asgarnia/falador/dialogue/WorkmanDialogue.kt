package content.region.asgarnia.falador.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE

/**
 * Represents the Workman (Falador) dialogue.
 * @author qmqz (original WorkmanDialogue)
 */
class FaladorWorkmanDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player(Chathead.FRIENDLY, "Hiya.").also { stage++ }
            1 -> npc(Chathead.ANNOYED, "What do you want? I've got work to do!").also { stage++ }
            2 -> player(Chathead.ASKING, "Can you teach me anything?").also { stage++ }
            3 -> npcl(Chathead.ANNOYED, "No - I've got one lousy apprentice already, and that's quite enough hassle! Go away!").also { stage = END_DIALOGUE }
        }
    }
}
