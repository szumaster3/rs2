package content.global.activity.jobs

import content.global.activity.jobs.impl.Employers
import core.api.openDialogue
import core.api.sendNPCDialogue
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.npc.NPC

/**
 * Handles the read option of the Task List item.
 * @author Ceikry, vddCore
 */
class WorkForInteractionListener : InteractionListener {
    override fun defineListeners() {
        on(
            Employers.values().map { employer -> employer.npcId }.toIntArray(),
            IntType.NPC,
            "work-for",
        ) { player, node ->
            val playerJobManager = JobManager.getInstance(player)
            if (playerJobManager.employer?.npcId == node.id) {
                if (playerJobManager.jobAmount == 0) {
                    playerJobManager.rewardPlayer(node.id)
                    sendNPCDialogue(
                        player,
                        node.id,
                        "There you go, thanks for your help. You're quite a skilled worker!",
                    )
                } else {
                    openDialogue(player, CheckJobDialogue(), node as NPC)
                }

                return@on true
            }

            openDialogue(player, StartJobDialogueFile(), node as NPC)
            return@on true
        }
    }
}
