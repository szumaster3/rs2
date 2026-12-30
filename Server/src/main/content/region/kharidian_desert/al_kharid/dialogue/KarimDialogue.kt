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
 * Represents the Karim dialogue.
 * @author 'Vexia
 */
@Initializable
class KarimDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args.firstOrNull() as? NPC ?: return false
        npcl(Chathead.HALF_ASKING, "Would you like to buy a nice kebab? Only one gold.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("I think I'll give it a miss.", "Yes please.", "What do you think of Ali Morrisane?").also { stage++ }
            1 -> when (buttonId) {
                1 -> player(Chathead.HALF_GUILTY, "I think I'll give it a miss.").also { stage = END_DIALOGUE }
                2 -> player(Chathead.HAPPY, "Yes please.").also { stage++ }
                3 -> player(Chathead.HALF_ASKING, "What do you think of Ali Morrisane?").also { stage = 3 }
            }
            2 -> {
                if (freeSlots(player) == 0 && amountInInventory(player, Items.COINS_995) > 1) {
                    player(Chathead.SAD, "I don't have enough room, sorry.")
                    stage = END_DIALOGUE
                } else if (!removeItem(player, Item(Items.COINS_995, 1), Container.INVENTORY)) {
                    sendMessage(player, "You can't afford that.")
                    npcl(Chathead.NEUTRAL, "Come back when you have some.").also { stage = END_DIALOGUE }
                } else if (!addItem(player, Items.KEBAB_1971, 1, Container.INVENTORY)) {
                    addItemOrDrop(player, Items.COINS_995)
                    player(Chathead.SAD, "I don't have enough room, sorry.")
                    stage = END_DIALOGUE
                } else {
                    end()
                    sendMessage(player, "You buy a kebab.")
                }
            }
            3 -> npcl(Chathead.HALF_GUILTY, "I don't like him. He makes all these claims about being the best salesman in the world, and he even has some thugs that he's hired to threaten us.").also { stage++ }
            4 -> npcl(Chathead.HALF_GUILTY, "One of them came round here and threatened to cut my head off if I didn't cooperate with them!").also { stage++ }
            5 -> npcl(Chathead.HALF_GUILTY, "I've also heard some rumours about them from my friend Isma'il in Pollnivneach...").also { stage++ }
            6 -> player(Chathead.HALF_ASKING, "What sort of rumours?").also { stage++ }
            7 -> npcl(Chathead.HALF_GUILTY, "Apparently he has men there as well, who have also been threatening people.").also { stage++ }
            8 -> npcl(Chathead.HALF_GUILTY, "And it's said that they even intend to steal from the ruler of Al Kharid himself!").also { stage++ }
            9 -> player(Chathead.HALF_ASKING, "Really?").also { stage++ }
            10 -> npcl(Chathead.HALF_ASKING, "That's what I've heard. Anyway, are you sure you wouldn't like a kebab?").also { stage = 0 }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = KarimDialogue(player)
    override fun getIds(): IntArray = intArrayOf(NPCs.KARIM_543)
}
