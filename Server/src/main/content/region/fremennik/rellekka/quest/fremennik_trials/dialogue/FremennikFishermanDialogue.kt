package content.region.fremennik.rellekka.quest.fremennik_trials.dialogue

import content.data.Quests
import content.data.GameAttributes
import content.region.fremennik.rellekka.quest.fremennik_trials.FremennikTrials
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE
import shared.consts.Items

/**
 * Represents the Fremennik Fisherman dialogue.
 *
 * # Relations
 * - [FremennikTrials]
 */
class FremennikFishermanDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> when {
                inInventory(player!!, Items.SEA_FISHING_MAP_3704, 1) -> {
                    playerl(Chathead.HAPPY, "Here. I got you your map.")
                    stage = 15
                }

                inInventory(player!!, Items.UNUSUAL_FISH_3703, 1) -> {
                    playerl(Chathead.ASKING, "I don't see what's so special about this so called exotic fish.")
                    stage = 16
                }

                getAttribute(player!!, GameAttributes.QUEST_VIKING_SIGMUND_RETURN, false) -> {
                    playerl(Chathead.ASKING, "Is this trade item for you?")
                    stage = 17
                }

                getAttribute(player!!, GameAttributes.QUEST_VIKING_SIGMUND_PROGRESS, 0) == 8 -> {
                    playerl(Chathead.ASKING, "I don't suppose you have any idea where I could find a map of deep sea fishing spots do you?")
                    stage = 10
                }

                getAttribute(player!!, GameAttributes.QUEST_VIKING_SIGMUND_PROGRESS, 0) == 7 -> {
                    playerl(Chathead.ASKING, "I don't suppose you have any idea where I could find an exotic and extremely odd fish, do you?")
                    stage = 1
                }

                isQuestComplete(player!!, Quests.THE_FREMENNIK_TRIALS.questName) -> {
                    player(Chathead.FRIENDLY, "Hello there.")
                    stage = 100
                }

                else -> {
                    player(Chathead.FRIENDLY, "Hello there.")
                    stage = 200
                }
            }
            1 -> npcl(Chathead.AMAZED, "Ah, so even outerlanders have heard of my amazing catch the other day!").also { stage++ }
            2 -> playerl(Chathead.THINKING, "You have it? Can I trade you something for it?").also { stage++ }
            3 -> npcl(Chathead.HAPPY, "As exotic looking as it is, it is bad eating. I will happily trade it if you can find me the secret map of the best fishing spots that the navigator has hidden away.").also { stage++ }
            4 -> playerl(Chathead.AMAZED, "Is that all?").also { stage++ }
            5 -> npcl(Chathead.HAPPY, "Indeed it is, outerlander. The only reason I sit out here in the cold all day long is so I don't have to pay his outrageous prices.").also { stage++ }
            6 -> npcl(Chathead.HAPPY, "By getting me his copy of that map, I will finally be self sufficient. I might even make a profit!").also { stage++ }
            7 -> playerl(Chathead.THINKING, "I'll see what I can do.").also {
                if (getAttribute(player!!, GameAttributes.QUEST_VIKING_SIGMUND_PROGRESS, 0) == 7) {
                    setAttribute(player!!, GameAttributes.QUEST_VIKING_SIGMUND_PROGRESS, 8)
                }
                stage = 1000
            }
            10 -> npcl(Chathead.ANNOYED, "You should pay attention when I speak! I already told you, that rip off navigator has it, and I want it!").also { stage = 1000 }
            15 -> {
                if (!removeItem(player!!, Items.SEA_FISHING_MAP_3704)) {
                    end()
                    return
                }
                npcl(Chathead.HAPPY, "Great work outerlander! With this, I can finally catch enough fish to make an honest living from it! Here, have the stupid fish.")
                addItemOrDrop(player!!, Items.UNUSUAL_FISH_3703, 1)
                stage = 1000
            }
            16 -> npcl(Chathead.ANNOYED, "Me neither, outerlander. That is why I gave it to you.").also { stage = 1000 }
            17 -> npcl(Chathead.ANNOYED, "I don't think so.").also { stage = 1000 }
            100 -> npc(Chathead.FRIENDLY, "Welcome back, " + (if (player!!.isMale) "brother " else "sister ") + "${FremennikTrials.getFremennikName(player!!)}.", "It has been too long since last we spoke!", "The fish are really biting today!",).also { stage = END_DIALOGUE }
            200 -> npcl(Chathead.ANNOYED, "Don't talk to me outerlander. Anything you have to say to me, you can say to the Chieftain. Goodbye.").also { stage = END_DIALOGUE }
            1000 -> end()
        }
    }
}
