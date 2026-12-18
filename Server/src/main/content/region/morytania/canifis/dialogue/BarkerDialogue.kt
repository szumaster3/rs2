package content.region.morytania.canifis.dialogue

import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Barker dialogue.
 * @author 'Vexia
 */
@Initializable
class BarkerDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        player(Chathead.HAPPY, "Hello.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.HAPPY, "You are looking for clothes, yes? You look at my", "products! I have very many nice clothes, yes?").also { stage++ }
            1 -> options("Yes, please.", "No, thanks.").also { stage++ }
            2 -> when (buttonId) {
                1 -> player(Chathead.FRIENDLY, "Yes, please.").also { stage++ }
                2 -> player(Chathead.FRIENDLY, "No thanks.").also { stage = 4 }
            }
            3 -> {
                end()
                openNpcShop(player, NPCs.BARKER_1039)
            }
            4 -> npc(Chathead.HALF_GUILTY, "Unfortunate for you, yes?", "Many bargains, won't find elsewhere!").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = BarkerDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.BARKER_1039)
}
