package content.region.asgarnia.burthorpe.dialogue

import content.data.Quests

import core.api.isQuestComplete
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE
import core.tools.RandomFunction
import core.tools.START_DIALOGUE

/**
 * Represents the Penda dialogue.
 * @author 'Vexia
 * @author ovenbread
 */
class PendaDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        if (isQuestComplete(player!!, Quests.DEATH_PLATEAU.questName)) {
            when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hi!").also { stage = RandomFunction.randomInclusive(1, 5) }
                1 -> npcl(Chathead.HAPPY, "I heard about what you did, thank you!").also { stage = END_DIALOGUE }
                2 -> npcl(Chathead.WORRIED, "The White Knights are still going to take over.").also { stage = END_DIALOGUE }
                3 -> npcl(Chathead.PANICKED, "I hear the Imperial Guard are preparing an attack!").also { stage = END_DIALOGUE }
                4 -> npcl(Chathead.HAPPY, "Thank you so much!").also { stage = END_DIALOGUE }
                5 -> npcl(Chathead.HAPPY, "Surely we are safe now!").also { stage = END_DIALOGUE }
            }
        } else {
            when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hi!").also { stage = RandomFunction.randomInclusive(1, 12) }
                1 -> npcl(Chathead.ANGRY, "Let me at 'em!").also { stage = END_DIALOGUE }
                2 -> npcl(Chathead.ANGRY, "Trolls? Schmolls!").also { stage = END_DIALOGUE }
                3 -> npcl(Chathead.PANICKED, "The trolls are coming!").also { stage = END_DIALOGUE }
                4 -> npcl(Chathead.PANICKED, "The trolls took my baby son!").also { stage = END_DIALOGUE }
                5 -> npcl(Chathead.PANICKED, "Trolls!").also { stage = END_DIALOGUE }
                6 -> npcl(Chathead.FRIENDLY, "Hello stranger.").also { stage = END_DIALOGUE }
                7 -> npcl(Chathead.ANGRY, "Go away!").also { stage = END_DIALOGUE }
                8 -> npcl(Chathead.PANICKED, "Run!").also { stage = END_DIALOGUE }
                9 -> npcl(Chathead.FRIENDLY, "Hi!").also { stage = END_DIALOGUE }
                10 -> npcl(Chathead.SAD, "The Imperial Guard can no longer protect us!").also { stage = END_DIALOGUE }
                11 -> npcl(Chathead.WORRIED, "The White Knights will soon have control!").also { stage = END_DIALOGUE }
                12 -> npcl(Chathead.FRIENDLY, "Welcome to Burthorpe!").also { stage++ }
                13 -> playerl(Chathead.FRIENDLY, "Thanks!").also { stage = END_DIALOGUE }
            }
        }
    }
}
