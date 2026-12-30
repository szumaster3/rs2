package content.region.fremennik.lunar_isle.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * @author qmqz
 */
@Initializable
class PaulinePolarisDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        player(Chathead.FRIENDLY, "Hello there.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.ASKING, "Ah, a stranger to our island. How can I help?").also { stage++ }
            1 -> playerl(Chathead.FRIENDLY, "Well, I've actually come here on a diplomatic mission. I want to try and settle some of the disputes between the Fremenniks and your clan.").also { stage++ }
            2 -> npcl(Chathead.FRIENDLY, "The Fremenniks? Pah! They are just too ignorant and stubborn to listen to anything we have to say - how can we possibly associate with a race that won't listen?").also { stage++ }
            3 -> playerl(Chathead.FRIENDLY, "I think they are very eager to listen, but they feel like you are keeping secrets from them.").also { stage++ }
            4 -> npc(Chathead.HALF_THINKING, "Secrets?").also { stage++ }
            5 -> playerl(Chathead.HALF_ASKING, "Yes, as in your magic ways. To be honest, I think it is fear of the unknown.").also { stage++ }
            6 -> npcl(Chathead.FRIENDLY, "Well, when the day comes that a Fremennik can prove they have the patience and interest in learning our ways, then we will perhaps share our secrets.").also { stage++ }
            7 -> player(Chathead.FRIENDLY, "I'm hoping I might be able to achieve that.").also { stage++ }
            8 -> npc(Chathead.FRIENDLY, "Good luck. It's far from simple.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = PaulinePolarisDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.PAULINE_POLARIS_4514)
}
