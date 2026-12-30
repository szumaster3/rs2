package content.region.underground.keldagrim.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Dromund dialogue.
 */
@Initializable
class DromundDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.OLD_NORMAL, "Someone stole my beautiful boots...", "I had to buy some crummy replicas,", "the real boots were one of a kind.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> player(Chathead.FRIENDLY, "Don't worry, if I find out who did it", "I'll take care of them.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = DromundDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.DROMUND_2169)
}
