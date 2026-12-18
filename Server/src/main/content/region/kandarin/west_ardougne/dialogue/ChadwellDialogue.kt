package content.region.kandarin.west_ardougne.dialogue

import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Chadwell dialogue.
 * @author qmqz
 */
@Initializable
class ChadwellDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.FRIENDLY, "Good day. What can I get you?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("Let's see what you've got.", "Nothing thanks.").also { stage++ }
            1 -> when (buttonId) {
                1 -> player(Chathead.FRIENDLY, "Let's see what you've got.").also { stage++ }
                2 -> player(Chathead.FRIENDLY, "Nothing thanks.").also { stage = 3 }
            }
            2 -> {
                end()
                openNpcShop(player, NPCs.CHADWELL_971)
            }
            3 -> npc(Chathead.FRIENDLY, "Okay then.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = ChadwellDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.CHADWELL_971)
}
