/*
 * Based on rsmod pathfinder (c) 2020 RS Mod, ISC License.
 * Permission to use, copy, modify, and/or distribute this software for any purpose
 * with or without fee is hereby granted, provided that the above copyright notice
 * and this permission notice appear in all copies.
 */
package core.game.world.map.path.clip

public interface CollisionStrategy {
    public fun canMove(tileFlag: Int, blockFlag: Int): Boolean
}

public class NormalBlockFlagCollision : CollisionStrategy {
    override fun canMove(tileFlag: Int, blockFlag: Int): Boolean {
        return (tileFlag and blockFlag) == 0
    }
}

public class IndoorsFlagCollision : CollisionStrategy {
    override fun canMove(tileFlag: Int, blockFlag: Int): Boolean {
        return (tileFlag and blockFlag) == 0 && (tileFlag and ClipFlag.ROOF) != 0
    }
}

public class OutdoorsFlagCollision : CollisionStrategy {

    override fun canMove(tileFlag: Int, blockFlag: Int): Boolean {
        return (tileFlag and (blockFlag or ClipFlag.ROOF)) == 0
    }
}

public class BlockedFlagCollision() : CollisionStrategy {
    override fun canMove(tileFlag: Int, blockFlag: Int): Boolean {
        val flag = blockFlag and ClipFlag.FLOOR.inv()
        return (tileFlag and flag) == 0 && (tileFlag and ClipFlag.FLOOR) != 0
    }
}

public class LineOfSightBlockFlagCollision : CollisionStrategy {
    override fun canMove(tileFlag: Int, blockFlag: Int): Boolean {
        val movementFlags = (blockFlag and BLOCK_MOVEMENT) shl 9
        val routeFlags = (blockFlag and BLOCK_ROUTE) shr 13
        val finalBlockFlag = movementFlags or routeFlags
        return (tileFlag and finalBlockFlag) == 0
    }

    private companion object {
        private const val BLOCK_MOVEMENT = ClipFlag.WALL_NORTH_WEST or
            ClipFlag.WALL_NORTH or
            ClipFlag.WALL_NORTH_EAST or
            ClipFlag.WALL_EAST or
            ClipFlag.WALL_SOUTH_EAST or
            ClipFlag.WALL_SOUTH or
            ClipFlag.WALL_SOUTH_WEST or
            ClipFlag.WALL_WEST or
            ClipFlag.OBJECT

        private const val BLOCK_ROUTE = ClipFlag.WALL_NORTH_WEST_ROUTE_BLOCKER or
            ClipFlag.WALL_NORTH_ROUTE_BLOCKER or
            ClipFlag.WALL_NORTH_EAST_ROUTE_BLOCKER or
            ClipFlag.WALL_EAST_ROUTE_BLOCKER or
            ClipFlag.WALL_SOUTH_EAST_ROUTE_BLOCKER or
            ClipFlag.WALL_SOUTH_ROUTE_BLOCKER or
            ClipFlag.WALL_SOUTH_WEST_ROUTE_BLOCKER or
            ClipFlag.WALL_WEST_ROUTE_BLOCKER or
            ClipFlag.OBJECT_ROUTE_BLOCKER
    }
}

/**
 * Translates directional movement masks to the route masks used by revision 578 BFS.
 */
internal class RouteBlockFlagCollision(private val delegate: CollisionStrategy) : CollisionStrategy {
    override fun canMove(tileFlag: Int, blockFlag: Int): Boolean =
        delegate.canMove(tileFlag, routeBlockMask(blockFlag))
}

/**
 * Checks both physical movement and route blockers when executing a planned world route.
 */
internal object RouteMovementFlagCollision : CollisionStrategy {
    override fun canMove(tileFlag: Int, blockFlag: Int): Boolean =
        (tileFlag and (blockFlag or routeBlockMask(blockFlag))) == 0
}

private fun routeBlockMask(blockFlag: Int): Int {
    val movementMask = blockFlag and 0x1FF
    return (blockFlag and 0x1FF.inv()) or (movementMask shl 22)
}
