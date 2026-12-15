package content.region.fremennik.miscellania.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.FaceAnim
import core.tools.END_DIALOGUE

/**
 * @author qmqz
 */
class DerrikDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npc(FaceAnim.FRIENDLY, "Good day, ${if (player!!.isMale) "Sir" else "Madam"}. Can I help you with anything?").also { stage++ }
            1 -> options("Can I use your anvil?", "Nothing, thanks.").also { stage++ }
            2 -> when (buttonID) {
                1 -> player(FaceAnim.ASKING, "Can I use your anvil?").also { stage++ }
                2 -> player(FaceAnim.NEUTRAL, "Nothing, thanks.").also { stage = END_DIALOGUE }
            }
            3 -> npc(FaceAnim.NEUTRAL, "You may.").also { stage = END_DIALOGUE }
        }
    }
}
