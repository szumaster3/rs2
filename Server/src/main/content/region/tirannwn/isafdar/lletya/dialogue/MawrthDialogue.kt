package content.region.tirannwn.isafdar.lletya.dialogue

import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.tools.END_DIALOGUE

/**
 * Represents the Mawrth dialogue.
 * @author qmqz
 */
class MawrthDialogue: DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npcl(Chathead.FRIENDLY, "Those children are nothing but trouble - if I did not watch them all the time, Seren knows what trouble they would get in to!").also { stage++ }
            1 -> player(Chathead.FRIENDLY, "They look old enough to look after themselves.").also { stage++ }
            2 -> npcl(Chathead.FRIENDLY, "They are only 34 and 38, far too young to be left unsupervised.").also { stage++ }
            3 -> player(Chathead.FRIENDLY, "Only!?! How old does that make you?").also { stage++ }
            4 -> npcl(Chathead.HALF_ASKING, "Has no one told you it is rude to ask a lady her age?").also { stage++ }
            5 -> playerl(Chathead.FRIENDLY, "Sorry, I wasn't thinking. Anyway... I'd better stop distracting you.").also { stage++ }
            6 -> npc(Chathead.FRIENDLY, "Okay, See you some other time.").also { stage = END_DIALOGUE }
        }
    }
}