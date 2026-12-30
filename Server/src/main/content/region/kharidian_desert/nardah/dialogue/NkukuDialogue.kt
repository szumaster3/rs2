package content.region.kharidian_desert.nardah.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE

/**
 * Represents the Nkuku dialogue.
 */
class NkukuDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player(Chathead.FRIENDLY, "Good day to you.").also { stage++ }
            1 -> npc(Chathead.FRIENDLY, "May Saradomin be with you.").also { stage = END_DIALOGUE }
        }
    }
}
