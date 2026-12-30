package content.region.kandarin.feldip_hills.dialogue

import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Frawd dialogue.
 */
@Initializable
class FrawdDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            START_DIALOGUE -> npcl(Chathead.CHILD_NORMAL, "What you want, human?").also { stage++ }
            1 -> options("So what do you have for sale, then?", "Never mind.").also { stage++ }
            2 -> when (buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "So what do you have for sale, then?").also { stage = 3 }
                2 -> playerl(Chathead.FRIENDLY, "Never mind.").also { stage = END_DIALOGUE }
            }

            3 -> {
                end()
                openNpcShop(player, NPCs.FRAWD_7048)
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = FrawdDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.FRAWD_7048)
}
