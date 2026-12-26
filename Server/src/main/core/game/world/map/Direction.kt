package core.game.world.map

import core.game.world.map.path.target.rotateAccessMask
import org.rsmod.game.pathfinder.flag.BlockAccessFlag
import org.rsmod.game.pathfinder.flag.CollisionFlag
import kotlin.math.abs

/**
 * Movement directions in the original spawn ordering, with their protocol values.
 *
 * @author Emperor
 */
enum class Direction(val stepX: Int, val stepY: Int, private val value: Int, private val traversalMask: Int) {
    NORTH_WEST(-1, 1, 7, CollisionFlag.BLOCK_NORTH_WEST),
    NORTH(0, 1, 0, CollisionFlag.BLOCK_NORTH),
    NORTH_EAST(1, 1, 4, CollisionFlag.BLOCK_NORTH_EAST),
    WEST(-1, 0, 3, CollisionFlag.BLOCK_WEST),
    EAST(1, 0, 1, CollisionFlag.BLOCK_EAST),
    SOUTH_WEST(-1, -1, 6, CollisionFlag.BLOCK_SOUTH_WEST),
    SOUTH(0, -1, 2, CollisionFlag.BLOCK_SOUTH),
    SOUTH_EAST(1, -1, 5, CollisionFlag.BLOCK_SOUTH_EAST);

    val opposite: Direction get() = getDirection(-stepX, -stepY)

    fun toInteger(): Int = value

    /**
     * Converts a scenery direction to its two-bit client rotation.
     */
    fun toSceneryRotation(): Int = when (this) {
        NORTH_WEST, EAST  -> 0
        NORTH, SOUTH_WEST -> 1
        NORTH_EAST, SOUTH -> 2
        WEST, SOUTH_EAST  -> 3
    }

    /**
     * Checks the destination tile's directional mask only, not a complete movement step.
     */
    fun canMove(location: Location): Boolean =
        RegionManager.getClippingFlag(location.z, location.x, location.y) and traversalMask == 0

    companion object {
        private val byValue = arrayOf(NORTH, EAST, SOUTH, WEST, NORTH_EAST, SOUTH_EAST, SOUTH_WEST, NORTH_WEST)

        @JvmStatic
        fun get(rotation: Int): Direction = byValue.getOrNull(rotation)
            ?: throw IllegalArgumentException("Invalid direction value - $rotation")

        @JvmStatic
        fun getWalkPoint(direction: Direction): Point = Point(direction.stepX, direction.stepY)

        @JvmStatic
        fun getDirection(location: Location, l: Location): Direction =
            getDirection(l.x - location.x, l.y - location.y)

        @JvmStatic
        fun getDirection(diffX: Int, diffY: Int): Direction = when {
            diffX < 0 -> when {
                diffY < 0 -> SOUTH_WEST
                diffY > 0 -> NORTH_WEST
                else -> WEST
            }
            diffX > 0 -> when {
                diffY < 0 -> SOUTH_EAST
                diffY > 0 -> NORTH_EAST
                else -> EAST
            }
            diffY < 0 -> SOUTH
            else -> NORTH
        }

        /**
         * Returns the preferred accessible side of scenery, or null if none is specified.
         */
        @JvmStatic
        fun forWalkFlag(walkingFlag: Int, rotation: Int): Direction? {
            val flag = rotateAccessMask(rotation, walkingFlag)
            if (flag <= 0) return null
            return when {
                flag and BlockAccessFlag.BLOCK_WEST  == 0 -> WEST
                flag and BlockAccessFlag.BLOCK_EAST  == 0 -> EAST
                flag and BlockAccessFlag.BLOCK_SOUTH == 0 -> SOUTH
                flag and BlockAccessFlag.BLOCK_NORTH == 0 -> NORTH
                else -> null
            }
        }

        @JvmStatic
        fun getLogicalDirection(location: Location, l: Location): Direction {
            val offsetX = abs(l.x - location.x)
            val offsetY = abs(l.y - location.y)
            return if (offsetX > offsetY) {
                if (l.x > location.x) EAST else WEST
            } else if (l.y < location.y) SOUTH else NORTH
        }
    }
}
