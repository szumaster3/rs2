package content.region.kandarin.ardougne_south.quest.monks_friend.dialogue

import content.data.Quests

import core.api.isQuestComplete
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE

/**
 * Represents the Monastery Monk dialogue.
 * @author Kya (original MonasteryMonkDialogue)
 * @author Kya (original MonasteryMonkDialogue.MonasteryMonkListener)
 */
class MonasteryMonkDialogueFile : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        if (!isQuestComplete(player!!, Quests.MONKS_FRIEND.questName)) {
            npcl(Chathead.FRIENDLY, "*yawn*").also { stage = END_DIALOGUE }
        } else {
            npcl(Chathead.HAPPY, "Can't wait for the party!").also { stage = END_DIALOGUE }
        }
    }
}
