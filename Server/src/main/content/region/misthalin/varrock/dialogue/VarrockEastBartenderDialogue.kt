package content.region.misthalin.varrock.dialogue

import core.api.sendMessage
import core.api.addItemOrDrop
import core.api.freeSlots
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.world.GameWorld.settings
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs
import shared.consts.Items

/**
 * Represents the Bartender (East Varrock) dialogue.
 * @author 'Vexia
 */
@Initializable
class VarrockEastBartenderDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.FRIENDLY, "What can I do yer for?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options(
                "A glass of your finest ale please.",
                "Can you recommend where an adventurer might make his fortune?",
                "Do you know where I can get some good equipment?"
            ).also { stage++ }
            1 -> when (buttonId) {
                1 -> player(Chathead.HAPPY, "A glass of your finest ale please.").also { stage = 10 }
                2 -> player(Chathead.ASKING, "Can you recommend where an adventurer might make", "his fortune?").also { stage = 20 }
                3 -> player(Chathead.ASKING, "Do you know where I can get some good equipment?").also { stage = 30 }
            }
            10 -> npc(Chathead.FRIENDLY, "No problemo. That'll be 2 coins.").also { stage++ }
            11 -> if (freeSlots(player) == 0 && player.inventory.getAmount(Items.COINS_995) > 2) {
                end()
                sendMessage(player, "You don't have enough inventory space.")
            } else if (player.inventory.remove(Item(Items.COINS_995, 2))) {
                addItemOrDrop(player, Items.BEER_1917)
                end()
                sendMessage(player, "You buy a pint of beer.")
            } else {
                end()
                sendMessage(player, "You need 2 coins to buy ale.")
            }
            20 -> npc(Chathead.NEUTRAL, "Ooh I don't know if I should be giving away information,", "makes the computer game too easy.").also { stage++ }
            21 -> options("Oh ah well...", "Computer game? What are you talking about?", "Just a small clue?").also { stage++ }
            22 -> when (buttonId) {
                1 -> player(Chathead.HALF_GUILTY, "Oh ah well...").also { stage = END_DIALOGUE }
                2 -> player(Chathead.ASKING, "Computer game? What are you talking about?").also { stage = 160 }
                3 -> player(Chathead.THINKING, "Just a small clue?").also { stage = 170 }
            }
            160 -> npc(Chathead.THINKING, "This world around us... is a computer game.... called", settings!!.name + ".").also { stage++ }
            161 -> player(Chathead.HALF_THINKING, "Nope, still don't understand what you are talking about.", "What's a computer?").also { stage++ }
            162 -> npc(Chathead.THINKING, "It's a sort of magic box thing, which can do all sorts of", "stuff.").also { stage++ }
            163 -> player(Chathead.WORRIED, "I give up. You're obviously completely mad.").also { stage = END_DIALOGUE }
            30 -> npc(Chathead.FRIENDLY, "Well, there's the sword shop across the road, or there's", "also all sorts of shops up around the market.").also { stage = END_DIALOGUE }
            170 -> npc(Chathead.NEUTRAL, "Go and talk to the bartender at the Holly Boar Inn, he", "doesn't seem to mind giving away clues.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = VarrockEastBartenderDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.BLUEMOON_BARTENDER_733)
}
