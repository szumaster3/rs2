package content.region.misthalin.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * @author 'Vexia (original AmbassadorFernook)
 */
@Initializable
class AmbassadorFernookDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        player(Chathead.HALF_GUILTY, "Hello Ambassador. Are you here visiting King Roald?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.OLD_DEFAULT, "Well, in theory, but he always seems to be busy.").also { stage++ }
            1 -> player(Chathead.HALF_GUILTY, "You don't seem that upset by that, though...").also { stage++ }
            2 -> npc(Chathead.OLD_DEFAULT, "Oh no, I like travelling, and if you become a diplomat", "patience is a vital skill.").also { stage++ }
            3 -> player(Chathead.HALF_GUILTY, "I'll try to remember that.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.AMBASSADOR_FERRNOOK_4582)
}
