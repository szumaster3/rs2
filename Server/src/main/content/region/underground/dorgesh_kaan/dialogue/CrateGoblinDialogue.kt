package content.region.underground.dorgesh_kaan.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Crate Goblin dialogue.
 * @author qmqz
 */
@Initializable
class CrateGoblinDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.OLD_NORMAL, "Excuse me, I need to deliver this.").also { stage = END_DIALOGUE }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean = true

    override fun newInstance(player: Player?): Dialogue = CrateGoblinDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.CRATE_GOBLIN_5784)
}
