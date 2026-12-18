package content.region.asgarnia.burthorpe.dialogue

import content.data.Quests

import core.api.isQuestComplete
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE
import core.tools.RandomFunction
import core.tools.START_DIALOGUE

/**
 * Represents the Burthorpe dialogues.
 * @author 'Vexia (original BreocaDialogue)
 * @author ovenbread (original BreocaDialogue)
 * @author 'Vexia (original CeolburgDialogue)
 * @author ovenbread (original CeolburgDialogue)
 * @author 'Vexia (original HildDialogue)
 * @author ovenbread (original HildDialogue)
 * @author 'Vexia (original HygdDialogue)
 * @author ovenbread (original HygdDialogue)
 * @author 'Vexia (original OcgaDialogue)
 * @author ovenbread (original OcgaDialogue)
 */
class BurthorpeNPCDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        if (isQuestComplete(player!!, Quests.DEATH_PLATEAU.questName)) {
            when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hi!").also { stage = RandomFunction.randomInclusive(1, 3) }
                1 -> npcl(Chathead.HAPPY, "I heard about what you did, thank you!").also { stage = END_DIALOGUE }
                2 -> npcl(Chathead.HAPPY, "Thank you so much!").also { stage = END_DIALOGUE }
                3 -> npcl(Chathead.HAPPY, "Surely we are safe now!").also { stage = END_DIALOGUE }
            }
        } else {
            when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hi!").also { stage = RandomFunction.randomInclusive(1, 3) }
                1 -> npcl(Chathead.FRIENDLY, "Hello stranger.").also { stage = END_DIALOGUE }
                2 -> npcl(Chathead.FRIENDLY, "Hi!").also { stage = END_DIALOGUE }
                3 -> npcl(Chathead.FRIENDLY, "Welcome to Burthorpe!").also { stage++ }
                4 -> playerl(Chathead.FRIENDLY, "Thanks!").also { stage = END_DIALOGUE }
            }
        }
    }
}