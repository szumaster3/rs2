package content.minigame.barbarian_assault.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Private Pendron dialogue.
 */
@Initializable
class PrivatePendronDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        playerl(Chathead.FRIENDLY, "Hi there.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npcl(Chathead.HALF_GUILTY, "Don't suppose you've seen a battleaxe around here?").also { stage++ }
            1 -> playerl(Chathead.HALF_GUILTY, "A battleaxe? Nope, afraid not.").also { stage++ }
            2 -> npcl(Chathead.HALF_GUILTY, "The captain is going to kill me if he finds out I've lost my weapon.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.PRIVATE_PENDRON_5032)
}
