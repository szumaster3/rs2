package content.region.kandarin.dialogue

import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

@Initializable
class ShopkeeperDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        player("Hello.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npcl(Chathead.THINKING, "So, are you looking to buy weapons? King Lathas keeps us very well stocked.").also {
                stage++
            }
            1 -> options("What do you have?", "No thanks.").also { stage++ }
            2 -> when (buttonId) {
                1 -> playerl(Chathead.HALF_ASKING, "What do you have?").also { stage++ }
                2 -> playerl(Chathead.NEUTRAL, "No thanks.").also { stage = END_DIALOGUE }
            }

            3 -> npc(Chathead.NEUTRAL, "Take a look.").also { stage++ }
            4 -> {
                end()
                openNpcShop(player, NPCs.LATHAS_SHOPKEEPER_561)
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = ShopkeeperDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.LATHAS_SHOPKEEPER_561)
}
