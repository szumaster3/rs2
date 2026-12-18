package content.region.asgarnia.taverley.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE

/**
 * Represents the Tegid dialogue.
 * @author 'Vexia (original TeegidDialogue)
 */
class TegidDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player(Chathead.HALF_GUILTY, "So, you're doing laundry, eh?").also { stage++ }
            1 -> npc(Chathead.HALF_GUILTY, "Yeah. What is it to you?").also { stage++ }
            2 -> player(Chathead.HALF_GUILTY, "Nice day for it.").also { stage++ }
            3 -> npc(Chathead.HALF_GUILTY, "Suppose it is.").also { stage = END_DIALOGUE }
        }
    }
}
