package core.game.node.entity.combat

import content.global.skill.summoning.familiar.Familiar
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.map.zone.impl.WildernessZone
import shared.consts.NPCs

object MultiHitHandler {
    @JvmStatic
    fun getTargets(attacker: Entity, target: Entity, style: CombatStyle): Array<BattleState> =
        select(attacker, target, nearby(target.location), style, 9)

    @JvmStatic
    fun getDragon2hTargets(attacker: Entity, target: Entity): Array<BattleState> {
        val adjacent = nearby(attacker.location).filter {
            it.location.withinDistance(attacker.location, 1)
        }
        return select(attacker, target, adjacent, CombatStyle.MELEE, 14)
    }

    @JvmStatic
    fun getChinchompaTargets(attacker: Entity, target: Entity): Array<BattleState> {
        val entities = nearby(target.location)
        val candidates = entities.filter { other ->
            if (target is Player) {
                other is Player || (other is Familiar && other.owner in entities)
            } else {
                other is NPC || entities.any { it is Familiar && it.owner === other }
            }
        }
        return select(attacker, target, candidates, CombatStyle.RANGE, 9)
    }

    @JvmStatic
    fun getHalberdTargets(attacker: Entity, target: Entity): Array<BattleState> {
        val direction = Direction.getDirection(attacker.location, target.location)
        val candidates = nearby(target.location)
        val targets = ArrayList<BattleState>(3)
        targets.add(BattleState(attacker, target))
        for (side in -1..1 step 2) {
            val tile = target.location.transform(side * direction.stepY, side * direction.stepX, 0)
            val other = candidates.firstOrNull {
                it.location == tile && canHit(attacker, target, it, CombatStyle.RANGE)
            } ?: continue
            targets.add(BattleState(attacker, other))
        }
        return targets.toTypedArray()
    }

    private fun nearby(center: Location): List<Entity> =
        RegionManager.getLocalEntitys(center, 2).filter {
            it.location.withinMaxnormDistance(center, 1) &&
                it.properties.teleportLocation?.withinMaxnormDistance(center, 1) != false
        }

    private fun select(
        attacker: Entity, target: Entity, candidates: List<Entity>, style: CombatStyle, additional: Int
    ): Array<BattleState> {
        val targets = ArrayList<BattleState>(additional + 1)
        targets.add(BattleState(attacker, target))
        for (other in candidates) {
            if (!canHit(attacker, target, other, style)) continue
            targets.add(BattleState(attacker, other))
            if (targets.size == additional + 1) break
        }
        return targets.toTypedArray()
    }

    private fun canHit(attacker: Entity, target: Entity, other: Entity, style: CombatStyle): Boolean {
        if (other === attacker || other === target || !other.isActive || other.isInvisible() || DeathTask.isDead(other)) return false
        if (style == CombatStyle.MAGIC && other is Player && other.isArtificial) return false
        if (style == CombatStyle.MAGIC && other is NPC && other.id == NPCs.PEST_VOIDKNIGHT_CONTROL4_3785) return false
        if (!other.isAttackable(attacker, style, false)) return false
        val player = when (other) {
            is Familiar -> other.owner
            is Player -> other
            else -> return true
        }
        return player !== attacker && WildernessZone.instance.continueAttack(attacker, player, style, false)
    }
}
