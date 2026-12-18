package content.region.asgarnia.falador.dwarven_mine.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE

/**
 * Represents the Dwarven Mine Guard dialogue.
 * @author qmqz
 */
class DwarvenMineGuardDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player(Chathead.FRIENDLY, "Hello.").also { stage++ }
            1 -> npcl(Chathead.OLD_ANGRY1, "Don't distract me while I'm on duty! This mine has to be protected!").also { stage++ }
            2 -> player(Chathead.HALF_ASKING, "What's going to attack a mine?").also { stage++ }
            3 -> npcl(Chathead.OLD_ANGRY1, "Goblins! They wander everywhere, attacking anyone they think is small enough to be an easy victim. We need more cannons to fight them off properly.").also { stage++ }
            4 -> player(Chathead.HALF_THINKING, "Well, I've done my bit to help with that.").also { stage++ }
            5 -> npcl(Chathead.OLD_ANGRY1, "Yes, I heard. Now please let me get on with my guard duties.").also { stage++ }
            6 -> player(Chathead.HALF_GUILTY, "Alright, I'll leave you alone now.").also { stage = END_DIALOGUE }
        }
    }
}
