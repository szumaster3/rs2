package content.region.asgarnia.port_sarim.dialogue

import content.data.Quests

import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.IfTopic
import core.game.dialogue.Topic
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Gerrant dialogue.
 */
class GerrantDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npc(Chathead.HAPPY, "Welcome! You can buy fishing equipment at my store.", "We'll also buy anything you catch off you.").also { stage++ }
            1 -> showTopics(
                Topic("Let's see what you've got then.", 2, false),
                Topic("Sorry, I'm not interested.", END_DIALOGUE),
                IfTopic(Chathead.HALF_GUILTY, "I've lost my oily fishing rod.", 9, isQuestComplete(player!!, Quests.HEROES_QUEST.questName) && !inInventory(player!!, Items.OILY_FISHING_ROD_1585) && !inBank(player!!, Items.OILY_FISHING_ROD_1585)),
                IfTopic("I want to find out how to catch a lava eel.", 3, isQuestInProgress(player!!, Quests.HEROES_QUEST.questName, 1, 99)),
            )
            2 -> end().also { openNpcShop(player!!, NPCs.GERRANT_558) }
            3 -> npc(Chathead.HALF_THINKING,"Lava eels eh? That's a tricky one that is, you'll need a", "lava-proof fishing line. The method for making this would", "be to take an ordinary fishing rod, and then cover it", "with the fire-proof Blamish Oil.").also { stage++ }
            4 -> if (isQuestComplete(player!!, Quests.HEROES_QUEST.questName)) {
                npc(Chathead.FRIENDLY,"Of course, you knew that already.").also { stage = 7 }
            } else {
                npc(Chathead.THINKING,"You know... thinking about it... I may have a jar of", "Blamish Slime around here somewhere... Now where did", "I put it?").also { stage++ }
            }
            5 -> sendDialogue(player!!, "Gerrant search around a bit.").also { stage++ }
            6 -> {
                if (addItem(player!!, Items.BLAMISH_SNAIL_SLIME_1581, 1)) {
                    npc(Chathead.HAPPY,"Aha! Here it is! Take this slime, mix it with some", "Harralander and water and you'll have the Blamish Oil", "you need for treating your fishing rod.")
                } else {
                    sendDialogue(player!!, "You do not have enough inventory space for the slime.")
                }
                stage = END_DIALOGUE
            }

            7 -> player(Chathead.HALF_ASKING, "So where can I fish lava eels?").also { stage++ }
            8 -> npc(Chathead.NEUTRAL,"Taverley dungeon or the lava maze in the Wilderness.").also { stage = END_DIALOGUE }
            9 -> {
                if (addItem(player!!, Items.OILY_FISHING_ROD_1585, 1)) {
                    sendItemDialogue(player!!, Items.OILY_FISHING_ROD_1585, "Gerrant replaces your oily fishing rod.")
                } else {
                    sendDialogue(player!!, "You do not have enough inventory space for the fishing rod.")
                }
                stage = END_DIALOGUE
            }
        }
    }
}
