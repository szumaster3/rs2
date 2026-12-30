package content.region.asgarnia.taverley.quest.witchs_house.dialogue

import content.data.Quests

import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Boy dialogue in Witches' House quest.
 */
@Initializable
class BoyDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        val quest = getQuestStage(player, Quests.WITCHS_HOUSE.questName)

        if (quest < 10) {
            playerl(Chathead.FRIENDLY, "Hello young man.")
            stage = 1
            return true
        }

        if (quest == 100) {
            sendDialogue("The boy is too busy playing with his ball to talk.")
            stage = END_DIALOGUE
            return true
        }

        if (!inInventory(player, Items.BALL_2407)) {
            npcl(Chathead.CHILD_GUILTY, "Have you gotten my ball back yet?")
            stage = 11
            return true
        }

        playerl(Chathead.FRIENDLY, "Hi, I have got your ball back. It was MUCH harder than I thought it would be.")
        stage = 11
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            1 -> {
                sendDialogue("The boy sobs.")
                stage++
            }

            2 -> {
                options("What's the matter?", "Well if you're not going to answer then I'll go.")
                stage++
            }

            3 -> when (buttonId) {
                1 -> {
                    playerl(Chathead.HALF_ASKING, "What's the matter?")
                    stage = 5
                }

                2 -> {
                    playerl(Chathead.NEUTRAL, "Well if you're not going to answer then I'll go.")
                    stage++
                }
            }

            4 -> {
                sendDialogue("The boy sniffs slightly.")
                stage = END_DIALOGUE
            }

            5 -> {
                npc(
                    Chathead.CHILD_SAD,
                    "I've kicked my ball over that hedge, into that garden!",
                    "The old lady who lives there is scary... She's locked the",
                    "ball in her wooden shed! Can you get my ball back for",
                    "me please?",
                )
                stage++
            }

            6 -> {
                options("Ok, I'll see what I can do.", "Get it back yourself.")
                stage++
            }

            7 -> when (buttonId) {
                1 -> {
                    playerl(Chathead.HAPPY, "Ok, I'll see what I can do.")
                    stage = 10
                }

                2 -> {
                    player(Chathead.NEUTRAL, "Get it back yourself.")
                    stage++
                }
            }

            8 -> {
                npc(Chathead.CHILD_SAD, "You're a meany.")
                stage++
            }

            9 -> {
                sendDialogue("The boy starts crying again.")
                stage = END_DIALOGUE
            }

            10 -> {
                npc(Chathead.CHILD_FRIENDLY, "Thanks ${if (player.isMale) "mister" else "lady"}!")
                startQuest(player, Quests.WITCHS_HOUSE.questName)
                stage = END_DIALOGUE
            }

            11 -> if (!inInventory(player, Items.BALL_2407)) {
                player("Not yet.")
                stage++
            } else {
                sendItemDialogue(player, Items.BALL_2407, "You give the ball back.")
                stage = 13
            }

            12 -> {
                npc(Chathead.CHILD_GUILTY, "Well it's in the shed in that garden.")
                stage = END_DIALOGUE
            }

            13 -> {
                npc(Chathead.CHILD_FRIENDLY, "Thank you so much!")
                stage++
            }

            14 -> {
                end()
                if (!isQuestComplete(player, Quests.WITCHS_HOUSE.questName) && removeItem(player, Items.BALL_2407)) {
                    finishQuest(player, Quests.WITCHS_HOUSE.questName)
                }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.BALLBOY_895)
}
