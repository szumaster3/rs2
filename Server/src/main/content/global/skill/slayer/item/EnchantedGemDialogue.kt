package content.global.skill.slayer.item

import content.global.skill.slayer.Tasks
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.IfTopic
import core.game.dialogue.Topic
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents Enchanted gem dialogue.
 */
class EnchantedGemDialogue : DialogueFile() {
    var firstRun = true

    override fun handle(
        componentID: Int,
        buttonID: Int,
    ) {
        npc = getSlayerMaster(player!!)
        val chathead = if (npc?.id == NPCs.CHAELDAR_1598) Chathead.OLD_NORMAL else Chathead.HALF_ASKING
        when (stage) {
            0 -> npcl(chathead, "Hello there ${player!!.username}, what can I help you with?").also { stage++ }
            1 ->
                showTopics(
                    Topic(Chathead.ASKING, "How am I doing so far?", 100),
                    Topic(Chathead.HALF_ASKING, "Who are you?", 200),
                    Topic(Chathead.HALF_ASKING, "Where are you?", 300),
                    Topic(Chathead.FRIENDLY, "Got any tips for me?", 400),
                    IfTopic(Chathead.FRIENDLY, "Nothing really.", END_DIALOGUE, firstRun, true),
                    IfTopic(Chathead.HAPPY, "That's all thanks.", END_DIALOGUE, !firstRun, true),
                )

            100 -> {
                firstRun = false
                if (!hasSlayerTask(player!!)) {
                    npcl(chathead, "You need something new to hunt. Come and see me when you can and I'll give you a new task.").also { stage = 1 }
                } else {
                    if (getSlayerTask(player!!) == Tasks.JAD) {
                        npcl(chathead, "You're currently assigned to kill TzTok-Jad!")
                    } else {
                        npcl(chathead, "You're currently assigned to kill ${getSlayerTaskName(player!!)}s; only ${getSlayerTaskKillsRemaining(player!!)} more to go.")
                    }
                    stage = 1
                }
            }

            200 -> {
                firstRun = false
                npcl(chathead, "My name's ${getSlayerMaster(player!!).name}, I'm the Slayer Master best able to train you.").also { stage = 1 }
            }

            300 -> {
                firstRun = false
                npcl(chathead, "You'll find me in ${getSlayerMasterLocation(player!!)}, I'll be here when you need a new task.").also { stage = 1 }
            }

            400 -> {
                firstRun = false
                npc(chathead, *getSlayerTip(player!!))
                stage++
            }

            401 -> player(Chathead.HAPPY, "Great, thanks!").also { stage = 1 }
        }
    }
}
