package content.region.kandarin.seers_village.quest.elemental_workshop_2.plugin

import content.region.kandarin.seers_village.quest.elemental_workshop_2.plugin.EW2Plugin.Companion.jigCartStates
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.world.map.path.ClipMaskSupplier
import core.game.world.map.path.CollisionStrategyProvider

/**
 * Jig cart in Elemental Workshop II
 */
class JigCartNPCBehavior : NPCBehavior(*jigCartStates) {
    override fun getClippingSupplier(self: NPC): ClipMaskSupplier =
        CollisionStrategyProvider.unclipped
}
