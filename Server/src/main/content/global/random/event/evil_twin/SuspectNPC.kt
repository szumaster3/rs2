package content.global.random.event.evil_twin

import core.api.toIntArray
import core.game.node.entity.Entity
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * Represents the Suspect NPC for Evil twin random event.
 * @author szu
 */
@Initializable
class SuspectNPC(id: Int = 0, location: Location? = null) : AbstractNPC(id, location) {
    override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC = SuspectNPC(id, location)
    override fun getIds(): IntArray = SUSPECT_IDS
    companion object { val SUSPECT_IDS = (NPCs.SUSPECT_3852..NPCs.SUSPECT_3891).toIntArray() }
}


/**
 * Defines the suspect's multiway stacking restriction.
 */
class SuspectBehavior : NPCBehavior(*SuspectNPC.SUSPECT_IDS) {
    override fun blocksStacking(self: NPC, mover: Entity): Boolean = self is SuspectNPC
}
