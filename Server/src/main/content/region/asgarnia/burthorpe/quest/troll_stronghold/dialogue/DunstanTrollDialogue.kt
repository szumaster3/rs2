package content.region.asgarnia.burthorpe.quest.troll_stronghold.dialogue

import content.data.Quests

import core.api.finishQuest
import core.api.getQuestStage
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE

/**
 * Represents the Dunstan (Troll stronghold) dialogue.
 *
 * # Relations
 * - [Troll Stronghold][content.region.asgarnia.burthorpe.quest.troll_stronghold.TrollStronghold]
 */
class DunstanTrollDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (getQuestStage(player!!, Quests.TROLL_STRONGHOLD.questName)) {
            in 1..10 -> when (stage) {
                START_DIALOGUE -> npcl(Chathead.FRIENDLY, "Have you managed to rescue Godric yet?").also { stage++ }
                1 -> playerl(Chathead.FRIENDLY, "Not yet.").also { stage++ }
                2 -> npcl(Chathead.FRIENDLY, "Please hurry! Who knows what they will do to him? Is there anything I can do in the meantime?").also { stage++ }
                3 -> showTopics(
                    Topic(Chathead.THINKING, "Is it OK if I use your anvil?", 10),
                    Topic(Chathead.FRIENDLY, "Nothing, thanks.", END_DIALOGUE),
                )
                10 -> npcl(Chathead.FRIENDLY, "So you're a smithy are you?").also { stage++ }
                11 -> playerl(Chathead.FRIENDLY, "I dabble.").also { stage++ }
                12 -> npcl(Chathead.FRIENDLY, "A fellow smith is welcome to use my anvil!").also { stage++ }
                13 -> playerl(Chathead.FRIENDLY, "Thanks!").also { stage++ }
                14 -> npcl(Chathead.FRIENDLY, "Anything else before I get on with my work?").also { stage = 3 }
            }
            11 -> when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Has Godric returned home?").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "He is safe and sound, thanks to you my friend!").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "I'm glad to hear it.").also { stage++ }
                3 -> npcl(Chathead.FRIENDLY, "I have very little to offer you by way of thanks, but perhaps you will accept these family heirlooms. They were found by my great-great-grandfather, but we still don't have any idea what they do.").also { stage++ }
                4 -> {
                    end()
                    finishQuest(player!!, Quests.TROLL_STRONGHOLD.questName)
                }
            }
        }
    }
}
