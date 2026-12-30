package content.region.kandarin.feldip_hills.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Muggh dialogue.
 */
@Initializable
class MugghDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npcl(Chathead.CHILD_FRIENDLY, "Hey, what you doing here? We not open yet.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> playerl(Chathead.FRIENDLY, "Just having a nosey, really.").also { stage++ }
            1 -> npcl(Chathead.CHILD_NORMAL, "You bring dat nose back here when we open for business. I fix you up good.").also { stage++ }
            2 -> playerl(Chathead.HALF_ASKING, "Fix me up?").also { stage++ }
            3 -> npcl(Chathead.CHILD_NORMAL, "Yeah, me give you facial. Try to make your ugly face look bit nicer.").also { stage++ }

            4 -> playerl(Chathead.FRIENDLY, "Charming.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = MugghDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.MUGGH_7062)
}
