package content.region.asgarnia.port_sarim.dialogue

import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Bartender (Port Sarim) dialogue.
 * @author 'Vexia
 */
@Initializable
class PortSarimBartenderDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        player(Chathead.FRIENDLY, "Good day to you!")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.HAPPY, "Hello there!").also { stage++ }
            1 -> sendOptions(player, "Choose an option:", "Could I buy a beer, please.", "Bye, then.").also { stage++ }
            2 -> when (buttonId) {
                1 -> player(Chathead.HALF_ASKING, "Could I buy a beer, please?").also { stage++ }
                2 -> player(Chathead.FRIENDLY, "Bye, then.").also { stage = 6 }
            }

            3 -> npc(Chathead.FRIENDLY, "Sure, that will be two gold coins, please.").also { stage++ }
            4 -> player(Chathead.FRIENDLY, "Okay, here you go.").also { stage++ }
            5 -> {
                end()
                if (!removeItem(player, Item(Items.COINS_995, 2))) {
                    sendMessage(player, "You need 2 gold coins to buy beer.")
                } else {
                    sendDialogue(player, "You buy a pint of beer.")
                    addItemOrDrop(player, Items.BEER_1917, 1)
                }
            }

            6 -> npc(Chathead.FRIENDLY, "Come back soon!").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.RUSTYANCHOR_BARTENDER_734)
}
