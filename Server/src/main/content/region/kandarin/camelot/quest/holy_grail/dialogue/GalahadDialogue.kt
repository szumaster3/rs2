package content.region.kandarin.camelot.quest.holy_grail.dialogue

import content.data.Quests

import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.IfTopic
import core.game.dialogue.Topic
import core.game.node.entity.npc.NPC
import core.game.node.item.Item
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.Items.CUP_OF_TEA_712
import shared.consts.NPCs

/**
 * Represents the Galahad dialogue.
 *
 * # Relations
 * - [Holy Grail][content.region.kandarin.camelot.quest.holy_grail.HolyGrail]
 * @author afaroutdude
 */
class GalahadDialogue : DialogueFile() {
    val STAGE_WHY_LEAVE = 40
    val STAGE_CUP_TEA = 5
    var STAGE_GRAIL_WITH_YOU = 50
    var STAGE_HOW_FIND = 35
    var STAGE_WHAT_TALKING = 30
    var STAGE_GET_GOING = 60
    var STAGE_BETTER_GET_ON = 43

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.BROTHER_GALAHAD_218)
        when (stage) {
            0 -> npcl(Chathead.NEUTRAL, "Welcome to my home. It's rare for me to have guests! Would you like a cup of tea? I'll just put the kettle on.").also { stage++ }
            1 -> sendDialogue(player!!, "Brother Galahad hangs a kettle over the fire.").also { stage++ }
            2 -> showTopics(
                Topic(Chathead.NEUTRAL, "Are you any relation to Brother Galahad?", 3),
                IfTopic(Chathead.NEUTRAL, "I'm on a quest to find the Holy Grail!", 20, getQuestStage(player!!, Quests.HOLY_GRAIL.questName) >= 20 && !isQuestComplete(player!!, Quests.HOLY_GRAIL.questName)),
                Topic(Chathead.NEUTRAL, "Do you get lonely here on your own?", 10),
                IfTopic(Chathead.NEUTRAL, "I seek an item from the realm of the Fisher King.", 70, (getQuestStage(player!!, Quests.HOLY_GRAIL.questName) >= 30) && !player!!.hasItem(Item(Items.HOLY_TABLE_NAPKIN_15, 1)),),
            )
            3 -> npcl(Chathead.FRIENDLY, "I AM Brother Galahad.").also { stage++ }
            4 -> npcl(Chathead.FRIENDLY, "Although I've retired as a Knight, and now live as a solitary monk. Also, I prefer to be known as brother rather than sir now. Half a moment, your cup of tea is ready.").also { stage++ }
            STAGE_CUP_TEA -> sendItemDialogue(player!!, CUP_OF_TEA_712, "Brother Galahad gives you a cup of tea.").also {
                addItemOrDrop(player!!, CUP_OF_TEA_712)
                stage = END_DIALOGUE
            }
            10 -> npcl(Chathead.FRIENDLY, "Sometimes I do, yes. Still not many people to share my solidarity with, as most of the religious men around here are worshippers of Saradomin. Half a moment, your cup of tea is ready.").also { stage = STAGE_CUP_TEA }
            20 -> npcl(Chathead.NEUTRAL, "Ah... the Grail... yes... that did fill me with wonder! Oh, that I could have stayed forever! The spear, the food, the people...").also { stage++ }
            21 -> showTopics(
                Topic(Chathead.NEUTRAL, "So how can I find it?", STAGE_HOW_FIND),
                Topic(Chathead.NEUTRAL, "What are you talking about?", STAGE_WHAT_TALKING),
                Topic(Chathead.NEUTRAL, "Why did you leave?", STAGE_WHY_LEAVE),
                Topic(Chathead.NEUTRAL, "Why didn't you bring the Grail with you?", STAGE_GRAIL_WITH_YOU),
            )
            STAGE_WHAT_TALKING -> npcl(Chathead.NEUTRAL, "The Grail castle... It's... hard to describe with words. It mostly felt like a dream!").also { stage++ }
            31 -> showTopics(
                Topic(Chathead.NEUTRAL, "So how can I find it?", STAGE_HOW_FIND),
                Topic(Chathead.NEUTRAL, "Why did you leave?", STAGE_WHY_LEAVE),
                Topic(Chathead.NEUTRAL, "Why didn't you bring the Grail with you?", STAGE_GRAIL_WITH_YOU),
                Topic(Chathead.NEUTRAL, "Well, I'd better be going then.", STAGE_GET_GOING),
            )
            STAGE_HOW_FIND -> npcl(Chathead.NEUTRAL, "I did not find it through looking - though admittedly I looked long and hard - eventually, it found me.").also { stage++ }
            36 -> showTopics(
                Topic(Chathead.NEUTRAL, "What are you talking about?", STAGE_WHAT_TALKING),
                Topic(Chathead.NEUTRAL, "Why did you leave?", STAGE_WHY_LEAVE),
                Topic(Chathead.NEUTRAL, "Why didn't you bring the Grail with you?", STAGE_GRAIL_WITH_YOU),
                Topic(Chathead.NEUTRAL, "Well, I'd better be going then.", STAGE_GET_GOING),
            )
            STAGE_WHY_LEAVE -> npcl(Chathead.NEUTRAL, "Apparently the time is getting close when the world will need Arthur and his knights of the round table again.").also { stage++ }
            41 -> npcl(Chathead.NEUTRAL, "And that includes me.").also { stage++ }
            42 -> npcl(Chathead.NEUTRAL, "Leaving was tough for me, so I took this small cloth from the table as a keepsake.").also { stage++ }
            STAGE_BETTER_GET_ON -> {
                playerl(Chathead.NEUTRAL, "I'd better get on with the quest.")
                stage++
            }
            44 -> npcl(Chathead.NEUTRAL, "Half a moment, your cup of tea is ready.").also { stage++ }
            45 -> sendItemDialogue(player!!, CUP_OF_TEA_712, "Brother Galahad gives you a cup of tea.").also {
                addItemOrDrop(player!!, CUP_OF_TEA_712)
                stage = END_DIALOGUE
            }
            STAGE_GRAIL_WITH_YOU -> npcl(Chathead.NEUTRAL, "...I'm not sure. Because... it seemed to be... NEEDED in the Grail castle? Half a moment, your cup of tea is ready.").also { stage = STAGE_CUP_TEA }
            STAGE_GET_GOING -> npcl(Chathead.NEUTRAL, "Half a moment, your cup of tea is ready.").also { stage++ }
            61 -> sendItemDialogue(player!!, CUP_OF_TEA_712, "Brother Galahad gives you a cup of tea.").also {
                addItemOrDrop(player!!, CUP_OF_TEA_712)
                stage++
            }
            62 -> npcl(Chathead.NEUTRAL, "If you do come across any particularily difficult obstacles on your quest, do not hesitate to ask my advice.").also { stage++ }
            63 -> npcl(Chathead.NEUTRAL, "I know more about the realm of the Grail than many, and I have a feeling you may need to come back and speak to me anyway...").also { stage = END_DIALOGUE }
            70 -> npcl(Chathead.NEUTRAL, "Funny you should mention that, but when I left there I took this small cloth from the table as a keepsake.").also { stage++ }
            71 -> playerl(Chathead.NEUTRAL, "I don't suppose I could borrow that? It could come in useful on my quest.").also { stage++ }
            72 -> sendItemDialogue(player!!, Items.HOLY_TABLE_NAPKIN_15, "Galahad reluctantly passes you a small cloth.").also {
                if (!player!!.hasItem(Item(Items.HOLY_TABLE_NAPKIN_15, 1))) {
                    addItemOrDrop(player!!, Items.HOLY_TABLE_NAPKIN_15)
                }
                stage = STAGE_BETTER_GET_ON
            }
            73 -> playerl(Chathead.NEUTRAL, "I'd better get on with the quest.").also { stage = STAGE_GET_GOING }
        }
    }
}
