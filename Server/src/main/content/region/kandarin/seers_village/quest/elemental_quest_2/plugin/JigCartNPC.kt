package content.region.kandarin.seers_village.quest.elemental_quest_2.plugin

import content.region.kandarin.seers_village.quest.elemental_quest_2.plugin.EW2Plugin.Companion.jigCartStates
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.world.map.path.ClipMaskSupplier

/**
 * Jig cart in Elemental Workshop II
 */
class JigCartNPCBehavior : NPCBehavior(*jigCartStates) {
    override fun getClippingSupplier (self: NPC) : ClipMaskSupplier {
        return CartClipper
    }
}

object CartClipper : ClipMaskSupplier {
    override fun getClippingFlag (z: Int, x: Int, y: Int) : Int {
        return 0
    }
}