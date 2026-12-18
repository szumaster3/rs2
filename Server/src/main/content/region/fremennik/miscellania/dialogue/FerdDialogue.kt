package content.region.fremennik.miscellania.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE

/**
 * @author qmqz
 */
class FerdDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npc(Chathead.OLD_DEFAULT, "Good day, ${if (player!!.isMale) "sir" else "madam"}.").also { stage++ }
            1 -> player(Chathead.THINKING, "What are you doing down here?").also { stage++ }
            2 -> npc(Chathead.OLD_DEFAULT, "Shoring up the walls.").also { stage++ }
            3 -> player(Chathead.ASKING, "What does that do?").also { stage++ }
            4 -> npc(Chathead.OLD_DEFAULT, "Stops them falling down.").also { stage++ }
            5 -> player(Chathead.ASKING, "Oh, I see.").also { stage++ }
            6 -> npc(Chathead.OLD_NOT_INTERESTED, "Aye.", "If you want to chatter, you'd better talk to", "Thorodin over there. I'm working.").also { stage++ }
            7 -> player(Chathead.ASKING, "Okay then.").also { stage = END_DIALOGUE }
        }
    }
}
