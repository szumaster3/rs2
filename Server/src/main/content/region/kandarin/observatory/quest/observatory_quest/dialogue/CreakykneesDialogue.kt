package content.region.kandarin.observatory.quest.observatory_quest.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

@Initializable
class CreakykneesDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        player(Chathead.HALF_ASKING, "Where did you get that lens?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.OLD_NORMAL, "From that strange metal thing up on the hill.").also { stage++ }
            1 -> player(Chathead.HALF_GUILTY, "You should give that back!").also { stage++ }
            2 -> npcl(Chathead.OLD_NORMAL, "Even if it's cracked?").also { stage++ }
            3 -> player(Chathead.HALF_GUILTY, "Ah, well, I suppose it's of no use. But, still.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = CreakykneesDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.CREAKYKNEES_6129)
}
