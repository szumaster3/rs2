package content.region.asgarnia.burthorpe.dialogue

import content.data.Quests

import content.region.asgarnia.burthorpe.quest.death_plateau.dialogue.DunstanDialogueFile
import content.region.asgarnia.burthorpe.quest.troll_stronghold.dialogue.DunstanTrollDialogue
import core.api.isQuestComplete
import core.api.isQuestInProgress
import core.api.openDialogue
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Dunstan dialogue.
 * @author 'ovenbread
 */
@Initializable
class DunstanDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        /*
         * When Troll Stronghold is complete
         */
        if (isQuestComplete(player!!, Quests.TROLL_STRONGHOLD.questName)) {
            when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hi!").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "Hi! What can I do for you?").also { stage++ }
                2 -> showTopics(
                    Topic(Chathead.THINKING, "Is it OK if I use your anvil?", 10),
                    Topic(Chathead.FRIENDLY, "Nothing, thanks.", END_DIALOGUE),
                    Topic(Chathead.HALF_ASKING, "How is your son getting on?", 15)
                    // Sleds topic when Troll Romance is implemented.
                )
                10 -> npcl(Chathead.HALF_ASKING, "So you're a smithy are you?").also { stage++ }
                11 -> playerl(Chathead.FRIENDLY, "I dabble.").also { stage++ }
                12 -> npcl(Chathead.FRIENDLY, "A fellow smith is welcome to use my anvil!").also { stage++ }
                13 -> playerl(Chathead.FRIENDLY, "Thanks!").also { stage++ }
                14 -> npcl(Chathead.HALF_ASKING, "Anything else before I get on with my work?").also { stage = 2 }
                15 -> npcl(Chathead.FRIENDLY, "He is getting on fine! He has just been promoted to Sergeant! I'm really proud of him!").also { stage++ }
                16 -> playerl(Chathead.FRIENDLY, "I'm happy for you!").also { stage = 14 }
            }
            return true
        }

        /*
         * Troll Stronghold in progress.
         */
        if (isQuestInProgress(player!!, Quests.TROLL_STRONGHOLD.questName, 1, 99)) {
            openDialogue(player!!, DunstanTrollDialogue(), npc)
            return true
        }

        /*
         * When Death Plateau is complete.
         */
        if (isQuestComplete(player!!, Quests.DEATH_PLATEAU.questName)) {
            when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hi!").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "Hi! What can I do for you?").also { stage++ }
                2 -> showTopics(
                    Topic(Chathead.HALF_ASKING, "Is it OK if I use your anvil?", 10),
                    Topic(Chathead.FRIENDLY, "Nothing, thanks.", END_DIALOGUE),
                    Topic(Chathead.HALF_ASKING, "How is your son getting on?", 15)
                )
                10 -> npcl(Chathead.HALF_ASKING, "So you're a smithy are you?").also { stage++ }
                11 -> playerl(Chathead.FRIENDLY, "I dabble.").also { stage++ }
                12 -> npcl(Chathead.FRIENDLY, "A fellow smith is welcome to use my anvil!").also { stage++ }
                13 -> playerl(Chathead.FRIENDLY, "Thanks!").also { stage++ }
                14 -> npcl(Chathead.HALF_ASKING, "Anything else before I get on with my work?").also { stage = 2 }
                15 -> npcl(Chathead.SAD, "He was captured by those cursed trolls! I don't know what to do. Even the imperial guard are too afraid to go rescue him.").also { stage++ }
                16 -> playerl(Chathead.ASKING, "What happened?").also { stage++ }
                17 -> npcl(Chathead.SAD, "Talk to Denulth, he can tell you all about it.").also { stage = 14 }
            }
            return true
        }

        /*
         * Death Plateau in progress.
         */
        if (isQuestInProgress(player!!, Quests.DEATH_PLATEAU.questName, 21, 24)) {
            openDialogue(player!!, DunstanDialogueFile(), npc)
            return true
        }

        /*
         * Default.
         */
        when (stage) {
            START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hi!").also { stage++ }
            1 -> npcl(Chathead.HALF_ASKING, "Hi! Did you want something?").also { stage++ }
            2 -> showTopics(
                Topic(Chathead.THINKING, "Is it OK if I use your anvil?", 10),
                Topic(Chathead.FRIENDLY, "Nothing, thanks.", END_DIALOGUE)
            )
            10 -> npcl(Chathead.HALF_ASKING, "So you're a smithy are you?").also { stage++ }
            11 -> playerl(Chathead.FRIENDLY, "I dabble.").also { stage++ }
            12 -> npcl(Chathead.FRIENDLY, "A fellow smith is welcome to use my anvil!").also { stage++ }
            13 -> playerl(Chathead.FRIENDLY, "Thanks!").also { stage++ }
            14 -> npcl(Chathead.HALF_ASKING, "Anything else before I get on with my work?").also { stage = 2 }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.DUNSTAN_1082)
}
