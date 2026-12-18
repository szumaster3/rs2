package content.region.kandarin.east_ardougne.dialogue

import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Aemad dialogue.
 */
@Initializable
class AemadDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.HAPPY, "Hello, you look like a bold adventurer. You've come to the", "right place for adventurers' equipment.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("Oh, that sounds interesting.", "How should I use your shop?", "No, sorry, I've come to the wrong place.").also { stage++ }
            1 -> when (buttonId) {
                1 -> {
                    end()
                    openNpcShop(player, npc.id)
                }
                2 -> npc(Chathead.HAPPY, "I'm glad you ask! You can buy as many of the items", "stocked as you wish. You can also sell most items to the", "shop.").also { stage = 0 }
                3 -> npc(Chathead.HALF_GUILTY, "Hmph. Well, perhaps next time you'll need something", "from me?").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = AemadDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.AEMAD_590, NPCs.KORTAN_591)
}
