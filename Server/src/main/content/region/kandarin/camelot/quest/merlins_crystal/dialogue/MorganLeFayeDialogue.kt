package content.region.kandarin.camelot.quest.merlins_crystal.dialogue

import content.data.Quests

import content.data.GameAttributes
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.npc.NPC
import core.game.world.repository.Repository
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Morgan Le Faye dialogue.
 *
 * # Relations
 * - [Merlin Crystal][content.region.kandarin.camelot.quest.merlins_crystal.MerlinCrystal]
 */
class MorganLeFayeDialogue : DialogueFile() {
    var STAGE_VANISH = 50
    var STAGE_EXCALIBUR = 15
    var STAGE_MAGIC_WORDS = 32
    var STAGE_KILL = 100

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.MORGAN_LE_FAYE_248)

        when (stage) {
            0 -> {
                val sirMordred = Repository.findNPC(NPCs.SIR_MORDRED_247)
                sirMordred?.lock()

                npcl(Chathead.SCARED, "STOP! Please... spare my son.")
                stage++
            }

            1 -> showTopics(
                Topic(Chathead.ANGRY, "Tell me how to untrap Merlin and I might.", 3),
                Topic(Chathead.ANGRY, "No. He deserves to die.", STAGE_KILL),
                Topic(Chathead.NEUTRAL, "Ok then.", STAGE_VANISH),
            )

            2 -> npcl(Chathead.NEUTRAL, "You have guessed correctly that I'm responsible for that.").also { stage++ }
            3 -> npcl(Chathead.NEUTRAL, "I suppose I can live with that fool Merlin being loose for the sake of my son.").also { stage++ }
            4 -> npcl(Chathead.NEUTRAL, "Setting him free won't be easy though.").also { stage++ }
            5 -> npcl(Chathead.NEUTRAL, "You will need to find a magic symbol as close to the crystal as you can find.").also { stage++ }
            6 -> npcl(Chathead.NEUTRAL, "You will then need to drop some bats' bones on the magic symbol while holding a lit black candle.").also { stage++ }
            7 -> npcl(Chathead.NEUTRAL, "This will summon a mighty spirit named Thrantax.").also { stage++ }
            8 -> npcl(Chathead.NEUTRAL, "You will need to bind him with magic words.").also { stage++ }
            9 -> npcl(Chathead.NEUTRAL, "Then you will need the sword Excalibur with which the spell was bound in order to shatter the crystal.").also { stage++ }
            10 -> showTopics(
                Topic(Chathead.NEUTRAL, "So where can I find Excalibur?", STAGE_EXCALIBUR),
                Topic(Chathead.NEUTRAL, "OK I will do all that.", STAGE_VANISH),
                Topic(Chathead.NEUTRAL, "What are the magic words?", STAGE_MAGIC_WORDS),
            )

            STAGE_EXCALIBUR -> npcl(Chathead.NEUTRAL, "The lady of the lake has it. I don't know if she'll give it to you though, she can be rather temperamental.").also {
                if (getQuestStage(player!!, Quests.MERLINS_CRYSTAL.questName) == 30) {
                    setQuestStage(player!!, Quests.MERLINS_CRYSTAL.questName, 40)
                }
                stage = 31
            }

            31 -> showTopics(
                Topic(Chathead.NEUTRAL, "OK, I will go do all that.", STAGE_VANISH),
                Topic(Chathead.NEUTRAL, "What are the magic words?", STAGE_MAGIC_WORDS),
            )

            STAGE_MAGIC_WORDS -> npcl(Chathead.NEUTRAL, "You will find the magic words at the base of one of the chaos altars.").also { stage++ }
            33 -> npcl(Chathead.NEUTRAL, "Which chaos altar I cannot remember.").also { stage++ }
            34 -> showTopics(
                Topic(Chathead.NEUTRAL, "So where can I find Excalibur?", STAGE_EXCALIBUR),
                Topic(Chathead.NEUTRAL, "OK I will go do all that.", STAGE_VANISH),
            )
            STAGE_VANISH -> {
                morganDisapear(true)
                stage = END_DIALOGUE
            }

            STAGE_KILL -> {
                val sirMordred = Repository.findNPC(NPCs.SIR_MORDRED_247)

                if (sirMordred != null && sirMordred.isActive) {
                    player!!.sendMessage("You kill Mordred.")
                    DeathTask.startDeath(sirMordred, player!!)
                }

                end()
                stage = END_DIALOGUE
                morganDisapear(false)
            }
        }
    }

    private fun morganDisapear(sendMessage: Boolean) {
        val morgan = player!!.getAttribute<NPC>(GameAttributes.TEMP_ATTR_MORGAN, null)

        if (morgan != null) {
            if (sendMessage) {
                sendDialogue(player!!, "Morgan Le Faye vanishes.")
            }
            removeAttribute(player!!, GameAttributes.TEMP_ATTR_MORGAN)
        } else {
            end()
        }
    }
}
