package content.region.asgarnia.burthorpe.quest.troll_stronghold.dialogue

import content.data.Quests

import core.api.getQuestStage
import core.api.hasAnItem
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.Items

/**
 * Represents the Denulth (Troll stronghold) dialogue.
 *
 * # Relations
 * - [Troll Stronghold][content.region.asgarnia.burthorpe.quest.troll_stronghold.TrollStronghold]
 */
class DenulthTrollDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (getQuestStage(player!!, Quests.TROLL_STRONGHOLD.questName)) {
            in 1..7 -> when (stage) {
                START_DIALOGUE -> npcl(Chathead.FRIENDLY, "How are you getting on with rescuing Godric?").also { stage++ }
                1 -> if (hasAnItem(player!!, Items.CLIMBING_BOOTS_3105).exists()) {
                    playerl(Chathead.FRIENDLY, " I've got some climbing boots.").also { stage = 2 }
                } else {
                    playerl(Chathead.FRIENDLY, "I haven't found a way to climb up yet.").also { stage = 3 }
                }
                2 -> npcl(Chathead.FRIENDLY, "Then hurry, friend! What are you still doing here?").also { stage = END_DIALOGUE }
                3 -> npcl(Chathead.FRIENDLY, "Hurry, friend! Who knows what they'll do with Godric?").also { stage = END_DIALOGUE }
            }
            in 8..10 -> when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hello!").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "Welcome back friend!").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "I've found my way into the prison.").also { stage++ }
                3 -> npcl(Chathead.FRIENDLY, "...and?").also { stage++ }
                4 -> playerl(Chathead.FRIENDLY, "That's all.").also { stage++ }
                5 -> npcl(Chathead.FRIENDLY, "Hurry, friend. Find a way to free Godric!").also { stage = END_DIALOGUE }
            }
            11 -> when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hello!").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "Welcome back friend!").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "I have freed Godric!").also { stage++ }
                3 -> npcl(Chathead.FRIENDLY, "Oh, what great news! You should hurry to tell Dunstan, he will be overjoyed!").also { stage = END_DIALOGUE }
            }
        }
    }
}
