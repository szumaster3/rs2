package content.region.underground.keldagrim.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Ulifed dialogue.
 */
@Initializable
class UlifedDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            START_DIALOGUE -> npcl(Chathead.OLD_DEFAULT, "Say, aren't you the human who got arrested here the other day, by the boat?").also { stage++ }
            1 -> playerl(Chathead.FRIENDLY, "Yes, but we cleared up the whole situation.").also { stage++ }
            2 -> npcl(Chathead.OLD_DEFAULT, "Right, right.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = UlifedDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.ULIFED_2193)
}
