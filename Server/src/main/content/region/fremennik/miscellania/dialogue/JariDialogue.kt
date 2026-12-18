package content.region.fremennik.miscellania.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE

/**
 * @author qmqz
 */
class JariDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npc(Chathead.OLD_DEFAULT, "Good day, ${if(player!!.isMale) "sir" else "madam"}.").also { stage++ }
            1 -> options("What are you doing down here?", "Good day.").also { stage++ }
            2 -> when (buttonID) {
                1 -> player(Chathead.FRIENDLY, "What are you doing down here?").also { stage++ }
                2 -> player(Chathead.NEUTRAL, "Good day.").also { stage = END_DIALOGUE }
            }
            3 -> npc(Chathead.OLD_DEFAULT, "I'm waiting to work on the digging.").also { stage++ }
            4 -> npc(Chathead.OLD_HAPPY, "It's the first excavation I've worked on,", "and I'm looking forward to it.").also { stage = END_DIALOGUE }
        }
    }
}