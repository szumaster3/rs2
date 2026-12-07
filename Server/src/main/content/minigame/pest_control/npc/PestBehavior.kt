package content.minigame.pest_control.npc

import content.minigame.pest_control.PCPortalNPC
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import shared.consts.NPCs

/**
 * Defines the multiway stacking restrictions for Pest Control portals and pests.
 * Portals block all movers; the listed pests only block other NPCs.
 */
class PestBehavior : NPCBehavior(
    *IntArray(45) { NPCs.PEST_SPLATTER_1_3727 + it },
    *IntArray(16) { NPCs.PEST_PORTAL_1_ACTIVE_6142 + it },
) {
    override fun blocksStacking(self: NPC, mover: Entity): Boolean = when (self) {
        is PCPortalNPC -> true
        is PCShifterNPC, is PCTorcherNPC, is PCSplatterNPC,
        is PCDefilerNPC, is PCSpinnerNPC, is PCRavagerNPC -> mover is NPC
        else -> false
    }
}
