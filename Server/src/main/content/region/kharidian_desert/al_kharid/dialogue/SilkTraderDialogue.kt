package content.region.kharidian_desert.al_kharid.dialogue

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
 * Represents the Silk Trader dialogue.
 * @author 'Vexia (original SilkTradeDialogue)
 */
@Initializable
class SilkTraderDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args.firstOrNull() as? NPC ?: return false
        npc(Chathead.HAPPY, "Do you want to buy any fine silks?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("How much are they?", "No, silk doesn't suit me.").also { stage++ }
            1 -> when (buttonId) {
                1 -> player(Chathead.HALF_ASKING, "How much are they?").also { stage++ }
                2 -> player(Chathead.HALF_GUILTY, "No, silk doesn't suit me.").also { stage = END_DIALOGUE }
            }
            2 -> npc(Chathead.NEUTRAL, "3gp.").also { stage++ }
            3 -> options("No, that's too much for me.", "Okay, that sounds good.").also { stage++ }
            4 -> when (buttonId) {
                1 -> player(Chathead.HALF_GUILTY, "No, that's too much for me.").also { stage++ }
                2 -> player(Chathead.HALF_GUILTY, "Okay, that sounds good.").also { stage = 10 }
            }
            5 -> npc(Chathead.HALF_GUILTY, "2 gold coins and that's as low as I'll go.").also { stage++ }
            6 -> npc(Chathead.ANNOYED, "I'm not selling it for any less. You'll only go and sell it", "in Varrock for a profit.").also { stage++ }
            7 -> options("2 gold coins sounds good.", "No really, I don't want it.").also { stage++ }
            8 -> when (buttonId) {
                1 -> player(Chathead.HAPPY, "2 gold coins sounds good.").also { stage++ }
                2 -> end()
            }

            9, 10 -> {
                val price = if (stage == 9) 2 else 3
                val coins = amountInInventory(player, Items.COINS_995)
                if (freeSlots(player) == 0 && coins > price) {
                    player(Chathead.HALF_GUILTY, "I don't have enough room, sorry.").also { stage = END_DIALOGUE }
                } else if (coins < price || !removeItem(player, Item(Items.COINS_995, price))) {
                    end()
                    sendMessage(player, "You need $price gold coins to buy silk.")
                } else if (!addItem(player, Items.SILK_950, 1)) {
                    addItemOrDrop(player, Items.COINS_995, price)
                    player(Chathead.HALF_GUILTY, "I don't have enough room, sorry.").also { stage = END_DIALOGUE }
                } else {
                    end()
                    sendMessage(player, "You buy some silk for $price gold coins.")
                }
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = SilkTraderDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.SILK_TRADER_539)
}
