package content.region.kandarin.camelot.quest.merlins_crystal.dialogue

import content.data.Quests

import content.data.GameAttributes
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.interaction.QueueStrength
import core.game.node.entity.npc.NPC
import core.game.world.map.Location
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Merlin dialogue.
 *
 * # Relations
 * - [Merlin Crystal][content.region.kandarin.camelot.quest.merlins_crystal.MerlinCrystal]
 */
class MerlinDialogueFile(val forced: Boolean) : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.MERLIN_249)

        when (stage) {
            0 -> {
                if (forced && getQuestStage(player!!, Quests.MERLINS_CRYSTAL.questName) == 50) {
                    setQuestStage(player!!, Quests.MERLINS_CRYSTAL.questName, 60)
                    spawnMerlin()
                    npcl(Chathead.HAPPY, "Thank you! Thank you! Thank you!")
                    stage++
                } else {
                    npcl(Chathead.NEUTRAL, "Excuse me for rushing off like this, but I must get back to my workroom.").also { stage = END_DIALOGUE }
                }
            }

            1 -> {
                npcl(Chathead.HAPPY, "It's not fun being trapped in a giant crystal!")
                stage++
            }

            2 -> {
                npcl(Chathead.HAPPY, "Go speak to King Arthur, I'm sure he'll reward you!")
                stage++
            }

            3 -> {
                sendDialogue(player!!, "You have set Merlin free. Now talk to King Arthur.")
                stage++
            }

            4 -> {
                val merlin = player!!.getAttribute<NPC>(GameAttributes.TEMP_ATTR_MERLIN, null)
                merlin?.clear()

                end()
                stage = END_DIALOGUE
            }
        }
    }

    private fun spawnMerlin() {
        val merlin = NPC.create(NPCs.MERLIN_249, Location.create(2768, 3493, 2))
        merlin.moveStep()
        merlin.init()
        setAttribute(player!!, GameAttributes.TEMP_ATTR_MERLIN, merlin)

        queueScript(merlin, 100, QueueStrength.SOFT) { _ ->

            if (merlin != null && merlin.isActive) {
                merlin.clear()
            }

            removeAttribute(player!!, GameAttributes.TEMP_ATTR_MERLIN)
            return@queueScript stopExecuting(merlin)
        }
    }

}
