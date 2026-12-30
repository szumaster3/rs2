package content.region.islands.mos_le_harmless.dialogue

import core.api.inInventory
import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Mama dialogue.
 * @author 'Vexia
 */
@Initializable
class MamaDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        player("Hello!")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> if (!inInventory(player, Items.BOOK_O_PIRACY_7144)) {
                npcl(Chathead.HALF_ASKING, "Ar, darlin'! How might ya' Mama help ye?").also { stage++ }
            } else {
                npcl(Chathead.HALF_ASKING, "Hello stranger, you come for a drink?").also { stage = 4 }
            }
            1 -> npcl(Chathead.FRIENDLY, "The powder monkey be takin' a caulk after gettin' rowdy on bumboo, so there be plenty of room for ye.").also { stage++ }
            2 -> player(Chathead.STRUGGLE, "Riiiiight...").also { stage++ }
            3 -> playerl(Chathead.STRUGGLE, "I'll just be over here if you need me.").also { stage = END_DIALOGUE }
            4 -> playerl(Chathead.HALF_ASKING, "What sort of drinks do you have?").also { stage++ }
            5 -> npcl(Chathead.FRIENDLY, "We got some cold beers, some warm stews and some 'rum'.").also { stage++ }
            6 -> playerl(Chathead.HALF_ASKING, "Not, Captain Braindeath's 'rum'?").also { stage++ }
            7 -> npcl(Chathead.FRIENDLY, "Yes! There was some sorta problem at the brewery, but they got it all sorted out now.").also { stage++ }
            8 -> npcl(Chathead.HALF_ASKING, "You wanna buy something?").also { stage++ }
            9 -> options("Yes", "No").also { stage++ }
            10 -> when (buttonId) {
                1 -> end().also { openNpcShop(player, NPCs.FEVER_MAMA_LA_FIETTE_3164) }
                2 -> player("Nevermind.").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = MamaDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.FEVER_MAMA_LA_FIETTE_3164)
}
