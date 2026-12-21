package content.region.tirannwn.tyras_camp.dialogue

import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.game.dialogue.Topic

/**
 * Represents the Tyras guard dialogue.
 * @author qmqz (original TyrasGuard)
 */
class TyrasGuardDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npc(Chathead.FRIENDLY, "What is it?").also { stage++ }
            1 -> showTopics(
                Topic(Chathead.HALF_ASKING,"What's going on around here?", 10, false),
                Topic(Chathead.HALF_ASKING,"Do you know what's south of here?", 20, false),
                Topic("I'll leave you alone.", 25, false)
            )
            10 -> npcl(Chathead.NEUTRAL, "Sorry, I shouldn't give out sensitive information to civilians. You should go to General Hining, in the camp along the road.").also { stage = 11 }
            11 -> showTopics(
                Topic(Chathead.HALF_ASKING,"Do you know what's south of here?", 20, false),
                Topic("Okay, thanks.", 25, false)
            )
            20 -> npcl(Chathead.NEUTRAL, "No. We sent a scouting party in that direction, when we first established our camp. Some of the men got lost in the swamps. Eventually we listed them as dead.").also { stage++ }
            21 -> npcl(Chathead.NEUTRAL, "Then suddenly they returned, with a wild gleam in their eyes, raving about gods and snakes and all kinds of madness.").also { stage++ }
            22 -> npcl(Chathead.NEUTRAL, "We had to drive them out, in case their condition infected the rest of the troops. Their wives will be given a full widow pension when we return home.").also { stage++ }
            23 -> npcl(Chathead.NEUTRAL, "General Hining concluded that, whatever is down there, it's not affiliated with any of the elf factions, and it should be left alone.").also { stage++ }
            24 -> player(Chathead.FRIENDLY, "Thank you.").also { stage = 1 }
            25 -> end()
        }
    }
}