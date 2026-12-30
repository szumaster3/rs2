package content.region.kandarin.east_ardougne.quest.hazeel_cult.dialogue

import content.data.Quests

import core.api.getAttribute
import core.api.getQuestStage
import core.api.sendMessage
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

@Initializable
class PhilipeDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(
        componentID: Int,
        buttonID: Int,
    ): Boolean {
        val questStage = getQuestStage(player!!, Quests.HAZEEL_CULT.questName)

        when {
            (questStage == 0) -> {
                when (stage) {
                    0 -> npcl(Chathead.CHILD_NORMAL, "Hello, how are you today?").also { stage++ }
                    1 -> playerl(Chathead.FRIENDLY, "Good thank you. And yourself?").also { stage++ }
                    2 -> npcl(Chathead.CHILD_NORMAL, "Fine and dandy.").also { stage = END_DIALOGUE }
                }
            }

            (questStage in 1..2) -> {
                when (stage) {
                    0 -> npcl(Chathead.CHILD_NORMAL, "Mommy said you're here to kill all the nasty people that keep breaking in.").also { stage++ }
                    1 -> playerl(Chathead.FRIENDLY, "Something like that.").also { stage++ }
                    2 -> npcl(Chathead.CHILD_FRIENDLY, "Can I watch?").also { stage++ }
                    3 -> playerl(Chathead.FRIENDLY, "No!").also { stage = END_DIALOGUE }
                }
            }

            (questStage == 3) -> {
                when (stage) {
                    0 -> {
                        if (getAttribute(player, "hazeelcult:mahjarrat", false) && !getAttribute(player, "hazeelcult:carnillean", false)) {
                            playerl(Chathead.FRIENDLY, "Hello there.").also { stage++ }
                        } else {
                            sendMessage(player, "They aren't interested in talking to you.").also { stage = END_DIALOGUE }
                        }
                    }
                    1 -> npcl(Chathead.CHILD_SAD, "Someone killed Scruffy. I liked Scruffy. He never told me off.").also { stage++ }
                    2 -> playerl(Chathead.HALF_GUILTY, "Yeah... it's a real shame.").also { stage++ }
                    3 -> npcl(Chathead.CHILD_SAD, "I want my mommy.").also { stage = END_DIALOGUE }
                }
            }

            (questStage == 100) -> when (stage) {
                0 -> {
                    if (getAttribute(player, "hazeelcult:mahjarrat", false) && !getAttribute(player, "hazeelcult:carnillean", false)) {
                        playerl(Chathead.FRIENDLY, "Hello there.").also { stage = 1 }
                    } else {
                        playerl(Chathead.FRIENDLY, "Hello youngster.").also { stage = 4 }
                    }
                }

                1 -> npcl(Chathead.CHILD_NORMAL, "What have you brought me? I want some more toys!").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "I'm afraid I don't have any toys.").also { stage++ }
                3 -> npcl(Chathead.CHILD_SAD, "Toys! I want toys!").also { stage = END_DIALOGUE }
                4 -> npcl(Chathead.CHILD_NORMAL, "Daddy says you don't like Mr. Jones. Mr. Jones is nice. He brings me toys and sweets.").also { stage++ }
                5 -> playerl(Chathead.FRIENDLY, "Jones is a bad man, Philipe.").also { stage++ }
                6 -> npcl(Chathead.CHILD_NORMAL, "You're a bad " + (if (player.isMale) "man" else "lady") + " I don't like you!").also { stage++ }
                7 -> playerl(Chathead.FRIENDLY, "I'll try and console myself about that disappointment somehow.").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.PHILIPE_CARNILLEAN_888)
}
