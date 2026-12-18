package content.region.fremennik.miscellania.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE

/**
 * @author qmqz
 */
class DonalDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npc(Chathead.OLD_DEFAULT, "What do you want?").also { stage++ }
            1 -> player(Chathead.THINKING, "Just wondering if you were still here.").also { stage++ }
            2 -> npc(Chathead.OLD_DEFAULT, "Of course I'm still here.").also { stage++ }
            3 -> npc(Chathead.OLD_DISTRESSED, "I'm not going near that crack in the wall again.").also { stage++ }
            4 -> npc(Chathead.OLD_DISTRESSED, "Rock falls and so on are fine,", "but sea monsters in caves - never!").also { stage = END_DIALOGUE }
        }
    }
}