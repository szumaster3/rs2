package content.region.asgarnia.falador.plugin.temple_knights

import content.data.Quests

import core.api.hasRequirement
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.shops.Shops
import core.tools.END_DIALOGUE

/**
 * Represents the Sir Vyvin dialogue.
 * @author 'Vexia
 */
class SirVyvinDialogue: DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        val rank = WhiteKnightRankManager.getRank(player!!)
        when (stage) {
            0 -> player("Hello.").also { stage++ }
            1 -> npc("Greetings traveller.").also { stage++ }
            2 -> showTopics(
                Topic("Do you have anything to trade?",10),
                Topic("Why are there so many knights in this city?",30),
                Topic("Can I just distract you for a minute?", 40, true),
            )
            // Trade.
            10 -> {
                when {
                    !hasRequirement(player!!, Quests.WANTED.questName) -> npc("No, I'm sorry.").also { stage = END_DIALOGUE }
                    rank == WhiteKnightsRank.UNRANKED -> {
                        npcl(Chathead.NEUTRAL,"Well, maybe I do, but you need to prove yourself worthy as a White Knight before I will sell you anything.")
                        stage++
                    }
                    else -> {
                        npc(Chathead.HAPPY,"Well, of course!", "I AM the White Knights armourer after all!")
                        stage = 15
                    }
                }
            }
            11 -> playerl(Chathead.ASKING, "And how can I do that?").also { stage++ }
            12 -> npcl(Chathead.HALF_GUILTY,"Kill Black Knights and make sure you don't kill any White Knights!").also { stage++ }
            13 -> playerl(Chathead.HALF_GUILTY,"Well, okay then.").also { stage = END_DIALOGUE }

            15 -> {
                npcl(Chathead.HAPPY, getRankDialogue(rank))
                stage++
            }
            16 -> {
                if (!hasRequirement(player!!, Quests.WANTED.questName) || rank == WhiteKnightsRank.UNRANKED) {
                    npc("No, I'm sorry.").also { stage = END_DIALOGUE }
                    return
                }
                end()
                Shops.openId(player!!, getShopForRank(rank))
            }

            // Why so many knights?
            30 -> npcl(Chathead.FRIENDLY, "We are the White Knights of Falador. We are the most powerful order of knights in the land.").also { stage++ }
            31 -> npcl(Chathead.FRIENDLY,"We are helping King Vallance rule the kingdom as he is getting old and tired.").also { stage = 2 }

            // Distraction.
            40 -> playerl(Chathead.HALF_ASKING, "while I distract you, so that my friend over there can do something while you're busy being distracted by me?").also { stage++ }
            41 -> npcl(Chathead.ASKING,"... ...what?").also { stage++ }
            42 -> npcl(Chathead.HALF_THINKING,"I'm... not sure what you're asking me... you want to join the White Knights?").also { stage++ }
            43 -> playerl(Chathead.FRIENDLY, "Nope. I'm just trying to distract you.").also { stage++ }
            44 -> npc(Chathead.THINKING, "... ...you are very odd.").also { stage++ }
            45 -> player(Chathead.HALF_ASKING,"So can I distract you some more?").also { stage++ }
            46 -> npcl(Chathead.NEUTRAL,"... ...I don't think I want to talk to you anymore.").also { stage++ }
            47 -> player(Chathead.HALF_GUILTY, "Ok. My work here is done. 'Bye!").also { stage = END_DIALOGUE }
        }
    }

    /**
     * Returns player rank.
     */
    private fun getRankDialogue(rank: WhiteKnightsRank): String = when (rank) {
        WhiteKnightsRank.NOVICE -> "You are currently at Novice level within the White Knights, so your access to equipment is limited."
        WhiteKnightsRank.PEON -> "You are at Peon level within the White Knights, so not much to choose from I'm afraid."
        WhiteKnightsRank.PAGE -> "You've reached Page level, that shows a bit of dedication you know! Your available equipment will reflect that!"
        WhiteKnightsRank.NOBLE -> "And may I say what a pleasure it is to serve any Knight who has achieved Noble level!"
        WhiteKnightsRank.ADEPT -> "And it is so very rare that I see any White Knight who has reached Adept level!"
        WhiteKnightsRank.MASTER -> "And for a dedicated White Knight to have reached Master level like yourself, you get only the very best of all equipment available!"
        else -> "Hmm, I'm not sure what rank you are. Strange!"
    }

    /**
     * Returns the shop id for rank.
     */
    private fun getShopForRank(rank: WhiteKnightsRank): Int = when (rank) {
        WhiteKnightsRank.NOVICE -> 267
        WhiteKnightsRank.PEON -> 268
        WhiteKnightsRank.PAGE -> 269
        WhiteKnightsRank.NOBLE -> 270
        WhiteKnightsRank.ADEPT -> 271
        WhiteKnightsRank.MASTER -> 272
        else -> 267
    }

}