package content.region.karamja.ape_atoll.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Bonzara dialogue.
 * @author qmqz
 */
@Initializable
class BonzaraDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npcl(Chathead.OLD_DEFAULT, "It looks like you're trying to escape. Would you like some help?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("Yes", "No").also { stage++ }
            1 -> when (buttonId) {
                1 -> player(Chathead.WORRIED, "I ... uh ... yes.").also { stage = 10 }
                2 -> playerl(Chathead.ASKING, "No thank you. Who are you by the way?").also { stage = 20 }
            }
            10 -> npc(Chathead.OLD_DEFAULT, "Right you are.").also { stage++ }
            11 -> end()
            20 -> npcl(Chathead.OLD_DEFAULT, "Never mind that child. You should worry more about who you are and the nature of the forces that have driven you here.").also { stage++ }
            21 -> player(Chathead.THINKING, "I'll ... keep that in mind, thanks.").also { stage++ }
            22 -> npc(Chathead.OLD_DEFAULT, "We WILL meet again, " + player.name + ".").also { stage++ }
            23 -> player(Chathead.SUSPICIOUS, "Ok...").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = BonzaraDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.MM_BONZARA_1468)
}
