package content.region.asgarnia.burthorpe.quest.death_plateau.dialogue

import content.data.Quests

import core.api.getQuestStage
import core.api.setQuestStage
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.tools.END_DIALOGUE

/**
 * Represents the Saba dialogue.
 *
 * # Relations
 * - [Death Plateau][content.region.asgarnia.burthorpe.quest.death_plateau.DeathPlateau]
 */
class SabaDialogueFile : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (getQuestStage(player!!, Quests.DEATH_PLATEAU.questName)) {
            19 -> when (stage) {
                0 -> player(Chathead.FRIENDLY, "Hello!").also { stage++ }
                1 -> npc(Chathead.ANNOYED, "What?!").also { stage++ }
                2 -> showTopics(
                    Topic(Chathead.THINKING, "I'm looking for the guard that was on the last night.", 10),
                    Topic(Chathead.THINKING, "Do you know of another way up Death Plateau?", 20),
                    Topic(Chathead.HALF_GUILTY, "Nothing, sorry!", END_DIALOGUE),
                )
                10 -> npcl(Chathead.ANNOYED, "Who?!").also { stage++ }
                11 -> npcl(Chathead.ANNOYED, "Buzz off!").also { stage = END_DIALOGUE }
                20 -> npcl(Chathead.ANNOYED, "Why would I want to go up there? I just want to be left in peace!").also { stage++ }
                21 -> npcl(Chathead.ANNOYED, "It used to be just humans trampling past my cave and making a racket. Now there's those blasted trolls too! Not only do they stink and argue with each other loudly but they are always fighting the humans.").also { stage++ }
                22 -> npcl(Chathead.ANNOYED, "I just want to be left in peace!").also { stage++ }
                23 -> playerl(Chathead.FRIENDLY, "Ah... I might be able to help you.").also { stage++ }
                24 -> npcl(Chathead.ANNOYED, "How?!").also { stage++ }
                25 -> playerl(Chathead.HALF_THINKING, "I'm trying to help the...er...humans to reclaim back Death Plateau. If you help me then at least you'd be rid of the trolls.").also { stage++ }
                26 -> npcl(Chathead.ANNOYED, "Hmph.").also { stage++ }
                27 -> npcl(Chathead.ANNOYED, "Let me see...").also { stage++ }
                28 -> npcl(Chathead.HALF_GUILTY, "I've only been up Death Plateau once to complain about the noise but those pesky trolls started throwing rocks at me!").also { stage++ }
                29 -> npcl(Chathead.HALF_GUILTY, "Before the trolls came there used to be a nettlesome Sherpa that took humans exploring or something equally stupid. Perhaps he'd know another way.").also { stage++ }
                30 -> playerl(Chathead.FRIENDLY, "Where does this Sherpa live?").also { stage++ }
                31 -> npcl(Chathead.ANNOYED, "I don't know but it can't be far as he used to be around all the time!").also {
                    setQuestStage(player!!, Quests.DEATH_PLATEAU.questName, 20)
                    stage = END_DIALOGUE
                }
            }
            20 -> when (stage) {
                0 -> playerl(Chathead.FRIENDLY, "Hello.").also { stage++ }
                1 -> npcl(Chathead.ANNOYED, "Have you got rid of those pesky trolls yet?").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "Where did you say this Sherpa was?").also { stage++ }
                3 -> npcl(Chathead.ANNOYED, "I dunno but he must live around here somewhere!").also {
                    stage = END_DIALOGUE
                }
            }
            in 21..26 -> when (stage) {
                0 -> playerl(Chathead.FRIENDLY, "Hello.").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "Have you got rid of those pesky trolls yet?").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "I'm working on it!").also { stage++ }
                3 -> npcl(Chathead.FRIENDLY, "Grr!").also { stage = END_DIALOGUE }
            }
        }
    }
}
