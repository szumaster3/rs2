package content.global.travel.balloon_transport_system

import core.api.openInterface
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.IfTopic
import core.game.dialogue.Topic
import core.tools.END_DIALOGUE
import shared.consts.Components

/**
 * Represents the assistant dialogue.
 *
 * # Relations
 * - [BalloonTravelDefinition]
 */
class AssistantDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        val faceExpression = if (npc!!.id != 5064) Chathead.HALF_GUILTY else Chathead.OLD_NORMAL
        when (stage) {
            0 -> npcl(faceExpression, "Do you want to use the balloon? Just so you know, some locations require special logs and high Firemaking skills.").also { stage++ }
            1 -> showTopics(
                Topic("Yes.", 2, true),
                Topic("No.", END_DIALOGUE),
                Topic("Who are you?", npc?.id),
                Topic("Store-logs", 10),
                IfTopic("Check charges", 11, BalloonUtils.getCharges(player!!) > 1)
            )
            2 -> {
                end()
                openInterface(player!!, Components.ZEP_BALLOON_MAP_469)
            }
            3 -> npcl(faceExpression, "Do you want to use the balloon?").also { stage = 1 }
            4 -> playerl(Chathead.ASKING, "Why?").also { stage++ }
            5 -> npcl(Chathead.OLD_LAUGH1, "They said I was too full of hot air.").also { stage = 3 }

            5066 -> npcl(faceExpression, "I am a Serf. Assistant Serf to you! Auguste freed me and gave me this job.").also { stage = 3 }
            5065 -> npcl(faceExpression, "I am Assistant Brock. I serve under Auguste as his number two assistant.").also { stage = 3 }
            5063 -> npcl(faceExpression, "I am Assistant Marrow. I'm working here part time while I study to be a doctor.").also { stage = 3 }
            5064 -> npcl(faceExpression, "I am Assistant Le Smith. I used to work as a glider pilot, but they kicked me off.").also { stage = 4 }
            5062 -> npcl(faceExpression, "I am Stan. Auguste hired me to look after this balloon. I make sure people are prepared to fly.").also { stage = 3 }

            10 -> {
                val gained = BalloonUtils.handOverLogs(player!!)
                val chargeAmount = BalloonUtils.getCharges(player!!)
                if (gained > 0) {
                    npcl(Chathead.HAPPY, "Thanks! You now have $chargeAmount charges.").also { stage = END_DIALOGUE }
                } else {
                    npcl(Chathead.SAD, "You don't have any logs that I can store. You currently have $chargeAmount charges.").also { stage = END_DIALOGUE }
                }
            }

            11 -> {
                val chargeAmount = BalloonUtils.getCharges(player!!)
                npc("You have $chargeAmount charges.").also { stage = END_DIALOGUE }
            }
        }
    }
}