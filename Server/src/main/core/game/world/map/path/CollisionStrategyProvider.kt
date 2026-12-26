package core.game.world.map.path

import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.world.map.RegionManager
import org.rsmod.game.pathfinder.collision.CollisionStrategies
import org.rsmod.game.pathfinder.collision.CollisionStrategy
import org.rsmod.game.pathfinder.flag.CollisionFlag

/**
 * Selects the same movement rules for route planning and queued steps.
 */
internal object CollisionStrategyProvider {
    private const val MOVEMENT_BITS = 0x1ff
    private const val TERRAIN = CollisionFlag.FLOOR or CollisionFlag.FLOOR_DECORATION

    fun source(mover: Entity): ClipMaskSupplier =
        if (mover is NPC) mover.behavior?.getClippingSupplier(mover) ?: WorldClipMaskSupplier
        else WorldClipMaskSupplier

    fun movement(source: ClipMaskSupplier, smart: Boolean): CollisionStrategy {
        val base = (source as? Detour)?.base ?: source
        return when {
            base === WorldClipMaskSupplier && smart -> WorldRoute
            base === Impling -> Impling
            else -> CollisionStrategies.Normal
        }
    }

    /**
     * Temporary occupants must not replace the mover's underlying collision rules.
     */
    abstract class Detour(val base: ClipMaskSupplier) : ClipMaskSupplier

    val unclipped = ClipMaskSupplier { _, _, _ -> 0 }

    val water = ClipMaskSupplier { z, x, y -> RegionManager.getWaterClipFlag(z, x, y) }

    /**
     * Implings cross floor restrictions but still respect objects and walls.
     */
    object Impling : ClipMaskSupplier, CollisionStrategy {
        override fun getClippingFlag(z: Int, x: Int, y: Int): Int =
            WorldClipMaskSupplier.getClippingFlag(z, x, y) and TERRAIN.inv()

        override fun canMove(tileFlag: Int, blockFlag: Int): Boolean =
            CollisionStrategies.Normal.canMove(tileFlag, blockFlag and TERRAIN.inv())
    }

    /**
     * Keep the extra revision-specific projectile flags out of RSMod's route-bit conversion.
     */
    object Projectile : CollisionStrategy {
        override fun canMove(tileFlag: Int, blockFlag: Int): Boolean =
            CollisionStrategies.Normal.canMove(tileFlag, blockFlag) &&
                CollisionStrategies.LineOfSight.canMove(tileFlag, blockFlag and MOVEMENT_BITS)
    }

    private object WorldRoute : CollisionStrategy {
        override fun canMove(tileFlag: Int, blockFlag: Int): Boolean {
            val routeMask = (blockFlag and MOVEMENT_BITS) shl 22
            return CollisionStrategies.Normal.canMove(tileFlag, blockFlag or routeMask)
        }
    }
}
