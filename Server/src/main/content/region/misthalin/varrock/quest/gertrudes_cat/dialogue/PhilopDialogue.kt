package content.region.misthalin.varrock.quest.gertrudes_cat.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

@Initializable
class PhilopDialogue(player: Player? = null) : Dialogue(player) {
    
    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        playerl(Chathead.HALF_GUILTY, "Hello, what's your name?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.CHILD_NORMAL, "Gwwrr!").also { stage++ }
            1 -> playerl(Chathead.HALF_GUILTY, "Err, hello there. What's that you have there?").also { stage++ }
            2 -> npc(Chathead.CHILD_NORMAL, "Gwwwrrr! Dwa-gon Gwwwwrrrr!").also { stage++ }
            3 -> playerl(Chathead.HALF_GUILTY, "Enjoy playing with your dragon, then.").also { stage++ }
            4 -> npc(Chathead.CHILD_NORMAL, "Gwwwrrr!").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = PhilopDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.PHILOP_782)
}
