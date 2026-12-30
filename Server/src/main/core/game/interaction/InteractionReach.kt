package core.game.interaction

import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.scenery.Scenery
import core.game.world.map.path.CollisionStrategyProvider
import core.game.world.map.path.ProjectileClipping
import core.game.world.map.path.target.TargetStrategy

/**
 * Resolves approach visibility and operable reach against live collision and target geometry.
 *
 * Reference (OSRS): [Entity Interactions](https://osrs-docs.com/docs/mechanics/entity-interactions/).
 */
internal object InteractionReach {
    fun approachable(source: Entity, target: Node, range: Int): Boolean {
        if (range == -1) return operable(source, target)
        if (range !in 0..10 || !target.isActive) return false
        val width = if (target is Scenery) target.sizeX else target.size()
        val height = if (target is Scenery) target.sizeY else target.size()
        return ProjectileClipping.hasLineOfSightWithin(source, target, width.coerceAtLeast(1), height.coerceAtLeast(1), range)
    }

    fun operable(source: Entity, target: Node): Boolean {
        if (!target.isActive) return false
        val from = source.location ?: return false
        val to = target.location ?: return false
        if (from.z != to.z || source.size() < 1) return false
        if (source === target) return true
        val flags = CollisionStrategyProvider.source(source)
        return TargetStrategy.forNode(target).reached(flags, from.x, from.y, from.z, to.x, to.y, source.size())
    }
}
