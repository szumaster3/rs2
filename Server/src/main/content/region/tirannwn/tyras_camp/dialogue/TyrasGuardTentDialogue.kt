package content.region.tirannwn.tyras_camp.dialogue

import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.tools.END_DIALOGUE

/**
 * Represents the Tyras Guard at tent dialogue.
 * @author qmqz (original TyrasGuardTent)
 */
class TyrasGuardTentDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player(Chathead.FRIENDLY, "Hello").also { stage++ }
            1 -> npcl(Chathead.HALF_GUILTY, "Sorry, can't stop to talk. You should go to General Hining if you need something.").also { stage = END_DIALOGUE }
        }
    }
}