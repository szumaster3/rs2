package core.game.interaction

import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.item.GroundItem
import core.game.node.scenery.Scenery
import core.game.world.map.RegionManager
import core.game.world.map.path.Pathfinder
import core.game.world.map.path.reach.ObjectAccessFlag
import core.game.world.map.path.clip.LineOfSight
import core.game.world.map.path.reach.DefaultInteractionStrategy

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
        return LineOfSight.hasLineOfSightWithin(source, target, width.coerceAtLeast(1), height.coerceAtLeast(1), range)
    }

    fun operable(source: Entity, target: Node): Boolean {
        if (!target.isActive) return false
        val from = source.location ?: return false
        val to = target.location ?: return false
        if (from.z != to.z || source.size() < 1) return false
        if (source === target) return true
        val flags = Pathfinder.clippingSupplier(source)
        var width = 0
        var height = 0
        var shape = -1
        var rotation = 0
        var access = 0
        when (target) {
            is Entity -> {
                width = target.size()
                height = width
                if (width < 1) return false
                shape = -2
            }
            is Scenery -> {
                shape = target.type
                if (shape == 10 || shape == 11 || shape == 22) {
                    width = target.sizeX
                    height = target.sizeY
                    access = ObjectAccessFlag.rotate(target.definition.walkingFlag, target.rotation)
                    shape = 10
                } else rotation = target.rotation
            }
            is GroundItem -> if (!RegionManager.isTeleportPermitted(to)) {
                width = 1
                height = 1
                shape = 10
            }
        }
        return DefaultInteractionStrategy.reached(flags, from.x, from.y, from.z, to.x, to.y,
            width, height, source.size(), rotation, shape, access)
    }
}
