package content.global.activity.phoenix_lair

import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.CombatSwingHandler
import core.game.node.entity.combat.InteractionType
import core.game.node.entity.impl.Projectile
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.world.GameWorld
import core.game.system.task.Pulse
import core.game.world.map.path.ProjectileClipping
import core.game.world.update.flag.context.Animation
import core.tools.RandomFunction
import shared.consts.Animations

class PhoenixSwingHandler : CombatSwingHandler(CombatStyle.MAGIC) {

    private var dust: BattleState? = null
    private var nextSpecial = 0

    companion object {
        private val MAGIC_ATTACK = Animation(Animations.PHOENIX_PHOENIX_BOSS_ATTACK_11076)
        private val DUST_ATTACK  = Animation(Animations.PHOENIX_PHOENIX_FAMILIAR_ATTACK_11093)

        private const val MAX_HIT = 25
        private const val SPECIAL_CHANCE = 20
        private const val SPECIAL_COOLDOWN = 30
        private const val MAGIC_RANGE = 10

        private const val DUST = "phoenix:dust"
        private const val DURATION = 8

        fun applyDust(player: Player) {
            val levels = listOf(Skills.ATTACK, Skills.MAGIC, Skills.RANGE).associateWith { skill ->
                val base = player.skills.getStaticLevel(skill)
                val level = if (skill == Skills.ATTACK) base else base / 2
                player.skills.setLevel(skill, level)
                level
            }
            player.setAttribute(DUST, levels)
            player.sendMessage("The Phoenix covers you in dust, weakening your combat skills.")
            GameWorld.Pulser.submit(object : Pulse(DURATION) {
                override fun pulse(): Boolean {
                    if (player.getAttribute<Any>(DUST) === levels) restore(player)
                    return true
                }
            })
        }

        fun restore(player: Player) {
            val levels = player.getAttribute<Map<Int, Int>>(DUST) ?: return
            player.removeAttribute(DUST)
            for ((skill, drained) in levels) {
                val base = player.skills.getStaticLevel(skill)
                if (player.skills.getLevel(skill) in drained until base) player.skills.setLevel(skill, base)
            }
        }
    }

    override fun canSwing(entity: Entity, victim: Entity): InteractionType? {
        if (!ProjectileClipping.hasLineOfSight(entity, victim, false)) {
            return InteractionType.NO_INTERACT
        }

        return if (
            victim.centerLocation.withinMaxnormDistance(
                entity.centerLocation,
                getCombatDistance(entity, victim, MAGIC_RANGE)
            )
        ) InteractionType.STILL_INTERACT else InteractionType.NO_INTERACT
    }

    override fun swing(entity: Entity?, victim: Entity?, state: BattleState?): Int {
        if (entity !is NPC || victim == null || state == null) return 0

        state.style = CombatStyle.MAGIC

        val currentTick = GameWorld.ticks

        val useSpecial =
            currentTick >= nextSpecial &&
                    RandomFunction.random(100) < SPECIAL_CHANCE

        if (useSpecial) {
            nextSpecial = currentTick + SPECIAL_COOLDOWN
            dust = state

            state.estimatedHit = 0
            return 4
        }


        if (!isAccurateImpact(entity, victim)) {
            state.estimatedHit = 0
            return 3
        }

        val hit = RandomFunction.random(MAX_HIT + 1)
        state.maximumHit = MAX_HIT
        state.estimatedHit = hit
        return 3
    }

    override fun visualize(entity: Entity, victim: Entity?, state: BattleState?) {
        if (state != null && state === dust) {
            entity.animate(DUST_ATTACK)
            return
        }

        entity.animate(MAGIC_ATTACK)
        if (victim != null) {
            Projectile.magic(entity, victim, 1976, 42, 36, 45, 5).send()
        }
    }

    override fun impact(entity: Entity?, victim: Entity?, state: BattleState?) {
        if (entity == null || victim == null || state == null) return
        if (state === dust) {
            dust = null
            if (victim is Player && entity is NPC && entity.canAttack(victim)) applyDust(victim)
        } else {
            CombatStyle.MAGIC.swingHandler.impact(entity, victim, state)
        }
    }

    override fun visualizeImpact(entity: Entity?, victim: Entity?, state: BattleState?) {
        if (victim != null && state?.estimatedHit ?: 0 > 0) {
            victim.animate(victim.properties.defenceAnimation)
        }
    }

    override fun calculateAccuracy(entity: Entity?) = CombatStyle.MAGIC.swingHandler.calculateAccuracy(entity)

    override fun calculateDefence(victim: Entity?, attacker: Entity?) = CombatStyle.MAGIC.swingHandler.calculateDefence(victim, attacker)

    override fun calculateHit(entity: Entity?, victim: Entity?, modifier: Double) = MAX_HIT

    override fun getSetMultiplier(e: Entity?, skillId: Int) = CombatStyle.MAGIC.swingHandler.getSetMultiplier(e, skillId)
}
