package content.region.kandarin.east_ardougne.dialogue.market

import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * Represents the Gem Merchant dialogue.
 */
@Initializable
class GemMerchantDialogue(player: Player? = null) : Dialogue(player) {
    
    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.HAPPY, "Here, look at my lovely gems.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> {
                end()
                openNpcShop(player, NPCs.GEM_MERCHANT_570)
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = GemMerchantDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.GEM_MERCHANT_570)
}
