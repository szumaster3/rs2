package content.region.asgarnia.burthorpe.dialogue

import core.api.openNpcShop
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE

/**
 * Represents the Wistan dialogue.
 * @author 'Vexia
 * @author ovenbread
 * @author Trident101
 */
class WistanDialogue: DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hi!").also { stage++ }
            1 -> npcl(Chathead.FRIENDLY, "Welcome to Burthorpe Supplies. Your last shop before heading north into the mountains!").also { stage++ }
            2 -> npcl(Chathead.HALF_ASKING, "Would you like to buy something?").also { stage++ }
            3 -> options("Yes, please.", "No, thanks.").also { stage++ }
            4 -> when (buttonID) {
                1 -> playerl(Chathead.FRIENDLY, "Yes, please.").also { stage = 5 }
                2 -> playerl(Chathead.FRIENDLY, "No, thanks.").also { stage = END_DIALOGUE }
            }
            5 -> {
                end()
                openNpcShop(player!!, npc!!.id)
            }
        }
    }
}
