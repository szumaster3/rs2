package content.region.fremennik.miscellania.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE

/**
 * @author qmqz
 */
class AlvissDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npc(Chathead.OLD_DEFAULT, "Good day, ${if (player!!.isMale) "sir" else "madam"}.").also { stage++ }
            1 -> options("What are you doing down here?", "Good day.").also { stage++ }
            2 -> when (buttonID) {
                1 -> player(Chathead.FRIENDLY, "What are you doing down here?").also { stage++ }
                2 -> player(Chathead.NEUTRAL, "Good day.").also { stage = END_DIALOGUE }
            }
            3 -> npc(Chathead.OLD_DEFAULT, "I'm waiting for my shift, of course.", "We can't dig all the time, you know.").also { stage++ }
            4 -> npc(Chathead.OLD_DEFAULT, "I'm also researching the links between the", "Fremenniks and the Dwarves.").also { stage++ }
            5 -> npc(Chathead.OLD_DEFAULT, "I've found that we have some mythology in common.").also { stage = END_DIALOGUE }
        }
    }
}