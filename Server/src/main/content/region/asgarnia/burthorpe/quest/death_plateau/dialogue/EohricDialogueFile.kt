package content.region.asgarnia.burthorpe.quest.death_plateau.dialogue

import content.data.Quests

import core.api.getQuestStage
import core.api.setQuestStage
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.tools.END_DIALOGUE

/**
 * Represents the Eohric dialogue.
 *
 * # Relations
 * - [Death Plateau][content.region.asgarnia.burthorpe.quest.death_plateau.DeathPlateau]
 * @author bushtail
 * @author ovenbread
 */
class EohricDialogueFile : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (getQuestStage(player!!, Quests.DEATH_PLATEAU.questName)) {
            in 5..9 -> when (stage) {
                0 -> player(Chathead.FRIENDLY, "Hi!").also { stage++ }
                1 -> npc(Chathead.FRIENDLY, "Hi, can I help?").also { stage++ }
                2 -> showTopics(
                    Topic(Chathead.THINKING, "I'm looking for the guard that was on the last night.", 10),
                    Topic(Chathead.FRIENDLY, "Do you know of another way up Death Plateau?", 20),
                    Topic(Chathead.FRIENDLY, "No, I'm just looking around.", END_DIALOGUE),)
                10 -> npcl(Chathead.FRIENDLY, "There was only one guard on last night. Harold. He's a nice lad, if a little dim.").also { stage++ }
                11 -> player(Chathead.FRIENDLY, "Do you know where he is staying?").also { stage++ }
                12 -> npc(Chathead.FRIENDLY, "Harold is staying at the Toad and Chicken.").also { stage++ }
                13 -> player(Chathead.FRIENDLY, "Thanks!").also {
                    setQuestStage(player!!, Quests.DEATH_PLATEAU.questName, 10)
                    HaroldDialogueFile.resetNpc(player!!)
                    stage = END_DIALOGUE
                }
                20 -> npcl(Chathead.FRIENDLY, "No, sorry. I wouldn't want to go north-east from here, it's very rocky and barren.").also { stage = END_DIALOGUE }
            }
            10 -> when (stage) {
                0 -> player(Chathead.FRIENDLY, "Hi!").also { stage++ }
                1 -> npc(Chathead.FRIENDLY, "Hi, can I help?").also { stage++ }
                2 -> showTopics(
                    Topic(Chathead.THINKING, "Where is the guard that was on last night staying?", 10),
                    Topic(Chathead.FRIENDLY, "Do you know of another way up Death Plateau?", 20),
                    Topic(Chathead.FRIENDLY, "No, I'm just looking around.", END_DIALOGUE),)
                10 -> npc(Chathead.FRIENDLY, "Harold is staying at the Toad and Chicken.").also { stage = END_DIALOGUE }
                20 -> npcl(Chathead.FRIENDLY, "No, sorry. I wouldn't want to go north-east from here, it's very rocky and barren.").also { stage = END_DIALOGUE }
            }
            11 -> when (stage) {
                0 -> player(Chathead.FRIENDLY, "Hi!").also { stage++ }
                1 -> npc(Chathead.FRIENDLY, "Hi, can I help?").also { stage++ }
                2 -> playerl(Chathead.HALF_GUILTY, "I found Harold but he won't talk to me!.").also { stage++ }
                3 -> npcl(Chathead.THINKING, "Hmm. Harold has got in trouble a few over his drinking and gambling. Perhaps he'd open up after a drink?").also { stage++ }
                4 -> playerl(Chathead.FRIENDLY, "Thanks, I'll try that!").also {
                    setQuestStage(player!!, Quests.DEATH_PLATEAU.questName, 12)
                    stage = END_DIALOGUE
                }
            }
            12 -> when (stage) {
                0 -> player(Chathead.FRIENDLY, "Hi!").also { stage++ }
                1 -> npc(Chathead.FRIENDLY, "Hi, can I help?").also { stage++ }
                2 -> playerl(Chathead.ASKING, "You said Harold had a weakness?").also { stage++ }
                3 -> npcl(Chathead.THINKING, "Yes, if you buy Harold a beer he might talk to you. I also know he has a weakness for gambling. Hope that helps!").also { stage++ }
                4 -> playerl(Chathead.FRIENDLY, "Thanks for the help!").also { stage = END_DIALOGUE }
            }
        }
    }
}
