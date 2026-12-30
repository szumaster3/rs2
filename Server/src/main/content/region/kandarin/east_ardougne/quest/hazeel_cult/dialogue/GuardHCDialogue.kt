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
class GuardHCDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(componentID: Int, buttonID: Int): Boolean {
        val questStage = getQuestStage(player!!, Quests.HAZEEL_CULT.questName)

        when {
            (questStage == 0) -> {
                when (stage) {
                    0 -> playerl(Chathead.FRIENDLY, "Hello.").also { stage++ }
                    1 -> npcl(Chathead.FRIENDLY, "Hello. If you've come to admire the Carnillean family home, I must warn you not to cause any trouble. Due to recent criminal activities against such a prominent member of Ardougnian politics,").also { stage++ }
                    2 -> npcl(Chathead.FRIENDLY, "I have been sent here on special guard duty to ensure the Carnilleans' security.").also { stage++ }
                    3 -> npcl(Chathead.FRIENDLY, "Anyone caught interfering with the person or possessions of said Carnilleans will be taken to jail so quickly that their feet won't touch the floor!").also { stage++ }
                    4 -> playerl(Chathead.FRIENDLY, "Well, I wasn't actually planning on doing anything like that...").also { stage++ }
                    5 -> npcl(Chathead.FRIENDLY, "Glad to hear it. Let's keep it that way, hmmm?").also { stage = END_DIALOGUE }
                }
            }

            (questStage in 1..2) -> {
                when (stage) {
                    0 -> playerl(Chathead.FRIENDLY, "Hello there.").also { stage++ }
                    1 -> npcl(Chathead.FRIENDLY, "Hello there. I hear you're after that cult who broke in the other night. It always gladdens me when civilians assist the law like this.").also { stage++ }
                    2 -> playerl(Chathead.FRIENDLY, "I'm just happy to be of help.").also { stage = END_DIALOGUE }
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
                    1 -> npcl(Chathead.SAD, "Today is a dark day. Those cultists have been back, and this time they've gone further than ever before! Murder! We can't afford to keep letting them get away with this.").also { stage = END_DIALOGUE }
                }
            }

            (questStage == 100) -> when (stage) {
                0 -> {
                    if (getAttribute(player, "hazeelcult:mahjarrat", false) && !getAttribute(player, "hazeelcult:carnillean", false)) {
                        playerl(Chathead.FRIENDLY, "Hello there.").also { stage = 1 }
                    } else {
                        playerl(Chathead.FRIENDLY, "Hello.").also { stage = 6 }
                    }
                }
                1 -> npcl(Chathead.NEUTRAL, "Hello, adventurer. It's a shame you never found that cult. We have a horrible suspicion that there's been another burglary.").also { stage++ }
                2 -> playerl(Chathead.NEUTRAL, "That's worrying.").also { stage++ }
                3 -> npcl(Chathead.NEUTRAL, "Yes, it is. The thing is, we can't even work out what they've taken! It's all very odd.").also { stage++ }
                4 -> playerl(Chathead.HALF_ASKING, "Is there anything more I can do to help?").also { stage++ }
                5 -> npcl(Chathead.NEUTRAL, "I don't think so. Sir Ceril says you've done enough.").also { stage = END_DIALOGUE }
                6 -> npcl(Chathead.ANNOYED, "Well well well... if it isn't our very own local hero. Good to see you managed to clear your name I always had faith in you!").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.GUARD_CARNILLEAN_887)
}
