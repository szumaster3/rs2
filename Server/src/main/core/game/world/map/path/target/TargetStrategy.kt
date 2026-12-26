package core.game.world.map.path.target

import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.item.GroundItem
import core.game.node.scenery.Scenery
import core.game.world.map.RegionManager
import core.game.world.map.path.ClipMaskSupplier
import core.game.world.map.path.RegionClipping
import org.rsmod.game.pathfinder.reach.ReachStrategy

/**
 * Geometry shared by route planning, direct pursuit and interaction checks.
 */
internal class TargetStrategy private constructor(
    val width: Int, val height: Int, val shape: Int, val rotation: Int = 0, val access: Int = 0
) {
    fun reached(
        source: ClipMaskSupplier, x: Int, y: Int, plane: Int, destX: Int, destY: Int, size: Int
    ): Boolean {
        if (shape == ENTITY && width < 1) return false
        val span = size + 2
        if (destX > x + size || destY > y + size ||
            destX + maxOf(width, height, 1) < x || destY + maxOf(width, height, 1) < y) return false
        return RegionClipping.query(source, plane, x - 1, y - 1, span, span) { map, z, bx, by ->
            ReachStrategy.reached(map.flags, z, x - bx, y - by, destX - bx, destY - by,
                width, height, size, rotation, shape, access)
        }
    }

    companion object {
        private const val ENTITY = -2
        private const val TILE = -1
        private const val RECTANGLE = 10
        val tile = TargetStrategy(0, 0, TILE)

        private fun rectangular(type: Int) = type == 10 || type == 11 || type == 22

        fun usesSceneryShape(node: Scenery): Boolean = node.type in 6..8 || rectangular(node.type)

        fun forNode(node: Node, exclusiveEntity: Boolean = true): TargetStrategy = when (node) {
            is Entity -> TargetStrategy(node.size(), node.size(), if (exclusiveEntity) ENTITY else RECTANGLE)
            is Scenery -> if (rectangular(node.type)) {
                TargetStrategy(
                    node.sizeX, node.sizeY, RECTANGLE,
                    access = rotateAccessMask(node.rotation, node.definition.walkingFlag)
                )
            } else TargetStrategy(0, 0, node.type, node.rotation)
            is GroundItem -> if (RegionManager.isTeleportPermitted(node.location)) tile
                else TargetStrategy(1, 1, RECTANGLE)
            else -> tile
        }

        /**
         * Existing coordinate-based callers encode scenery shapes as shape + 1.
         */
        fun fromParameters(width: Int, height: Int, rotation: Int, type: Int, access: Int): TargetStrategy {
            val shape = when {
                type == -1 -> ENTITY
                type != 0 -> type - 1
                width > 0 && height > 0 -> RECTANGLE
                else -> TILE
            }
            return TargetStrategy(width, height, shape, rotation, access)
        }
    }
}

// Scenery access uses four clockwise bits, starting with north.
internal fun rotateAccessMask(rotation: Int, mask: Int): Int {
    val turns = rotation and 3
    val sides = mask and 15
    return ((sides shl turns) or (sides ushr (4 - turns))) and 15
}
