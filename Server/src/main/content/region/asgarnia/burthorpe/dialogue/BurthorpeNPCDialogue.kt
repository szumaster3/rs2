package content.region.asgarnia.burthorpe.dialogue

import content.data.Quests

import core.api.isQuestComplete
import core.game.dialogue.DialogueFile
import core.game.dialogue.FaceAnim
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
                START_DIALOGUE -> playerl(FaceAnim.FRIENDLY, "Hi!").also { stage = RandomFunction.randomInclusive(1, 3) }
                1 -> npcl(FaceAnim.HAPPY, "I heard about what you did, thank you!").also { stage = END_DIALOGUE }
                2 -> npcl(FaceAnim.HAPPY, "Thank you so much!").also { stage = END_DIALOGUE }
                3 -> npcl(FaceAnim.HAPPY, "Surely we are safe now!").also { stage = END_DIALOGUE }
            }
        } else {
            when (stage) {
                START_DIALOGUE -> playerl(FaceAnim.FRIENDLY, "Hi!").also { stage = RandomFunction.randomInclusive(1, 3) }
                1 -> npcl(FaceAnim.FRIENDLY, "Hello stranger.").also { stage = END_DIALOGUE }
                2 -> npcl(FaceAnim.FRIENDLY, "Hi!").also { stage = END_DIALOGUE }
                3 -> npcl(FaceAnim.FRIENDLY, "Welcome to Burthorpe!").also { stage++ }
                4 -> playerl(FaceAnim.FRIENDLY, "Thanks!").also { stage = END_DIALOGUE }
            }
        }
    }
}