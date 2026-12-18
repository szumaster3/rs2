package content.region.karamja.brimhaven.dialogue

import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * @author 'Vexia
 */
@Initializable
class DavonDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.SUSPICIOUS, "Pssst! Come here if you want to do some amulet", "trading.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("What are you selling?", "What do you mean pssst?", "Why don't you ever restock some types of amulets?").also { stage++ }
            1 -> when (buttonId) {
                1 -> player(Chathead.HALF_ASKING, "What are you selling?").also { stage = 10 }
                2 -> player(Chathead.SUSPICIOUS, "What do you mean pssst?").also { stage = 20 }
                3 -> player(Chathead.HALF_ASKING, "Why don't you ever restock some types of amulets?").also { stage = 30 }
            }
            10 -> {
                end()
                openNpcShop(player, NPCs.DAVON_588)
            }
            20 -> npc(Chathead.SUSPICIOUS, "Errr, I was...I was clearing my throat.").also { stage = END_DIALOGUE }
            30 -> npc(Chathead.HALF_GUILTY, "Some of these amulets are very hard to get. I have to", "wait until an adventurer supplies me.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = DavonDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.DAVON_588)
}
