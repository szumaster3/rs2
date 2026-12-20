package content.region.tirannwn.isafdar.lletya.dialogue

import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.tools.END_DIALOGUE

/**
 * Represents the Arvel dialogue.
 * @author qmqz
 */
class ArvelDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npcl(Chathead.HALF_ASKING, "Good day traveller. You are far from home, what brings you here?").also { stage++ }
            1 -> playerl(Chathead.FRIENDLY, "I am a wandering ${if (player!!.isMale) "hero" else "heroine"}. I come here in search of adventure.").also { stage++ }
            2 -> npc(Chathead.FRIENDLY, "Sounds ghastly, I just want to live in peace.").also { stage++ }
            3 -> playerl(Chathead.FRIENDLY, "Unfortunately without people like me, peace doesn't last for long.").also { stage++ }
            4 -> npcl(Chathead.FRIENDLY, "True, but then again most adventurers cause as much trouble as they put right.").also { stage++ }
            5 -> player(Chathead.HALF_THINKING, "You've got a point there... Hmm...").also { stage++ }
            6 -> npcl(Chathead.FRIENDLY, "Well, good day traveller. And always do the right thing.").also { stage = END_DIALOGUE }
        }
    }
}