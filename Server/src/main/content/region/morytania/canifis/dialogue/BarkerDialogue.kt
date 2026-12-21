package content.region.morytania.canifis.dialogue

import core.api.openNpcShop
import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Barker dialogue.
 * @author 'Vexia
 */
class BarkerDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player(Chathead.HAPPY, "Hello.").also { stage++ }
            1 -> npc(Chathead.HAPPY, "You are looking for clothes, yes? You look at my", "products! I have very many nice clothes, yes?").also { stage++ }
            2 -> options("Yes, please.", "No, thanks.").also { stage++ }
            3 -> when (buttonID) {
                1 -> player(Chathead.FRIENDLY, "Yes, please.").also { stage++ }
                2 -> player(Chathead.FRIENDLY, "No thanks.").also { stage = 5 }
            }
            4 -> {
                end()
                openNpcShop(player!!, NPCs.BARKER_1039)
            }
            5 -> npc(Chathead.HALF_GUILTY, "Unfortunate for you, yes?", "Many bargains, won't find elsewhere!").also { stage = END_DIALOGUE }
        }
    }
}