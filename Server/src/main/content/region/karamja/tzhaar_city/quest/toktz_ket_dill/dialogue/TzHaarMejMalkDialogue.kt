package content.region.karamja.tzhaar_city.quest.toktz_ket_dill.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

@Initializable
class TzHaarMejMalkDialogue(player: Player? = null) : Dialogue(player) {


    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npcl(Chathead.CHILD_FRIENDLY, "You try to destroy city, JalYt? You risk more collapses!")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> player(Chathead.HALF_GUILTY, "I'm sorry.").also { stage = END_DIALOGUE }
        }
        return true

    }

    override fun getIds(): IntArray = intArrayOf(NPCs.DILLO_TZHAAR_MEJ_MALK_7746)
}