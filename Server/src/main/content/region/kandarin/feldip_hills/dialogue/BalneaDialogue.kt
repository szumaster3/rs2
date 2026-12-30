package content.region.kandarin.feldip_hills.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Balnea dialogue.
 * @author vddCore
 */
@Initializable
class BalneaDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hi there!").also { stage++ }
            1 -> npcl(Chathead.FRIENDLY, "I'm ever so busy at the moment; please come back after the grand opening.").also { stage++ }
            2 -> playerl(Chathead.HALF_ASKING, "What grand reopening?").also { stage++ }
            3 -> npcl(Chathead.FRIENDLY, "I'm sorry, I really can't spare the time to talk to you.").also { stage++ }
            4 -> playerl(Chathead.THINKING, "Uh, sure.").also { stage = END_DIALOGUE }
        }

        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.AFR_BALNEA_FINAL_GRAPHICS_7047)
}
