package content.region.kandarin.feldip_hills.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Tyke dialogue.
 */
@Initializable
class TykeDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            START_DIALOGUE -> npcl(Chathead.CHILD_NORMAL, "Hi, human.").also { stage++ }
            1 -> playerl(Chathead.HALF_ASKING, "Hi, ogre! How are you today, little ogre?").also { stage++ }
            2 -> npcl(Chathead.CHILD_NORMAL, "Hey, human. What did you bring me?").also { stage++ }
            3 -> playerl(Chathead.THINKING, "Hmm, let me think carefully about this. Oh, yes. I remember, now! Absolutely nothing.").also { stage++ }
            4 -> npcl(Chathead.CHILD_NORMAL, "Aw, shucks.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = TykeDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.TYKE_7068)
}
