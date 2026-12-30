package content.region.asgarnia.burthorpe.quest.troll_stronghold.dialogue

import content.data.Quests

import core.api.getQuestStage
import core.api.sendMessage
import core.api.setQuestStage
import core.game.dialogue.Dialogue
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Dad dialogue.
 *
 * # Relations
 * - [Troll Stronghold][content.region.asgarnia.burthorpe.quest.troll_stronghold.TrollStronghold]
 */
@Initializable
class DadDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (getQuestStage(player!!, Quests.TROLL_STRONGHOLD.questName)) {
            in 3..4 -> {
                when (stage) {
                    START_DIALOGUE -> npcl(Chathead.OLD_HAPPY, "What tiny human do in troll arena? Dad challenge human to fight!").also { stage++ }
                    1 -> showTopics(
                        Topic(Chathead.THINKING, "Why are you called Dad?", 2),
                        Topic(Chathead.FRIENDLY, "I accept your challenge!", 3),
                        Topic(Chathead.SCARED, "Eek! No thanks.", END_DIALOGUE),
                    )
                    2 -> npcl(Chathead.OLD_HAPPY, "Troll named after first thing try to eat!").also { stage = 1 }
                    3 -> npcl(Chathead.OLD_HAPPY, "Tiny human brave. Dad squish!").also { stage++ }
                    4 -> npc!!.attack(player).also {
                        npc!!.skills.lifepoints = npc!!.skills.maximumLifepoints
                        setQuestStage(player!!, Quests.TROLL_STRONGHOLD.questName, 4)
                        stage = END_DIALOGUE
                    }
                }
            }

            in 5..100 -> {
                end()
                sendMessage(player, "He doesn't seem interested in talking right now.")
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.DAD_1125)
}

/**
 * Represents the Dad dialogue file.
 *
 * # Relations
 * - [Troll Stronghold][content.region.asgarnia.burthorpe.quest.troll_stronghold.TrollStronghold]
 */
class DadDialogueFile(private val dialogueNum: Int = 0) : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (dialogueNum) {
            1 -> when (stage) {
                START_DIALOGUE -> npcl(Chathead.OLD_HAPPY, "No human pass through arena without defeating Dad!").also {
                    stage = END_DIALOGUE
                    if (getQuestStage(player!!, Quests.TROLL_STRONGHOLD.questName) in 1..2) {
                        setQuestStage(player!!, Quests.TROLL_STRONGHOLD.questName, 3)
                    }
                }
            }

            2 -> when (stage) {
                START_DIALOGUE -> npcl(Chathead.OLD_NORMAL, "Tiny human brave. Dad squish!").also { stage++ }
                1 -> npc!!.attack(player).also {
                    npc!!.skills.lifepoints = npc!!.skills.maximumLifepoints
                    setQuestStage(player!!, Quests.TROLL_STRONGHOLD.questName, 4)
                    stage = END_DIALOGUE
                }
            }

            3 -> when (stage) {
                START_DIALOGUE -> npcl(Chathead.OLD_NORMAL, "Stop! You win. Not hurt Dad.").also { stage++ }
                1 -> showTopics(
                    Topic(Chathead.FRIENDLY, "I'll be going now.", END_DIALOGUE),
                    Topic(Chathead.ANGRY_WITH_SMILE, "I'm not done yet! Prepare to die!", 2),
                )

                2 -> player!!.attack(npc).also {
                    setQuestStage(player!!, Quests.TROLL_STRONGHOLD.questName, 5)
                    stage = END_DIALOGUE
                }
            }
        }
    }
}
