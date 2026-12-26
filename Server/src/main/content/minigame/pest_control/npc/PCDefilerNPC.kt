package content.minigame.pest_control.npc

import content.minigame.pest_control.PestControlSession
import core.game.node.entity.Entity
import core.game.node.entity.combat.*
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.map.MapDistance
import core.game.world.map.path.ProjectileClipping
import shared.consts.NPCs

/**
 * Handles the Defiler NPCs.
 *
 * @author Emperor
 */
class PCDefilerNPC @JvmOverloads constructor(id: Int = 3762, location: Location? = null) : AbstractNPC(id, location) {
    private var session: PestControlSession? = null

    override fun init() {
        isAggressive = true
        super.init()
        definition.combatDistance = 10
        walkRadius = 64
        combatRange = 0
        properties.combatPulse.style = CombatStyle.RANGE
        session = getExtension(PestControlSession::class.java)
    }

    override fun tick() {
        super.tick()
        val currentSession = session ?: return
        if (!inCombat() && !properties.combatPulse.isAttacking) {
            properties.combatPulse.attack(currentSession.squire)
        }
    }

    override fun onImpact(entity: Entity?, state: BattleState?) {
        super.onImpact(entity, state)
        if (entity is Player && state != null) {
            session?.addZealGained(entity, maxOf(0, state.estimatedHit) + maxOf(0, state.secondaryHit))
        }
    }

    override fun getSwingHandler(swing: Boolean): CombatSwingHandler = SWING_HANDLER

    override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC = PCDefilerNPC(id, location)

    override fun getIds(): IntArray = IntArray(10) { NPCs.PEST_DEFILER_1A_3762 + it }

    companion object {
        private val SWING_HANDLER = object : RangeSwingHandler() {
            override fun canSwing(entity: Entity, victim: Entity): InteractionType {
                if (!ProjectileClipping.hasLineOfSight(entity, victim, false)) return InteractionType.NO_INTERACT
                if (victim.centerLocation.withinDistance(entity.centerLocation, 8) &&
                    isAttackable(entity, victim) != InteractionType.NO_INTERACT) {
                    if (victim.location.withinDistance(entity.location, MapDistance.RENDERING.distance / 2)) {
                        entity.walkingQueue.reset()
                    }
                    return InteractionType.STILL_INTERACT
                }
                return InteractionType.NO_INTERACT
            }
        }
    }
}
