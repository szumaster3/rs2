package content.region.kandarin.east_ardougne.quest.plague_city.dialogue

import content.data.Quests

import content.region.kandarin.east_ardougne.quest.plague_city.cutscene.UndergroundCutscene
import content.region.kandarin.east_ardougne.quest.plague_city.plugin.PlagueCityPlugin
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Edmond dialogue.
 *
 * # Relations
 * - [Plague City][content.region.kandarin.west_ardougne.west.quest.elena.PlagueCity]
 */
@Initializable
class EdmondDialogue(player: Player? = null) : Dialogue(player) {

    val value = 0

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (inEquipmentOrInventory(player, Items.GAS_MASK_1506) && (getQuestStage(player, Quests.PLAGUE_CITY.questName) == 2)) {
            playerl(Chathead.FRIENDLY, "Hi Edmond, I've got the gas mask now.")
        } else if (getQuestStage(player, Quests.PLAGUE_CITY.questName) > 2) {
            playerl(Chathead.FRIENDLY, "Hello Edmond.")
        } else {
            playerl(Chathead.FRIENDLY, "Hello old man.")
        }
        return true
    }

    override fun handle(componentID: Int, buttonID: Int): Boolean {
        val bucketUses = getAttribute(player, PlagueCityPlugin.BUCKET_USES_ATTRIBUTE, value)
        var hasAnScroll = hasAnItem(player, Items.A_MAGIC_SCROLL_1505).container != null
        when (getQuestStage(player!!, Quests.PLAGUE_CITY.questName)) {
            0 -> when (stage) {
                0 -> npcl(Chathead.NEUTRAL, "Sorry, I can't stop to talk...").also { stage++ }
                1 -> playerl(Chathead.HALF_ASKING, "Why, what's wrong?").also { stage++ }
                2 -> npcl(Chathead.FRIENDLY, "I've got to find my daughter. I pray that she is still alive...").also { stage++ }
                3 -> options("What's happened to her?", "Well, good luck finding her.").also { stage++ }
                4 -> when (buttonID) {
                    1 -> playerl(Chathead.FRIENDLY, "What's happened to her?").also { stage++ }
                    2 -> playerl(Chathead.FRIENDLY, "Well, good luck finding her.").also { stage = END_DIALOGUE }
                }
                5 -> npcl(Chathead.NEUTRAL, "Elena's a missionary and a healer. Three weeks ago she managed to cross the Ardougne wall...").also { stage++ }
                6 -> npcl(Chathead.NEUTRAL, "No-one's allowed to cross the wall in case they spread the plague. But after hearing the screams of suffering she felt she had to help.").also { stage++ }
                7 -> npcl(Chathead.NEUTRAL, "She said she'd be gone for a few days but we've heard nothing since.").also { stage++ }
                8 -> options("Tell me more about the plague.", "Can I help find her?", "I'm sorry, I have to go.").also { stage++ }
                9 -> when (buttonID) {
                    1 -> playerl(Chathead.FRIENDLY, "Tell me more about the plague.").also { stage++ }
                    2 -> playerl(Chathead.FRIENDLY, "Can I help find her?").also { stage = 11 }
                    3 -> playerl(Chathead.FRIENDLY, "I'm sorry, I have to go.").also { stage = END_DIALOGUE }
                }
                10 -> npcl(Chathead.FRIENDLY, "The mourners can tell you more than me. They're the only ones allowed to cross the border. I do know the plague is a horrible way to go... That's why Elena felt she had to go help.").also { stage = 8 }
                11 -> npcl(Chathead.FRIENDLY, "Really, would you? I've been working on a plan to get into West Ardougne, but I'm too old and tired to carry it through.").also { stage++ }
                12 -> npcl(Chathead.FRIENDLY, "If you're going into West Ardougne you'll need protection from the plague. My wife made a special gas mask for Elena with dwellberries rubbed into it.").also { stage++ }
                13 -> npcl(Chathead.FRIENDLY, "Dwellberries help repel the virus! We need some more though...").also { stage++ }
                14 -> playerl(Chathead.ASKING, "Where can I find these dwellberries?").also { stage++ }
                15 -> npcl(Chathead.FRIENDLY, "The only place I know of is McGrubor's Wood just north of the Rangers' Guild.").also { stage++ }
                16 -> playerl(Chathead.FRIENDLY, "Ok, I'll go and get some.").also { stage++ }
                17 -> npcl(Chathead.NEUTRAL, "The foresters keep a close eye on it, but there is a back way in.").also { stage++ }
                18 -> {
                    end()
                    setQuestStage(player!!, Quests.PLAGUE_CITY.questName, 1)
                }
            }
            1 -> when (stage) {
                0 -> npcl(Chathead.NEUTRAL, "Have you got the dwellberries yet?").also { stage++ }
                1 -> {
                    if (!inInventory(player, Items.DWELLBERRIES_2126)) {
                        playerl(Chathead.FRIENDLY, "Sorry, I'm afraid not.").also { stage++ }
                    } else {
                        playerl(Chathead.FRIENDLY, "Yes I've got some here.").also { stage = 5 }
                    }
                }
                2 -> npcl(Chathead.NEUTRAL, "You'll probably find them in McGrubor's Wood it's just west of Seers village.").also { stage++ }
                3 -> playerl(Chathead.NEUTRAL, "Ok, I'll go and get some.").also { stage++ }
                4 -> npcl(Chathead.NEUTRAL, "The foresters keep a close eye on it, but there is a back way in.").also { stage = END_DIALOGUE }
                5 -> npcl(Chathead.NEUTRAL, "Take them to my wife Alrena, she's inside.").also { stage = END_DIALOGUE }
            }
            2 -> when (stage) {
                0 -> npcl(Chathead.NEUTRAL, "Good stuff, now for the digging. Beneath us are the Ardougne sewers, there you'll find the access to West Ardougne.").also { stage++ }
                1 -> npcl(Chathead.NEUTRAL, "The problem is the soil is rock hard. You'll need to pour on several buckets of water to soften it up. I'll keep an eye out for the mourners.").also { stage++ }
                2 -> {
                    end()
                    setQuestStage(player!!, Quests.PLAGUE_CITY.questName, 3)
                }
            }
            3 -> when (stage) {
                0 -> {
                    if (getVarbit(player, PlagueCityPlugin.MUD_PATCH_VARBIT) == 1) {
                        playerl(Chathead.NEUTRAL, "I've soaked the soil with water.").also { stage = 2 }
                    } else {
                        npcl(Chathead.FRIENDLY, "How's it going?").also { stage++ }
                    }
                }
                1 -> playerl(Chathead.NEUTRAL, "I still need to pour " + (4 - bucketUses) + " more buckets of water on the soil.").also { stage = END_DIALOGUE }
                2 -> npcl(Chathead.FRIENDLY, "That's great, it should be soft enough to dig through now.").also { stage = END_DIALOGUE }
            }
            4 -> when (stage) {
                0 -> npcl(Chathead.FRIENDLY, "I think it's the pipe to the south that comes up in West Ardougne.").also { stage++ }
                1 -> playerl(Chathead.NEUTRAL, "Alright I'll check it out.").also { stage++ }
                2 -> npcl(Chathead.NEUTRAL, "Once you're in the city look for a man called Jethick, he's an old friend and should help you. Send him my regards, I haven't seen him since before Elena was born.").also { stage++ }
                3 -> playerl(Chathead.NEUTRAL, "Alright, thanks I will.").also { stage = END_DIALOGUE }
            }

            5 -> when (stage) {
                0 -> playerl(Chathead.NEUTRAL, "Edmond, I can't get through to West Ardougne! There's an iron grill blocking my way, I can't pull it off alone.").also { stage++ }
                1 -> npcl(Chathead.NEUTRAL, "If you get some rope you could tie to the grill, then we could both pull it at the same time.").also { stage = END_DIALOGUE }
            }
            6 -> when (stage) {
                0 -> playerl(Chathead.NEUTRAL, "I've tied a rope to the grill over there, will you help me pull it off?").also { stage++ }
                1 -> npcl(Chathead.NEUTRAL, "Alright, let's get to it...").also { stage++ }
                2 -> {
                    end()
                    UndergroundCutscene(player!!).start()
                }
            }
            7 -> when (stage) {
                0 -> npcl(Chathead.NEUTRAL, "Have you found Elena yet?").also { stage++ }
                1 -> playerl(Chathead.NEUTRAL, "Not yet, it's a big city over there.").also { stage++ }
                2 -> npcl(Chathead.FRIENDLY, "Don't forget to look for my friend Jethick. He may be able to help.").also { stage = END_DIALOGUE }
            }
            8 -> when (stage) {
                0 -> npcl(Chathead.NEUTRAL, "Have you found Elena yet?").also { stage++ }
                1 -> playerl(Chathead.NEUTRAL, "Not yet, it's a big city over there. Do you have a picture of Elena?").also { stage++ }
                2 -> npcl(Chathead.FRIENDLY, "There should be a picture of Elena in the house. Please find her quickly, I hope it's not too late.").also { stage = END_DIALOGUE }
            }

            99 -> when (stage) {
                0 -> npcl(Chathead.NEUTRAL, "Thank you, thank you! Elena beat you back by minutes.").also { stage++ }
                1 -> npcl(Chathead.NEUTRAL, "Now I said I'd give you a reward. What can I give you as a reward I wonder?").also { stage++ }
                2 -> npcl(Chathead.NEUTRAL, "Here take this magic scroll, I have little use for it but it may help you.").also { stage++ }
                3 -> {
                    end()
                    finishQuest(player, Quests.PLAGUE_CITY.questName)
                }
            }

            100 -> when (stage) {
                0 -> npcl(Chathead.FRIENDLY, "Ah hello again, and thank you again for rescuing my daughter.").also { stage++ }
                1 -> {
                    if (!hasAnScroll) {
                        options("Do you have any more of those scrolls?", "No problem.").also { stage++ }
                    } else {
                        playerl(Chathead.NEUTRAL, "No problem.").also { stage = END_DIALOGUE }
                    }
                }
                2 -> when (buttonID) {
                    1 -> playerl(Chathead.NEUTRAL, "Do you have any more of those scrolls?").also { stage++ }
                    2 -> playerl(Chathead.NEUTRAL, "No problem.").also { stage = END_DIALOGUE }
                }
                3 -> npcl(Chathead.FRIENDLY, "Here take this magic scroll, I have little use for it but it may help you.").also {
                    addItemOrDrop(player!!, Items.A_MAGIC_SCROLL_1505)
                    stage = END_DIALOGUE
                }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.EDMOND_714)
}
