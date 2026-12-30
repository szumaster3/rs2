package content.region.morytania.canifis.dialogue

import content.data.Quests
import content.region.morytania.canifis.quest.in_search_of_the_myreque.dialogue.VanstromKlauseQuestDialogue
import core.api.getQuestStage
import core.api.openDialogue
import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile

/**
 * Represents the Vanstrom Klause dialogue.
 * @author 'Vexia (original VanstromKlause)
 */
class VanstromKlauseDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npc(Chathead.HALF_GUILTY, "Hello there, how goes it stranger?").also { stage++ }
            1 -> playerl(Chathead.HALF_GUILTY, "Quite well thanks for asking, how about you?").also { stage++ }
            2 -> npcl(Chathead.HALF_GUILTY, "Quite well my self.").also { stage++ }
            3 -> {
                when {
                    getQuestStage(player!!, Quests.IN_SEARCH_OF_THE_MYREQUE.questName) in 1..2 -> {
                        openDialogue(player!!, VanstromKlauseQuestDialogue(), npc!!.asNpc())
                    }
                    else -> end()
                }
            }
        }
    }
}