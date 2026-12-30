package content.global.activity.tzhaar_fight_cave

import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import shared.consts.NPCs

/**
 * Prevents Fight Cave NPCs from stacking with other Fight Cave NPCs in multiway combat.
 */
class FightCaveBehavior : NPCBehavior(*IntArray(13) { NPCs.TZ_KIH_2734 + it }) {
    override fun blocksStacking(self: NPC, mover: Entity): Boolean =
        self is TzhaarFightCaveNPC && mover is TzhaarFightCaveNPC
}
