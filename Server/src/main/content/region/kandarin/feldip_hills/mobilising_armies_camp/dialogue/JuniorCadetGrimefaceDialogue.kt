package content.region.kandarin.feldip_hills.mobilising_armies_camp.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE

/**
 * Represents the Junior Cadet Grimeface dialogue.
 */
class JuniorCadetGrimefaceDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> playerl(Chathead.HALF_GUILTY, "Hi. It looks like you're planning a complex battle?").also { stage++ }
            1 -> npcl(Chathead.OLD_NEUTRAL, "We talking tactics. Trying to make tactic that beat any opponent.").also { stage++ }
            2 -> playerl(Chathead.NEUTRAL, "That sounds somewhat impossible.").also { stage++ }
            3 -> npcl(Chathead.OLD_NEUTRAL, "Nothing impossible. Nothing at all.").also { stage++ }
            4 -> playerl(Chathead.HALF_ASKING, "So, what's the tactic?").also { stage++ }
            5 -> npcl(Chathead.OLD_NEUTRAL, "I can tell, but remember it a work in progress.").also { stage++ }
            6 -> playerl(Chathead.HALF_THINKING, "Of course, I understand.").also { stage++ }
            7 -> npcl(Chathead.OLD_NEUTRAL, "Okay. The plan start with running at them.").also { stage++ }
            8 -> playerl(Chathead.HALF_ASKING, "Running at them?").also { stage++ }
            9 -> npcl(Chathead.OLD_NEUTRAL, "Yes, and shout 'Die, die!' at top of our voices. Then, when the enemy least expects, we do what they least expect.").also { stage++ }
            10-> playerl(Chathead.HALF_ASKING, "And that is?").also { stage++ }
            11-> npcl(Chathead.OLD_NEUTRAL, "Attack them!").also { stage++ }
            12-> playerl(Chathead.NEUTRAL, "Hmmm, that sounds rather basic and predictable, but good luck.").also { stage = END_DIALOGUE }
        }
    }
}