package content.region.underground.dorgesh_kaan.dialogue

import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Reldak dialogue.
 */
@Initializable
class ReldakDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            START_DIALOGUE -> npcl(Chathead.OLD_NORMAL, "Do you want to buy some leather armour?").also { stage++ }
            1 -> options("Yes please.", "No thanks.").also { stage++ }
            2 -> when (buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "Yes please.").also { stage++ }
                2 -> playerl(Chathead.NEUTRAL, "No thanks.").also { stage = 4 }
            }

            3 -> {
                end()
                openNpcShop(player, NPCs.RELDAK_5780)
            }

            4 -> npcl(Chathead.OLD_NORMAL, "Have a good day!").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = ReldakDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.RELDAK_5780)
}
