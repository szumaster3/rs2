package content.global.skill.thieving.stall

import core.api.lockInteractions
import core.api.sendDialogue
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.scenery.Scenery

/**
 * Handles stealing from stalls.
 *
 * @author 'Vexia
 */
class StallListener : InteractionListener {
    override fun defineListeners() {
        on(IntType.SCENERY, "steal-from", "steal from", "steal") { player, node ->
            val scenery = node as? Scenery ?: return@on true
            val stall = Stall.forId(scenery.id) ?: return@on true
            Stall.handleSteal(player, scenery, stall)
            lockInteractions(player, 6)
            return@on true
        }

        on(shared.consts.Scenery.CLOTHES_STALL_6165, IntType.SCENERY, "steal-from") { player, _ ->
            sendDialogue(player, "You don't really see anything you'd want to steal from this stall.")
            return@on true
        }
    }
}
