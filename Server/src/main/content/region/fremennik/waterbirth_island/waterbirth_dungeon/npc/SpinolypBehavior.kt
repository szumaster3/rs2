package content.region.fremennik.waterbirth_island.waterbirth_dungeon.npc

import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.world.GameWorld
import shared.consts.NPCs

class SpinolypBehavior : NPCBehavior(NPCs.SPINOLYP_2894, NPCs.SPINOLYP_2896) {

    override val allowMeleeAcrossTerrain = true

    override fun afterDamageReceived(self: NPC, attacker: Entity, state: BattleState) {
        if (!self.isActive || DeathTask.isDead(self)) return
        if (self.skills.lifepoints !in 1..15 || state.totalDamage <= 0) return
        if (self.getAttribute("spinolyp:retreated", false)) return
        self.setAttribute("spinolyp:retreated", true)
        self.setAttribute("spinolyp:submerge-at", GameWorld.ticks + 2)
    }

    override fun tick(self: NPC): Boolean {
        if (!self.isActive || DeathTask.isDead(self)) return false
        val at = self.getAttribute("spinolyp:submerge-at", -1)
        if (at >= 0 && GameWorld.ticks >= at) {
            submerge(self)
            return false
        }
        return true
    }

    override fun onRespawn(self: NPC) {
        self.removeAttribute("spinolyp:retreated")
        self.removeAttribute("spinolyp:submerge-at")
    }

    companion object {
        fun submerge(self: NPC) {
            if (!self.isActive || DeathTask.isDead(self) || self.skills.lifepoints <= 0) return
            val origin = self.properties.spawnLocation ?: self.location
            val health = self.skills.lifepoints
            val retreated = self.getAttribute("spinolyp:retreated", false)
            self.clear()
            val water = NPC(NPCs.DAGANNOTH_WATER_CREATURE_1X1_INVISIBLE3_2895, origin)
            water.init()
            water.setAttribute("spinolyp:health", health)
            water.setAttribute("spinolyp:retreated", retreated)
            water.setAttribute("spinolyp:surface-at", GameWorld.ticks + 5)
        }
    }
}
