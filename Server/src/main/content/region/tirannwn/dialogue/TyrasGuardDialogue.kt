package content.region.tirannwn.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Tyras guard dialogue.
 * @author qmqz (original TyrasGuard)
 */
@Initializable
class TyrasGuardDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.FRIENDLY, "What is it?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> showTopics(
                Topic(Chathead.HALF_ASKING,"What's going on around here?", 10, false),
                Topic(Chathead.HALF_ASKING,"Do you know what's south of here?", 20, false),
                Topic("I'll leave you alone.", END_DIALOGUE, false)
            )
            10 -> npcl(Chathead.NEUTRAL, "Sorry, I shouldn't give out sensitive information to civilians. You should go to General Hining, in the camp along the road.").also { stage = 11 }
            11 -> showTopics(
                Topic(Chathead.HALF_ASKING,"Do you know what's south of here?", 20, false),
                Topic("Okay, thanks.", END_DIALOGUE, false)
            )
            20 -> npcl(Chathead.NEUTRAL, "No. We sent a scouting party in that direction, when we first established our camp. Some of the men got lost in the swamps. Eventually we listed them as dead.").also { stage++ }
            21 -> npcl(Chathead.NEUTRAL, "Then suddenly they returned, with a wild gleam in their eyes, raving about gods and snakes and all kinds of madness.").also { stage++ }
            22 -> npcl(Chathead.NEUTRAL, "We had to drive them out, in case their condition infected the rest of the troops. Their wives will be given a full widow pension when we return home.").also { stage++ }
            23 -> npcl(Chathead.NEUTRAL, "General Hining concluded that, whatever is down there, it's not affiliated with any of the elf factions, and it should be left alone.").also { stage++ }
            24 -> player(Chathead.FRIENDLY, "Thank you.").also { stage = 0 }
        }
        return true
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.REGICIDE_TYRAS_CAMP_GUARD_1203)
    }
}