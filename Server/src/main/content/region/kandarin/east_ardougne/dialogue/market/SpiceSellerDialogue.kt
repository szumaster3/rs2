package content.region.kandarin.east_ardougne.dialogue.market

import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Spice Seller dialogue.
 */
@Initializable
class SpiceSellerDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.HAPPY, "Are you interested in buying or selling spice?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("Yes.", "No.").also { stage++ }
            1 -> when (buttonId) {
                1 -> {
                    end()
                    openNpcShop(player, NPCs.SPICE_MERCHANT_572)
                }

                2 -> player(Chathead.HALF_GUILTY, "No, thanks.").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = SpiceSellerDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.SPICE_MERCHANT_572)
}
