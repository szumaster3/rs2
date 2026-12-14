package content.region.fremennik.neitiznot.dialogue

import core.api.addItem
import core.api.amountInInventory
import core.api.freeSlots
import core.api.getAttribute
import core.api.hasAnItem
import core.api.sendMessage
import core.api.removeItem
import core.api.sendItemDialogue
import core.game.dialogue.Dialogue
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Mawnis Burowgar dialogue.
 * @author Vexia
 */
@Initializable
class MawnisBurowgarDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc("It makes me proud to know that the helm of my", "ancestors will be worn in battle.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc("I thank you on behalf of all my kinsmen ${getAttribute(player, "fremennikname", player.username)}.").also { stage++ }
            1 -> {
                if (hasAnItem(player, Items.HELM_OF_NEITIZNOT_10828).container != null) {
                    end()
                    return true
                }
                player("Ah yes, about that beautiful helmet.").also { stage++ }
            }
            2 -> npc("You mean the priceless heirloom that I have to you as", "a sign of my trust and gratitude?").also { stage++ }
            3 -> player("Err yes, that one. I may have mislaid it.").also { stage++ }
            4 -> npc("It's a good job I have alert and loyal men who notice", "when something like this is left lying around and picks it", "up.").also { stage++ }
            5 -> npc("I'm afraid I'm going to have to charge you a", "50,000GP handling cost.").also { stage++ }
            6 -> {
                if (hasAnItem(player, Items.HELM_OF_NEITIZNOT_10828).container != null) {
                    end()
                    return true
                }
                val price = 50_000
                val coins = amountInInventory(player, Items.COINS_995)
                if (coins > price && freeSlots(player) == 0) {
                    end()
                    sendMessage(player, "You don't have enough inventory space.")
                    return true
                }
                if (coins < price || !removeItem(player, Item(Items.COINS_995, price))) {
                    player("I don't have that much money on me.")
                    stage++
                } else {
                    end()
                    if (!addItem(player, Items.HELM_OF_NEITIZNOT_10828)) {
                        addItem(player, Items.COINS_995, price)
                        return true
                    }
                    sendItemDialogue(player, Items.HELM_OF_NEITIZNOT_10828, "The Burgher hands you his crown.")
                }
            }

            7 -> npc("Well, come back when you do.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = MawnisBurowgarDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.MAWNIS_BUROWGAR_5504)
}
