package content.region.fremennik.miscellania.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE

/**
 * @author qmqz
 */
class DerrikDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npc(Chathead.FRIENDLY, "Good day, ${if (player!!.isMale) "Sir" else "Madam"}. Can I help you with anything?").also { stage++ }
            1 -> options("Can I use your anvil?", "Nothing, thanks.").also { stage++ }
            2 -> when (buttonID) {
                1 -> player(Chathead.ASKING, "Can I use your anvil?").also { stage++ }
                2 -> player(Chathead.NEUTRAL, "Nothing, thanks.").also { stage = END_DIALOGUE }
            }
            3 -> npc(Chathead.NEUTRAL, "You may.").also { stage = END_DIALOGUE }
        }
    }
}
