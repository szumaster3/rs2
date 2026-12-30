package content.region.misthalin.lumbridge.guthix_temple

import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior

/**
 * Prevents Tormented Demons from stacking with one another in multiway combat.
 */
class TormentedDemonBehavior : NPCBehavior(*IntArray(18) { 8349 + it }) {
    override fun blocksStacking(self: NPC, mover: Entity): Boolean =
        self is TormentedDemonNPC && mover is TormentedDemonNPC
}
