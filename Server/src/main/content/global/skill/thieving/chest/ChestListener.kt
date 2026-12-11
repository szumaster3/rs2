package content.global.skill.thieving.chest

import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.scenery.Scenery

/**
 * Handles opening chests and searching them for traps.
 *
 * @author 'Vexia
 */
class ChestListener : InteractionListener {
    override fun defineListeners() {
        on(Chests.OBJECT_IDS, IntType.SCENERY, "open") { player, node ->
            Chests.forId(node.id)?.open(player, node as Scenery)
            return@on true
        }

        on(Chests.OBJECT_IDS, IntType.SCENERY, "search for traps") { player, node ->
            Chests.forId(node.id)?.searchTraps(player, node as Scenery)
            return@on true
        }
    }
}
