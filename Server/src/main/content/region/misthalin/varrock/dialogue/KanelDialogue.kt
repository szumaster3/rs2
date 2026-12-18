package content.region.misthalin.varrock.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Kanel dialogue.
 */
@Initializable
class KanelDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        player(Chathead.HALF_GUILTY, "Hello there.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.CHILD_SUSPICIOUS, "Hel-lo?").also { stage++ }
            1 -> player(Chathead.HALF_GUILTY, "Right. Goodbye.").also { stage++ }
            2 -> npc(Chathead.CHILD_NORMAL, "Bye?").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = KanelDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.KANEL_784)
}
