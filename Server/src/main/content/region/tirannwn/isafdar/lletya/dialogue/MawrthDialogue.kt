package content.region.tirannwn.isafdar.lletya.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Mawrth dialogue.
 * @author qmqz
 */
@Initializable
class MawrthDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any): Boolean {
        npc = args[0] as NPC
        npcl(Chathead.FRIENDLY, "Those children are nothing but trouble - if I did not watch them all the time, Seren knows what trouble they would get in to!")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> player(Chathead.FRIENDLY, "They look old enough to look after themselves.").also { stage++ }
            1 -> npcl(Chathead.FRIENDLY, "They are only 34 and 38, far too young to be left unsupervised.").also { stage++ }
            2 -> player(Chathead.FRIENDLY, "Only!?! How old does that make you?").also { stage++ }
            3 -> npcl(Chathead.HALF_ASKING, "Has no one told you it is rude to ask a lady her age?").also { stage++ }
            4 -> playerl(Chathead.FRIENDLY, "Sorry, I wasn't thinking. Anyway... I'd better stop distracting you.").also { stage++ }
            5 -> npc(Chathead.FRIENDLY, "Okay, See you some other time.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.MAWRTH_2366)
    }
}