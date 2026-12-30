package content.minigame.barbarian_assault.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Private Paldon dialogue.
 */
@Initializable
class PrivatePaldonDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        playerl(Chathead.FRIENDLY, "Hi.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npcl(Chathead.HALF_GUILTY, "Shhh. Don't talk to me.").also { stage++ }
            1 -> playerl(Chathead.HALF_GUILTY, "What? Why?").also { stage++ }
            2 -> npcl(Chathead.HALF_GUILTY, "If I'm seen slacking off by talking to you, I'll be in deep trouble!").also { stage++ }
            3 -> playerl(Chathead.HALF_GUILTY, "Oh... Sorry.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.PRIVATE_PALDON_5034)
}
