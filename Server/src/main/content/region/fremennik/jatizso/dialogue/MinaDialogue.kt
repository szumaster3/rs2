package content.region.fremennik.jatizso.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Mina dialogue.
 */
@Initializable
class MinaDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npcl(Chathead.FRIENDLY, "Ho! Outlander.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> playerl(Chathead.HALF_ASKING, "What's down the scary-looking staircase?").also { stage++ }
            1 -> npcl(Chathead.NEUTRAL, "These are the stairs down to the mining caves.").also { stage++ }
            2 -> npcl(Chathead.NEUTRAL, "There are rich veins of many types down there, and miners too. Though be careful; some of the trolls occasionally sneak into the far end of the cave.").also { stage++ }
            3 -> playerl(Chathead.NEUTRAL, "Thanks. I'll look out for them.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = MinaDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.GRUVA_PATRULL_5500)
}
