package content.region.wilderness.npc.revenants

import content.data.GameAttributes
import core.api.*
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.MultiSwingHandler
import core.game.node.entity.combat.equipment.SwitchAttack
import core.game.node.entity.impl.Projectile
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.prayer.PrayerType
import core.game.world.map.zone.impl.WildernessZone
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import shared.consts.Sounds

/**
 * @author Vexia
 */
class RevenantCombatHandler(meleeAnimation: Animation?, magicAnimation: Animation?, rangeAnimation: Animation?) :
    MultiSwingHandler(
        true,
        SwitchAttack(CombatStyle.MELEE.swingHandler, meleeAnimation),
        SwitchAttack(CombatStyle.RANGE.swingHandler, rangeAnimation, createProjectile(RANGE_Graphics)),
        SwitchAttack(CombatStyle.MAGIC.swingHandler, magicAnimation, createProjectile(MAGIC_Graphics)),
    ) {

    override fun visualizeImpact(entity: Entity?, victim: Entity?, state: BattleState?) {
        if (victim is Player) {
            val attack = current
            if (attack.style == CombatStyle.RANGE) {
                playGlobalAudio(victim.getLocation(), 4061, 0, 1, 10)
            }
        }
        super.visualizeImpact(entity, victim, state)
    }

    override fun impact(entity: Entity?, victim: Entity?, state: BattleState?) {
        if (victim is Player) {
            val attack = current
            if (attack.style == CombatStyle.RANGE && !hasTimerActive(victim, "frozen") && !hasTimerActive(victim, "frozen:immunity")) {
                registerTimer(victim, spawnTimer("frozen", 16, true))
                sendMessage((victim as Player?)!!, "The icy darts freeze your muscles!")
                playGlobalAudio(victim.getLocation(), 4059, 0, 1, 10)
            } else if (attack.style == CombatStyle.MAGIC) {
                var ticks = 500
                if (victim.asPlayer().prayer[PrayerType.PROTECT_FROM_MAGIC]) {
                    ticks /= 2
                }
                if (hasTimerActive(victim, GameAttributes.TELEBLOCK_TIMER)) {
                    playGlobalAudio(victim.getLocation(), 4064, 0, 1, 10)
                } else {
                    setAttribute(victim,GameAttributes.REVENANT_TELEBLOCK,true)
                    registerTimer(victim, spawnTimer(GameAttributes.TELEBLOCK_TIMER, ticks))
                }
            }
        }
        if (entity?.id == 6998) {
            applyPoison(victim!!, entity, 40)
        } else if (WildernessZone.getWilderness(entity!!) >= 50) {
            applyPoison(victim!!, entity, 30)
        }

        super.impact(entity, victim, state)
    }

    override fun visualize(entity: Entity, victim: Entity?, state: BattleState?) {
        super.visualize(entity, victim, state)
        if (victim!!.isPlayer) {
            val attack = current
            if (attack.style == CombatStyle.MAGIC) {
                playGlobalAudio(entity.location, Sounds.TPBLOCK_CAST_202, 0, 1, 10)
            } else if (attack.style == CombatStyle.RANGE) {
                playGlobalAudio(entity.location, 4062, 0, 1, 10)
            }
        }
    }

    companion object {
        private val MAGIC_Graphics: Graphics = Graphics.create(shared.consts.Graphics.WILDERNESS_MAGIC_ATTACK_PROJ_1276)
        private val RANGE_Graphics: Graphics = Graphics.create(shared.consts.Graphics.WILDERNESS_REWORK_FROZEN_PROJECTILE_1278)

        fun createProjectile(graphics: Graphics): Projectile =
            Projectile.create(null, null, graphics.id, 48, 36, 34, 20)
    }
}
