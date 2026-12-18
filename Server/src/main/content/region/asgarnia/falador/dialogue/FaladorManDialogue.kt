package content.region.asgarnia.falador.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE

/**
 * Represents the Falador Man house dialogue.
 * @author 'Vexia (original FaladorManHouseDialogue)
 */
class FaladorManDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player(Chathead.HALF_GUILTY, "Hello.").also { stage++ }
            1 -> npc(Chathead.ANNOYED, "What are you doing in my house?").also { stage++ }
            2 -> player(Chathead.HALF_GUILTY, "I was just exploring.").also { stage++ }
            3 -> npc(Chathead.HALF_ASKING, "You're exploring my house?").also { stage++ }
            4 -> player(Chathead.HALF_ASKING, "You don't mind, do you?").also { stage++ }
            5 -> npc(Chathead.HALF_ASKING, "But... why are you exploring in my house?").also { stage++ }
            6 -> player(Chathead.HALF_GUILTY, "Oh, I don't know. I just wandered in, saw you and thought", "it'd be fun to speak to you.").also { stage++ }
            7 -> npc(Chathead.HALF_GUILTY, "... you are very strange...").also { stage++ }
            8 -> player(Chathead.HALF_GUILTY, "Perhaps I should go now.").also { stage++ }
            9 -> npc(Chathead.HALF_GUILTY, "Yes, please go away now.").also { stage = END_DIALOGUE }
        }
    }
}
