package content.region.misthalin.varrock.dialogue

import content.global.skill.thieving.ThievingDefinition
import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.dialogue.FaceAnim
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Tea Seller dialogue.
 * @author 'Vexia
 */
@Initializable
class TeaSellerDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        val canTrade = ThievingDefinition.Stall.handleStallCooldown(
            player = player,
            stallName = "TEA_STALL",
            shopNpc = npc,
            guardNpcIds = listOf(NPCs.ARDOUGNE_GUARD_32)
        )
        if (!canTrade) return false

        if (args.size > 1) {
            npc(FaceAnim.FURIOUS, "Hey! Put that back! Those are for display only!")
            stage = END_DIALOGUE
        } else {
            npc(FaceAnim.HALF_GUILTY, "Greetings! Are you in need of refreshment?")
        }

        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("Yes, please.", "No, thanks.", "What are you selling?").also { stage++ }
            1 -> when (buttonId) {
                1 -> player(FaceAnim.HALF_GUILTY, "Yes, please.").also { stage = 2 }
                2 -> player(FaceAnim.HALF_GUILTY, "No, thanks.").also { stage = 3 }
                3 -> player(FaceAnim.HALF_GUILTY, "What are you selling?").also { stage = 4 }
            }

            2 -> {
                end()
                openNpcShop(player, NPCs.TEA_SELLER_595)
            }
            3 -> npc(FaceAnim.HALF_GUILTY, "Well, if you're sure. You know where to come if you do.").also { stage = END_DIALOGUE }
            4 -> npc(FaceAnim.HALF_GUILTY, "Only the most delicious infusion of the leaves of the tea", "plant. Grown in the exotic regions of this world. Buy", "yourself a cup.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = TeaSellerDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.TEA_SELLER_595)
}
