package content.region.kandarin.feldip_hills.mobilising_armies_camp.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE

/**
 * Represents the Junior Cadet Nirol dialogue.
 */
class JuniorCadetNirolDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when(stage) {
            0 -> playerl(Chathead.HALF_ASKING, "Hello. What do you do here?").also { stage++ }
            1 -> npcl(Chathead.OLD_NEUTRAL, "I'm the token gnome round here at the moment. Most officers think I'm here to to make drinks and serve gnome snacks.").also { stage++ }
            2 -> playerl(Chathead.HALF_GUILTY, "It's a start, I guess.").also { stage++ }
            3 -> npcl(Chathead.OLD_NEUTRAL, "Pfft. Just you wait till my gnome unit comes back from battle, then I'll show 'em.").also { stage++ }
            4 -> playerl(Chathead.HALF_GUILTY, "Good luck with that.").also { stage = END_DIALOGUE }
        }
    }
}