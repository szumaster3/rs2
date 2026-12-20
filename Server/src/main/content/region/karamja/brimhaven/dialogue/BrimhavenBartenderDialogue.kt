package content.region.karamja.brimhaven.dialogue

import core.api.addItemOrDrop
import core.api.removeItem
import core.api.sendMessage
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
 * @author 'Vexia
 */
@Initializable
class BrimhavenBartenderDialogue(player: Player? = null) : Dialogue(player) {
    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.HAPPY, "Yohoho me hearty what would you like to drink?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("Nothing, thank you.", "A pint of Grog please.", "A bottle of rum please.").also { stage++ }
            1 -> when (buttonId) {
                1 -> player(Chathead.FRIENDLY, "Nothing, thank you.").also { stage = END_DIALOGUE }
                2 -> player(Chathead.HAPPY, "A pint of Grog please..").also { stage++ }
                3 -> player(Chathead.HAPPY, "A bottle of rum please.").also { stage = 4 }
            }
            2 -> npc(Chathead.FRIENDLY, "One grog coming right up, that'll be three coins.").also { stage++ }
            3 -> {
                if (!removeItem(player, Item(Items.COINS_995, 3))) {
                    player("Sorry, I don't seem to have enough coins.").also { stage = END_DIALOGUE }
                } else {
                    end()
                    addItemOrDrop(player, Items.GROG_1915)
                    sendMessage(player, "You buy a pint of Grog.")
                }
            }
            4 -> npc(Chathead.FRIENDLY, "That'll be 27 coins.").also { stage++ }
            5 -> {
                if (!removeItem(player, Item(Items.COINS_995, 27))) {
                    player("Sorry, I don't seem to have enough coins.").also { stage = END_DIALOGUE }
                } else {
                    end()
                    addItemOrDrop(player, Items.RUM_8940)
                    sendMessage(player, "You buy a bottle of rum.")
                }
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = BrimhavenBartenderDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.DEADMANS_BARTENDER_735)
}
