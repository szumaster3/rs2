package content.region.asgarnia.taverley.dialogue

import core.api.getStatLevel
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Brian O'Richard dialogue.
 * @author 'Vexia
 */
@Initializable
class BrianORichardDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.HALF_GUILTY, "Hi there, looking for a challenge are you?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("Yes, actually, what've you got?", "What is this place?", "No thanks.").also { stage++ }
            1 -> when (buttonId) {
                1 -> player(Chathead.HALF_GUILTY, "Yes actually, what've you got?").also { stage = 10 }
                2 -> player(Chathead.HALF_GUILTY, "What is this place?").also { stage = 20 }
                3 -> player(Chathead.HALF_GUILTY, "No thanks.").also { stage = END_DIALOGUE }
            }

            10 -> if (getStatLevel(player, Skills.THIEVING) < 50) {
                npc(Chathead.HALF_GUILTY, "Shame, I don't think I have anything for you. Train up", "your Thieving skill to at least 50 and I might be able to", "help you out.")
                stage = END_DIALOGUE
            } else {
                end()
            }
            20 -> npc(Chathead.HALF_GUILTY, "Ah welcome to my humble home, well actually it belongs", "to mummies but she's getting on a bit so I look after", "the place for her.").also { stage++ }
            21 -> npc(Chathead.HALF_GUILTY, "So are you interested in a challenge?").also { stage++ }
            22 -> options("Yes actually, what've you got?", "No thanks.").also { stage++ }
            23 -> when (buttonId) {
                1 -> player(Chathead.HALF_GUILTY, "Yes actually, what've you got?").also { stage = 10 }
                2 -> player(Chathead.HALF_GUILTY, "No, thanks.").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.BRIAN_ORICHARD_2266)
}
