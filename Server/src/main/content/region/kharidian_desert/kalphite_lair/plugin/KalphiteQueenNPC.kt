package content.region.kharidian_desert.kalphite_lair.plugin

import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.CombatSwingHandler
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.combat.InteractionType
import core.game.node.entity.combat.equipment.ArmourSet
import core.game.node.entity.impl.Animator.Priority
import core.game.node.entity.impl.Projectile
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.plugin.Initializable
import core.tools.RandomFunction
import shared.consts.Animations
import shared.consts.NPCs
import kotlin.math.ceil

/**
 * The Kalphite queen handler.
 * @author Emperor
 */
@Initializable
class KalphiteQueenNPC : AbstractNPC {
    private val combatHandler: CombatSwingHandler = KQCombatSwingHandler()

    constructor() : this(GROUND_QUEEN_1158, DEFAULT_SPAWN)

    constructor(id: Int, spawn: Location) : super(id, spawn) {
        setAggressive(true)
    }

    override fun getSwingHandler(swing: Boolean): CombatSwingHandler = combatHandler

    override fun hasProtectionPrayer(style: CombatStyle): Boolean =
        if (id == GROUND_QUEEN_1158) style == CombatStyle.MAGIC || style == CombatStyle.RANGE
        else style == CombatStyle.MELEE

    override fun init() {
        super.init()
        setRespawn(true)
        configureBossData()
    }

    override fun finalizeDeath(killer: Entity) {
        if (id == NPCs.KALPHITE_FLYINGQUEEN_1160) {
            removeAttribute("disable:drop")
            super.finalizeDeath(killer)
            reTransform()
            return
        }

        // The first death ends a phase, not the encounter. Do not award an NPC kill.
        timers.onEntityDeath()
        removeAttribute("combat-time")
        removeAttribute("disable:drop")
        properties.combatPulse.stop()
        impactHandler.impactQueue.clear()
        walkingQueue.reset()
        face(null)
        setRespawnTick(-1)
        transform(NPCs.KALPHITE_FLYINGQUEEN_1160)
        fullRestore()
        skills.rechargePrayerPoints()
        properties.teleportLocation = null
        animator.setPriority(Priority.LOW)
        visualize(TRANSFORM_ANIM, Graphics.create(shared.consts.Graphics.KALPHITE_UPDATE_FLYING_QUEEN_EMERGE_SPOTANIM_1055))
        locks.lockMovement(10)
        lock(TRANSFORM_ANIM.duration + 1)
    }

    override fun sendImpact(state: BattleState) {
        super.sendImpact(state)
        if (state.estimatedHit > 31) {
            state.estimatedHit = RandomFunction.random(1, 12)
        }
    }

    override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC = KalphiteQueenNPC(id, location)

    override fun getIds(): IntArray = intArrayOf(GROUND_QUEEN_1158, NPCs.KALPHITE_FLYINGQUEEN_1160)

    /**
     * @author Emperor
     */
    internal class KQCombatSwingHandler : CombatSwingHandler(CombatStyle.RANGE) {
        private var style = CombatStyle.RANGE

        override fun canSwing(entity: Entity, victim: Entity): InteractionType? =
            (type ?: CombatStyle.RANGE).swingHandler.canSwing(entity, victim)

        private fun validTarget(entity: Entity, victim: Entity, attackStyle: CombatStyle): Boolean =
            entity.isActive && victim.isActive && !DeathTask.isDead(entity) &&
                victim.location.withinDistance(entity.location) && victim.isAttackable(entity, attackStyle, false)

        private fun getRangeTargets(entity: Entity, victim: Entity, state: BattleState): Array<BattleState> {
            val distance = (entity.centerLocation.getDistance(victim.location).toInt() - 1).coerceAtLeast(0)
            val targets = mutableListOf(state)
            for (target in RegionManager.getLocalPlayers(victim, distance)) {
                if (target !== victim && validTarget(entity, target, CombatStyle.RANGE)) {
                    targets.add(BattleState(entity, target))
                }
            }
            return targets.toTypedArray()
        }

        override fun swing(entity: Entity?, victim: Entity?, state: BattleState?): Int {
            entity ?: return -1
            victim ?: return -1
            state ?: return -1
            style = type ?: CombatStyle.RANGE
            type = if (RandomFunction.random(2) == 0) CombatStyle.RANGE else CombatStyle.MAGIC
            var ticks = 1
            if (CombatStyle.MELEE.swingHandler.canSwing(entity, victim) != InteractionType.NO_INTERACT && RandomFunction.random(10) < 4) {
                style = CombatStyle.MELEE
            } else {
                ticks += ceil(entity.location.getDistance(victim.location) * if (style == CombatStyle.MAGIC) 0.5 else 0.3).toInt()
            }
            state.style = style
            if (style == CombatStyle.MAGIC) return ticks

            val targets = if (style == CombatStyle.RANGE) getRangeTargets(entity, victim, state) else arrayOf(state)
            if (style == CombatStyle.RANGE) state.targets = targets
            var max = calculateHit(entity, victim, 1.0)
            if (max > 31) max = RandomFunction.random(5, 28)
            for (target in targets) {
                target.style = style
                target.maximumHit = max
                target.estimatedHit = if (style.swingHandler.isAccurateImpact(entity, target.victim, style)) RandomFunction.random(max) else 0
            }
            return ticks
        }

        override fun visualize(entity: Entity, victim: Entity?, state: BattleState?) {
            victim ?: return
            state ?: return
            val secondForm = entity.id == NPCs.KALPHITE_FLYINGQUEEN_1160
            when (state.style) {
                CombatStyle.MELEE -> entity.animate(if (secondForm) MELEE_ATTACK_2 else MELEE_ATTACK_1)
                CombatStyle.RANGE -> {
                    for (target in state.targets.orEmpty()) {
                        Projectile.ranged(entity, target.victim, if (secondForm) RANGE_PROJECTILE_289 else RANGE_PROJECTILE_288, 41, 36, 50, 15).send()
                    }
                    entity.animate(if (secondForm) RANGE_ATTACK_2 else RANGE_ATTACK_1)
                }
                CombatStyle.MAGIC -> {
                    Projectile.magic(entity, victim, MAGIC_PROJECTILE_280, 41, 36, 50, 15).send()
                    entity.visualize(if (secondForm) RANGE_ATTACK_2 else RANGE_ATTACK_1, if (secondForm) MAGIC_GFX_2 else MAGIC_GFX_1)
                }
                else -> Unit
            }
        }

        override fun visualizeImpact(entity: Entity?, victim: Entity?, state: BattleState?) {
            entity ?: return
            victim ?: return
            state ?: return
            val attackStyle = state.style ?: return
            when (attackStyle) {
                CombatStyle.MAGIC -> victim.graphics(MAGIC_END_GFX)
                CombatStyle.RANGE -> for (target in state.targets.orEmpty()) {
                    if (validTarget(entity, target.victim, attackStyle)) {
                        attackStyle.swingHandler.visualizeImpact(entity, target.victim, target)
                    }
                }
                else -> attackStyle.swingHandler.visualizeImpact(entity, victim, state)
            }
        }

        override fun adjustBattleState(entity: Entity, victim: Entity, state: BattleState) {
            // Magic chain damage is resolved at impact, including current protection prayers.
            if (state.style != CombatStyle.MAGIC) {
                state.style.swingHandler.adjustBattleState(entity, victim, state)
            }
        }

        override fun calculateAccuracy(entity: Entity?): Int = style.swingHandler.calculateAccuracy(entity)

        override fun calculateDefence(victim: Entity?, attacker: Entity?): Int = style.swingHandler.calculateDefence(victim, attacker)

        override fun calculateHit(entity: Entity?, victim: Entity?, modifier: Double): Int = style.swingHandler.calculateHit(entity, victim, modifier)

        override fun impact(entity: Entity?, victim: Entity?, state: BattleState?) {
            entity ?: return
            victim ?: return
            state ?: return
            val attackStyle = state.style ?: return
            if (attackStyle == CombatStyle.RANGE) {
                val targets = state.targets ?: arrayOf(state)
                // The combat pulse calls onImpact for the primary state after this method.
                state.targets = null
                for (target in targets) {
                    if (!validTarget(entity, target.victim, attackStyle)) {
                        target.neutralizeHits()
                        continue
                    }
                    attackStyle.swingHandler.impact(entity, target.victim, target)
                    if (target !== state) attackStyle.swingHandler.onImpact(entity, target.victim, target)
                }
                return
            }
            if (attackStyle == CombatStyle.MAGIC) {
                if (!validTarget(entity, victim, attackStyle)) return
                val targets = entity.viewport.currentPlane?.players.orEmpty()
                    .filter { it !== victim && validTarget(entity, it, attackStyle) }
                applyMagicImpact(entity, victim, state)
                chainMagic(entity, entity.id, victim, targets, 0)
                return
            }
            attackStyle.swingHandler.impact(entity, victim, state)
        }

        private fun applyMagicImpact(entity: Entity, victim: Entity, state: BattleState) {
            val handler = CombatStyle.MAGIC.swingHandler
            state.style = CombatStyle.MAGIC
            state.maximumHit = 31
            state.estimatedHit = if (handler.isAccurateImpact(entity, victim)) RandomFunction.random(32) else 0
            handler.adjustBattleState(entity, victim, state)
            handler.impact(entity, victim, state)
        }

        private fun chainMagic(entity: Entity, form: Int, last: Entity, targets: List<Player>, index: Int) {
            if (entity.id != form || !entity.isActive || DeathTask.isDead(entity)) return
            var next = index
            while (next < targets.size && !validTarget(entity, targets[next], CombatStyle.MAGIC)) next++
            if (next == targets.size) return
            val target = targets[next]
            val following = next + 1
            target.graphics(MAGIC_END_GFX)
            val source = if (last.isActive && last.location.z == target.location.z) last else entity
            Projectile.create(source, target, MAGIC_PROJECTILE_280, 41, 36, 0, 30, 15, 11).send()
            GameWorld.Pulser.submit(object : Pulse(1, entity) {
                override fun pulse(): Boolean {
                    if (entity.id != form || !entity.isActive || DeathTask.isDead(entity)) return true
                    if (validTarget(entity, target, CombatStyle.MAGIC)) {
                        val state = BattleState(entity, target)
                        applyMagicImpact(entity, target, state)
                        CombatStyle.MAGIC.swingHandler.onImpact(entity, target, state)
                        chainMagic(entity, form, target, targets, following)
                    } else {
                        chainMagic(entity, form, last, targets, following)
                    }
                    return true
                }
            })
        }

        override fun getArmourSet(e: Entity?): ArmourSet? = style.swingHandler.getArmourSet(e)

        override fun getSetMultiplier(e: Entity?, skillId: Int): Double = style.swingHandler.getSetMultiplier(e, skillId)

        companion object {
            private val MELEE_ATTACK_1 = Animation(Animations.KALPHITE_UPDATE_QUEEN_JAWS_ATTACK_6241, Priority.HIGH)
            private val RANGE_ATTACK_1 = Animation(Animations.KALPHITE_UPDATE_QUEEN_RANGED_ATTACK_6240, Priority.HIGH)
            private val MAGIC_GFX_1 = Graphics.create(shared.consts.Graphics.KALPHITE_GLOW_278)
            private val MELEE_ATTACK_2 = Animation(Animations.KALPHITE_UPDATE_FLYING_QUEEN_STINGER_ATTACK_6235, Priority.HIGH)
            private val RANGE_ATTACK_2 = Animation(Animations.KALPHITE_UPDATE_FLYING_QUEEN_RANGED_ATTACK_6234, Priority.HIGH)
            private val MAGIC_GFX_2 = Graphics.create(shared.consts.Graphics.KALPHITE_QUEEN_GLOW_279)
            private val MAGIC_END_GFX = Graphics.create(shared.consts.Graphics.EYEGLO_LIGHTNING_STRIKE_1_281)
            private const val MAGIC_PROJECTILE_280 = 280
            private const val RANGE_PROJECTILE_288 = 288
            private const val RANGE_PROJECTILE_289 = 289
        }
    }

    companion object {
        private const val GROUND_QUEEN_1158 = 1158
        private val DEFAULT_SPAWN = Location.create(3222, 3217, 0)
        private val TRANSFORM_ANIM = Animation(Animations.KALPHITE_UPDATE_FLYING_QUEEN_EMERGING_6270, Priority.HIGH)
    }
}
