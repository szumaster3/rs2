package content.minigame.barrows

import core.api.getWorldTicks
import core.game.node.entity.Entity
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.agg.AggressiveBehavior
import core.game.node.entity.npc.agg.AggressiveHandler
import core.game.node.entity.player.Player

/**
 * Handles the aggression, ownership and removal of Barrows NPCs.
 */
internal object BarrowsNPCHandler {
    private const val LIFETIME     = 500
    private const val MAX_DISTANCE = 15

    fun owner(npc: NPC): Player? = npc.getAttribute<Player>(BarrowsEncounters.OWNER)

    fun configure(npc: NPC) {
        val owner = owner(npc) ?: return
        npc.isAggressive = true
        npc.aggressiveHandler = AggressiveHandler(npc, object : AggressiveBehavior() {
            override fun canSelectTarget(entity: Entity?, target: Entity): Boolean {
                return target === owner && target.isActive && !DeathTask.isDead(target) &&
                    (target.properties.isMultiZone || !target.inCombat())
            }
        })
        npc.isRespawn = false
        npc.combatRange = 0
        npc.setAttribute("barrow:expires", getWorldTicks() + LIFETIME)
        npc.properties.combatPulse.attack(owner)
    }

    fun tick(npc: NPC): Boolean {
        val owner = owner(npc) ?: return true
        if (DeathTask.isDead(npc)) return false
        if (!owner.isActive || DeathTask.isDead(owner) || owner.location.z != npc.location.z ||
            owner.location.getDistance(npc.location) >= MAX_DISTANCE ||
            getWorldTicks() >= npc.getAttribute("barrow:expires", Int.MAX_VALUE)) {
            npc.clear()
            return false
        }
        if (!npc.properties.combatPulse.isAttacking) npc.properties.combatPulse.attack(owner)
        return true
    }
}
