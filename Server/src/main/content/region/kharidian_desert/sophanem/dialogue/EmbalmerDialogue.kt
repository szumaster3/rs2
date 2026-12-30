package content.region.kharidian_desert.sophanem.dialogue

import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * Represents the Embalmer dialogue.
 * @author qmqz
 */
@Initializable
class EmbalmerDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args.firstOrNull() as? NPC ?: return false
        playerl(Chathead.FRIENDLY, "Hi.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0  -> npcl(Chathead.HAPPY, "Hello.").also { stage++ }
            1  -> playerl(Chathead.FRIENDLY, "You seem to be fairly happy for someone so spotty.").also { stage++ }
            2  -> npcl(Chathead.FRIENDLY, "I'd nearly forgotten about those; running my spice stall has taken my mind off the plagues.").also { stage++ }
            3  -> playerl(Chathead.FRIENDLY, "I didn't think that a spice store would eat up so much time.").also { stage++ }
            4  -> npcl(Chathead.FRIENDLY, "Well, I'm trying to find a balm for our spots.").also { stage++ }
            5  -> playerl(Chathead.HALF_ASKING, "Any leads?").also { stage++ }
            6  -> npcl(Chathead.FRIENDLY, "I got some cream from a merchant in Al Kharid that was supposed to help but all it seems to do is repel insects.").also { stage++ }
            7  -> playerl(Chathead.FRIENDLY, "This merchant wouldn't be called Ali M, would he?").also { stage++ }
            8  -> npcl(Chathead.HALF_THINKING, "That's him. How do you know him?").also { stage++ }
            9  -> playerl(Chathead.NOD_YES, "I've bought things from him in the past, some more useful than others.").also { stage++ }
            10 -> npcl(Chathead.FRIENDLY, "Anyway, I'm rambling. You're here to buy something, not to chat.").also { stage++ }
            11 -> end().also { openNpcShop(player, NPCs.ICS_LITTLE_EMBALMER_1980) }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.ICS_LITTLE_EMBALMER_1980)
}