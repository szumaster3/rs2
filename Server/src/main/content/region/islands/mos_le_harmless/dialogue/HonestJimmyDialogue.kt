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
 * Represents the Honest Jimmy dialogue.
 */
@Initializable
class HonestJimmyDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.FRIENDLY, "You here for the...stuff?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 ->      if (!inInventory(player, Items.BOOK_O_PIRACY_7144)) {
                npcl(Chathead.HALF_ASKING, "Arr? Be ye wantin' te go on account with our gang o' fillibusters?").also { stage = 1 }
            } else {
                playerl(Chathead.ASKING, "What stuff?").also { stage = 4 }
            }

            1 -> npcl(Chathead.FRIENDLY, "The powder monkey be takin' a caulk after gettin' rowdy on bumboo, so there be plenty of room for ye.").also { stage++ }
            2 -> player(Chathead.STRUGGLE, "Riiiiight...").also { stage++ }
            3 -> playerl(Chathead.STRUGGLE, "I'll just be over here if you need me.").also { stage = END_DIALOGUE }
            4 -> npcl(Chathead.NEUTRAL, "Look pal I got the goods if you have the cash.").also { stage++ }
            5 -> npcl(Chathead.HALF_ASKING, "We talkin' the same language yet?").also { stage++ }
            6 -> options("Yes, I am here for the stuff.", "I have no idea what you are talking about.").also { stage++ }
            7 -> when (buttonId) {
                1 -> end().also { openNpcShop(player, NPCs.HONEST_JIMMY_4362) }
                2 -> playerl(Chathead.STRUGGLE, "I have no idea what you are talking about.").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = HonestJimmyDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.HONEST_JIMMY_4362)
}
