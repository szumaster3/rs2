package content.region.fremennik.miscellania.dialogue

import core.api.addItemOrDrop
import core.api.addItem
import core.api.amountInInventory
import core.api.freeSlots
import core.api.removeItem
import core.game.dialogue.Dialogue
import core.game.dialogue.FaceAnim
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs
import shared.consts.Items

/**
 * @author qmqz
 */
@Initializable
class FlowerGirlDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(FaceAnim.NEUTRAL, "Hello.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> player(FaceAnim.ASKING, "Good day. What are you doing?").also { stage++ }
            1 -> npc(FaceAnim.NEUTRAL, "I'm selling flowers, 15gp for three. Would you like some?").also { stage++ }
            2 -> options("Yes, please.", "No, thank you.").also { stage++ }
            3 -> when (buttonId) {
                1 -> {
                    stage = END_DIALOGUE
                    val balance = amountInInventory(player, Items.COINS_995)
                    when {
                        balance < 15 -> player(FaceAnim.HALF_THINKING, "I'm sorry, but I don't have 15gp.")
                        balance > 15 && freeSlots(player) == 0 -> player("I don't have enough room.")
                        !removeItem(player, Item(Items.COINS_995, 15)) -> end()
                        addItem(player, Items.FLOWERS_2460) -> npc(FaceAnim.HAPPY, "Thank you! Here you go.")
                        else -> {
                            addItemOrDrop(player, Items.COINS_995, 15)
                            end()
                        }
                    }
                }

                2 -> player(FaceAnim.NEUTRAL, "No, thank you.").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = FlowerGirlDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.MISC_FLOWERGIRL_1378)
}
