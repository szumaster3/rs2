package content.region.kandarin.camelot.quest.holy_grail.dialogue

import content.data.Quests

import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.interaction.QueueStrength
import core.game.node.entity.npc.NPC
import core.game.world.map.Location
import core.game.world.repository.Repository
import core.tools.END_DIALOGUE
import core.tools.secondsToTicks
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Sir Percival dialogue.
 *
 * # Relations
 * - [Holy Grail][content.region.kandarin.camelot.quest.holy_grail.HolyGrail]
 */
class SirPercivalDialogue(val interactionType: String) : DialogueFile() {
    val STAGE_COME_KING = 10
    val STAGE_FATHER_SPEAK = 30
    val STAGE_BEEN_TOLD = 13

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.SIR_PERCIVAL_211)

        when (stage) {
            0 -> {
                if (interactionType == "prod") {
                    sendDialogue(player!!, "You hear a muffled groan. The sack wriggles slightly.")
                    stage = END_DIALOGUE
                } else if (interactionType == "open") {
                    if (getQuestStage(player!!, Quests.HOLY_GRAIL.questName) != 40) {
                        sendMessage(player!!, "I have no reason to do that.")
                        end()
                        stage = END_DIALOGUE
                    } else {
                        sendDialogueLines(player!!, "You hear muffled noises from the sack. You open the sack.")
                        stage++
                    }
                } else {
                    if (getQuestStage(player!!, Quests.HOLY_GRAIL.questName) >= 50) {
                        npcl(Chathead.NEUTRAL, "I said I will see you there then!").also { stage = END_DIALOGUE }
                    } else if (getQuestStage(player!!, Quests.HOLY_GRAIL.questName) == 40) {
                        createSirAndSpeak()
                        stage = 2
                    } else {
                        end()
                        stage = END_DIALOGUE
                    }
                }
            }
            1 -> {
                createSirAndSpeak()
                stage++
            }
            2 -> showTopics(
                Topic(Chathead.NEUTRAL, "How did you end up in a sack?", 3),
                Topic(Chathead.NEUTRAL, "Come with me, I shall make you a king.", STAGE_COME_KING),
                Topic(Chathead.NEUTRAL, "Your father wishes to speak to you.", STAGE_FATHER_SPEAK),
            )
            3 -> npcl(Chathead.NEUTRAL, "It's a little embarrassing really.").also { stage++ }
            4 -> npcl(Chathead.NEUTRAL, "After going on a long and challenging quest to retrieve the boots of Arkaneeses, defeating many powerful enemies on the way, I fell into a goblin trap!").also { stage++ }
            5 -> npcl(Chathead.NEUTRAL, "I've been kept as a slave here for the last 3 months!").also { stage++ }
            6 -> npcl(Chathead.NEUTRAL, "A day or so ago, they decided it was a fun game to put me in this sack: then they forgot about me!").also { stage++
            }

            7 -> npcl(Chathead.NEUTRAL, "I'm now very hungry, and my bones feel very stiff.").also { stage++ }
            8 -> showTopics(
                Topic(Chathead.NEUTRAL, "Come with me, I shall make you a king.", STAGE_COME_KING),
                Topic(Chathead.NEUTRAL, "Your father wishes to speak to you.", STAGE_FATHER_SPEAK),
            )
            STAGE_COME_KING -> npcl(Chathead.THINKING, "What are you talking about?").also { stage++ }
            11 -> npcl(Chathead.THINKING, "The king of where?").also { stage++ }
            12 -> playerl(Chathead.NEUTRAL, "Your father is apparently someone called the Fisher King. He is dying and wishes you to be his heir.").also { stage++ }
            STAGE_BEEN_TOLD -> npcl(Chathead.SAD, "I have been told that before.").also { stage++ }
            14 -> npcl(Chathead.SAD, "I have not been able to find that castle again though...").also { stage++ }
            15 -> playerl(Chathead.NEUTRAL, "Well, I do have the means to get us there - a magic whistle!").also { stage++ }
            16 -> {
                if (inInventory(player!!, Items.MAGIC_WHISTLE_16)) {
                    sendDialogueLines(player!!, "You give a whistle to Sir Percival. You tell sir Percival what to do", "with the whistle.").also { stage++ }
                } else {
                    playerl(Chathead.NEUTRAL, "Or... I thought I did.")
                    stage = END_DIALOGUE
                }
            }

            17 -> {
                if (getQuestStage(player!!, Quests.HOLY_GRAIL.questName) != 40 ||
                    !removeItem(player!!, Items.MAGIC_WHISTLE_16)
                ) {
                    end()
                    stage = END_DIALOGUE
                    return
                }
                npcl(Chathead.NEUTRAL, "Ok, I will see you there then!").also {
                    setQuestStage(player!!, Quests.HOLY_GRAIL.questName, 50)
                    stage = END_DIALOGUE
                }
            }
            STAGE_FATHER_SPEAK -> npcl(Chathead.NEUTRAL, "My father? You have spoken to him recently?").also { stage++ }
            31 -> playerl(Chathead.NEUTRAL, "He is dying and wishes you to be his heir.").also { stage = STAGE_BEEN_TOLD }
        }
    }

    private fun createSirAndSpeak() {
        if (Repository.findNPC(NPCs.SIR_PERCIVAL_211) == null) {
            var perc = NPC(NPCs.SIR_PERCIVAL_211, Location.create(2961, 3505, 0))
            perc.isWalks = false
            perc.init()
            perc.face(player!!)

            queueScript(perc, secondsToTicks(60), QueueStrength.SOFT) { _ ->
                if (perc != null) {
                    perc.clear()
                }
                return@queueScript stopExecuting(perc)
            }
        }

        npcl(Chathead.HAPPY, "Wow, thank you! I could hardly breathe in there!")
    }
}
