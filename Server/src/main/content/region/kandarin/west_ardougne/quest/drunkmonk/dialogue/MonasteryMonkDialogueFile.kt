package content.region.kandarin.west_ardougne.quest.drunkmonk.dialogue

import content.data.Quests

import core.api.isQuestComplete
import core.game.dialogue.DialogueFile
import core.game.dialogue.FaceAnim
import core.tools.END_DIALOGUE

/**
 * Represents the Monastery Monk dialogue.
 * @author Kya (original MonasteryMonkDialogue)
 * @author Kya (original MonasteryMonkDialogue.MonasteryMonkListener)
 */
class MonasteryMonkDialogueFile : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        if (!isQuestComplete(player!!, Quests.MONKS_FRIEND.questName)) {
            npcl(FaceAnim.FRIENDLY, "*yawn*").also { stage = END_DIALOGUE }
        } else {
            npcl(FaceAnim.HAPPY, "Can't wait for the party!").also { stage = END_DIALOGUE }
        }
    }
}
