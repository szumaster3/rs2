package content.region.kandarin.feldip_hills.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Seegud dialogue.
 */
@Initializable
class SeegudDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            START_DIALOGUE -> playerl(Chathead.HALF_ASKING, "Hello, there! Nice day, isn't it?").also { stage++ }
            1 -> npcl(Chathead.CHILD_NORMAL, "Hmph, it an okay day. Not so sure is nice day. Bit sticky, bit hot. Makes my bones itch.").also { stage++ }
            2 -> playerl(Chathead.HALF_ASKING, "Makes your bones...itch? How does that work?").also { stage++ }
            3 -> npcl(Chathead.CHILD_NORMAL, "When you get old, you understand.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = SeegudDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.SEEGUD_7052)
}
