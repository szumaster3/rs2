package content.region.kandarin.gnome_stronghold.dialogue

import core.api.addItemOrDrop
import core.api.openNpcShop
import core.api.removeItem
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Barman (Grand Tree) dialogue.
 * @author Broseki (original GnomeBarmanDialogue)
 */
@Initializable
class BarmanGrandTreeDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npcl(Chathead.OLD_NORMAL, "Good day to you. What can I get you to drink?").also { stage = 0 }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("What do you have?", "Nothing thanks.", "Can I buy some ingredients?").also { stage++ }
            1 -> when (buttonId) {
                1 -> playerl(Chathead.HALF_ASKING, "What do you have?").also { stage = 2 }
                2 -> playerl(Chathead.NEUTRAL, "Nothing thanks.").also { stage = 4 }
                3 -> playerl(Chathead.HALF_ASKING, "I was just wanting to buy a cocktail ingredient actually.").also { stage = 5 }
            }
            2 -> npcl(Chathead.OLD_NORMAL, "Here, take a look at our menu.").also { stage++ }
            3 -> {
                end()
                openNpcShop(player, NPCs.BARMAN_849)
            }
            4 -> npcl(Chathead.OLD_NORMAL, "Okay, take it easy.").also { stage = 15 }
            5 -> npcl(Chathead.OLD_NORMAL, "Sure thing, what did you want?").also { stage++ }
            6 -> options("A lemon.", "An orange.", "A cocktail shaker.", "Nothing thanks.").also { stage++ }
            7 -> when (buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "A lemon.").also { stage = 8 }
                2 -> playerl(Chathead.FRIENDLY, "An orange.").also { stage = 10 }
                3 -> playerl(Chathead.FRIENDLY, "A cocktail shaker.").also { stage = 12 }
                4 -> playerl(Chathead.NEUTRAL, "Nothing thanks.").also { stage = 14 }
            }

            8 -> npcl(Chathead.OLD_NORMAL, "20 coins please.").also { stage++ }
            9 -> if (!removeItem(player, Item(Items.COINS_995, 20))) {
                playerl(Chathead.FRIENDLY, "Sorry, I don't have enough coins for that.").also { stage = 15 }
            } else {
                end()
                addItemOrDrop(player, Items.LEMON_2102)
            }

            10 -> npcl(Chathead.OLD_NORMAL, "20 coins please.").also { stage++ }
            11 -> if (!removeItem(player, Item(Items.COINS_995, 20))) {
                playerl(Chathead.FRIENDLY, "Sorry, I don't have enough coins for that.").also { stage = 15 }
            } else {
                end()
                addItemOrDrop(player, Items.ORANGE_2108)
            }

            12 -> npcl(Chathead.OLD_NORMAL, "20 coins please.").also { stage++ }
            13 -> if (!removeItem(player, Item(Items.COINS_995, 20))) {
                playerl(Chathead.FRIENDLY, "Sorry, I don't have enough coins for that.").also { stage = 15 }
            } else {
                end()
                addItemOrDrop(player, Items.COCKTAIL_SHAKER_2025)
            }
            14 -> playerl(Chathead.FRIENDLY, "Actually nothing thanks.").also { stage++ }
            15 -> end()
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = BarmanGrandTreeDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.BARMAN_849)
}