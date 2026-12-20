package content.region.tirannwn.isafdar.lletya.dialogue

import core.api.openNpcShop
import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.tools.END_DIALOGUE

/**
 * Represents the Gethin Meilyr dialogue.
 * @author qmqz (original EudavGethinDialogue)
 */
class EudavDialogue: DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npc(Chathead.FRIENDLY, "Can I help you at all?").also { stage++ }
            1 -> options("Yes please. What are you selling?", "No thanks.").also { stage++ }
            2 -> when (buttonID) {
                1 -> {
                    end()
                    openNpcShop(player!!, npc!!.id)
                }
                2 -> player(Chathead.FRIENDLY, "No thanks.").also { stage = END_DIALOGUE }
            }
        }
    }
}
