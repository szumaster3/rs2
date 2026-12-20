package content.region.karamja.dialogue

import content.region.karamja.plugin.KaramjaPlugin
import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Tiadeche dialogue.
 */
@Initializable
class TiadecheDialogue(player: Player? = null) : Dialogue(player) {

    private val randomConversation = arrayOf("Just leave a depressed fish hunter alone...", "I'll never be able to catch a Karambwan...", "Go away! Can't you see I'm concentrating?")

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (!KaramjaPlugin.canTradeWithTiadeche(player)) {
            npcl(Chathead.NEUTRAL, randomConversation.random()).also { stage = END_DIALOGUE }
        } else {
            player("Hello, Tiadeche.")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.HALF_ASKING, "Hello, Bwana! Would you like to buy some Karambwan?").also { stage++ }
            1 -> options("Yes", "No.").also { stage++ }
            2 -> when (buttonId) {
                1 -> {
                    end()
                    if (KaramjaPlugin.canTradeWithTiadeche(player)) openNpcShop(player, NPCs.TBWT_TIADECHE_FINAL_1164)
                }
                2 -> npc(Chathead.FRIENDLY, "Very well. Let me know if you change your mind.").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.TBWT_TIADECHE_FINAL_1164)
}
