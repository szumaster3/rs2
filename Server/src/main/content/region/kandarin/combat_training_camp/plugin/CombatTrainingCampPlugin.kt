package content.region.kandarin.combat_training_camp.plugin

import content.data.Quests
import content.region.kandarin.combat_training_camp.dialogue.TrainingCampGuardDialogueFile
import core.api.addDialogueAction
import core.api.isQuestComplete
import core.api.openDialogue
import core.api.sendDialogueLines
import core.api.sendNPCDialogueLines
import core.game.dialogue.Chathead
import core.game.global.action.DoorActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.NPCs
import shared.consts.Scenery

class CombatTrainingCampPlugin : InteractionListener {

    companion object {
        val COMBAT_AREA = intArrayOf(Scenery.GATE_2039, Scenery.GATE_2041)
        val TRAINING_CAMP_GUARDS = intArrayOf(NPCs.GUARD_345, NPCs.GUARD_346)
    }

    override fun defineListeners() {
        on(TRAINING_CAMP_GUARDS, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, TrainingCampGuardDialogueFile(node.id), node.asNpc())
            return@on true
        }

        on(COMBAT_AREA, IntType.SCENERY, "open") { player, node ->
            val gatePair = when (node.id) {
                Scenery.GATE_2039 -> Pair(Scenery.GATE_2039, Scenery.GATE_2041)
                Scenery.GATE_2041 -> Pair(Scenery.GATE_2041, Scenery.GATE_2039)
                else -> null
            }
            if (isQuestComplete(player, Quests.BIOHAZARD.questName)) {
                sendNPCDialogueLines(player, NPCs.GUARD_344, Chathead.NEUTRAL, false, "The king has granted you access to this training area.", "Make good use of it, soon all your strength will be", "needed.")
                addDialogueAction(player) { _, _ ->
                    if (gatePair != null) {
                        DoorActionHandler.autowalkFence(player, node.asScenery(), gatePair.first, gatePair.second)
                    }
                }
            } else {
                sendDialogueLines(player, "You need to complete Biohazard to get access to the Combat", "Training Camp.")
            }
            return@on true
        }
    }
}