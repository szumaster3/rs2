/*
 * Based on rsmod pathfinder (c) 2020 RS Mod, ISC License.
 * Permission to use, copy, modify, and/or distribute this software for any purpose
 * with or without fee is hereby granted, provided that the above copyright notice
 * and this permission notice appear in all copies.
 */
package core.game.world.map.path.bfs

import core.game.world.map.path.ClipMaskSupplier
import core.game.world.map.path.bfs.collision.CollisionStrategies
import core.game.world.map.path.bfs.collision.CollisionStrategy
import core.game.world.map.path.bfs.flag.CollisionFlag.BLOCK_EAST
import core.game.world.map.path.bfs.flag.CollisionFlag.BLOCK_NORTH
import core.game.world.map.path.bfs.flag.CollisionFlag.BLOCK_NORTH_AND_SOUTH_EAST
import core.game.world.map.path.bfs.flag.CollisionFlag.BLOCK_NORTH_AND_SOUTH_WEST
import core.game.world.map.path.bfs.flag.CollisionFlag.BLOCK_NORTH_EAST
import core.game.world.map.path.bfs.flag.CollisionFlag.BLOCK_NORTH_EAST_AND_WEST
import core.game.world.map.path.bfs.flag.CollisionFlag.BLOCK_NORTH_WEST
import core.game.world.map.path.bfs.flag.CollisionFlag.BLOCK_SOUTH
import core.game.world.map.path.bfs.flag.CollisionFlag.BLOCK_SOUTH_EAST
import core.game.world.map.path.bfs.flag.CollisionFlag.BLOCK_SOUTH_EAST_AND_WEST
import core.game.world.map.path.bfs.flag.CollisionFlag.BLOCK_SOUTH_WEST
import core.game.world.map.path.bfs.flag.CollisionFlag.BLOCK_WEST

/**
 * @author Kris | 16/03/2022
 */
public class StepValidator(private val flags: ClipMaskSupplier) {

    public fun canTravel(
        level: Int,
        x: Int,
        y: Int,
        offsetX: Int,
        offsetY: Int,
        size: Int = 1,
        extraFlag: Int,
        collision: CollisionStrategy = CollisionStrategies.Normal,
    ): Boolean {
        require(offsetX in -1..1 && offsetY in -1..1 && (offsetX != 0 || offsetY != 0))
        val direction = directions[(offsetX + 1) or ((offsetY + 1) shl 2)]
        return when (size) {
            1 -> canTravel1(level, x, y, direction, extraFlag, collision)
            2 -> canTravel2(level, x, y, direction, extraFlag, collision)
            else -> canTravelN(level, x, y, direction, size, extraFlag, collision)
        }
    }

    /**
     * Checks each cardinal step of a straight movement using the complete footprint.
     * Does not include dynamic entity occupancy.
     */
    internal fun canTravelStraight(
        level: Int, x: Int, y: Int, offsetX: Int, offsetY: Int,
        size: Int, steps: Int, collision: CollisionStrategy
    ): Boolean {
        require((offsetX == 0 && (offsetY == -1 || offsetY == 1)) ||
            (offsetY == 0 && (offsetX == -1 || offsetX == 1)))
        if (size < 1 || steps < 1) return false
        var currentX = x
        var currentY = y
        repeat(steps) {
            if (!canTravel(level, currentX, currentY, offsetX, offsetY, size, 0, collision)) return false
            currentX += offsetX
            currentY += offsetY
        }
        return true
    }

    /**
     * Checks a step for a 1x1 footprint using the BFS direction index.
     */
    internal fun canTravel1(
        level: Int, x: Int, y: Int, direction: Int, extraFlag: Int, collision: CollisionStrategy
    ): Boolean = when (direction) {
        W -> collision.canMove(flags[x - 1, y, level], BLOCK_WEST or extraFlag)
        E -> collision.canMove(flags[x + 1, y, level], BLOCK_EAST or extraFlag)
        S -> collision.canMove(flags[x, y - 1, level], BLOCK_SOUTH or extraFlag)
        N -> collision.canMove(flags[x, y + 1, level], BLOCK_NORTH or extraFlag)
        SW -> collision.canMove(flags[x - 1, y - 1, level], BLOCK_SOUTH_WEST or extraFlag) &&
                collision.canMove(flags[x - 1, y, level], BLOCK_WEST or extraFlag) &&
                collision.canMove(flags[x, y - 1, level], BLOCK_SOUTH or extraFlag)
        SE -> collision.canMove(flags[x + 1, y - 1, level], BLOCK_SOUTH_EAST or extraFlag) &&
                collision.canMove(flags[x + 1, y, level], BLOCK_EAST or extraFlag) &&
                collision.canMove(flags[x, y - 1, level], BLOCK_SOUTH or extraFlag)
        NW -> collision.canMove(flags[x - 1, y + 1, level], BLOCK_NORTH_WEST or extraFlag) &&
                collision.canMove(flags[x - 1, y, level], BLOCK_WEST or extraFlag) &&
                collision.canMove(flags[x, y + 1, level], BLOCK_NORTH or extraFlag)
        NE -> collision.canMove(flags[x + 1, y + 1, level], BLOCK_NORTH_EAST or extraFlag) &&
                collision.canMove(flags[x + 1, y, level], BLOCK_EAST or extraFlag) &&
                collision.canMove(flags[x, y + 1, level], BLOCK_NORTH or extraFlag)
        else -> error("Invalid direction: $direction")
    }

    /**
     * Checks a step for a 2x2 footprint using the BFS direction index.
     */
    internal fun canTravel2(
        level: Int, x: Int, y: Int, direction: Int, extraFlag: Int, collision: CollisionStrategy
    ): Boolean = when (direction) {
        W -> collision.canMove(flags[x - 1, y, level], BLOCK_SOUTH_WEST or extraFlag) &&
                collision.canMove(flags[x - 1, y + 1, level], BLOCK_NORTH_WEST or extraFlag)
        E -> collision.canMove(flags[x + 2, y, level], BLOCK_SOUTH_EAST or extraFlag) &&
                collision.canMove(flags[x + 2, y + 1, level], BLOCK_NORTH_EAST or extraFlag)
        S -> collision.canMove(flags[x, y - 1, level], BLOCK_SOUTH_WEST or extraFlag) &&
                collision.canMove(flags[x + 1, y - 1, level], BLOCK_SOUTH_EAST or extraFlag)
        N -> collision.canMove(flags[x, y + 2, level], BLOCK_NORTH_WEST or extraFlag) &&
                collision.canMove(flags[x + 1, y + 2, level], BLOCK_NORTH_EAST or extraFlag)
        SW -> collision.canMove(flags[x - 1, y, level], BLOCK_NORTH_AND_SOUTH_EAST or extraFlag) &&
                collision.canMove(flags[x - 1, y - 1, level], BLOCK_SOUTH_WEST or extraFlag) &&
                collision.canMove(flags[x, y - 1, level], BLOCK_NORTH_EAST_AND_WEST or extraFlag)
        SE -> collision.canMove(flags[x + 1, y - 1, level], BLOCK_NORTH_EAST_AND_WEST or extraFlag) &&
                collision.canMove(flags[x + 2, y - 1, level], BLOCK_SOUTH_EAST or extraFlag) &&
                collision.canMove(flags[x + 2, y, level], BLOCK_NORTH_AND_SOUTH_WEST or extraFlag)
        NW -> collision.canMove(flags[x - 1, y + 1, level], BLOCK_NORTH_AND_SOUTH_EAST or extraFlag) &&
                collision.canMove(flags[x - 1, y + 2, level], BLOCK_NORTH_WEST or extraFlag) &&
                collision.canMove(flags[x, y + 2, level], BLOCK_SOUTH_EAST_AND_WEST or extraFlag)
        NE -> collision.canMove(flags[x + 1, y + 2, level], BLOCK_SOUTH_EAST_AND_WEST or extraFlag) &&
                collision.canMove(flags[x + 2, y + 2, level], BLOCK_NORTH_EAST or extraFlag) &&
                collision.canMove(flags[x + 2, y + 1, level], BLOCK_NORTH_AND_SOUTH_WEST or extraFlag)
        else -> error("Invalid direction: $direction")
    }

    /**
     * Checks the leading edges of a larger footprint using the BFS direction index.
     */
    internal fun canTravelN(
        level: Int, x: Int, y: Int, direction: Int, size: Int, extraFlag: Int, collision: CollisionStrategy
    ): Boolean = !when (direction) {
        W -> isBlockedWest(level, x, y, size, extraFlag, collision)
        E -> isBlockedEast(level, x, y, size, extraFlag, collision)
        S -> isBlockedSouth(level, x, y, size, extraFlag, collision)
        N -> isBlockedNorth(level, x, y, size, extraFlag, collision)
        SW -> isBlockedSouthWest(level, x, y, size, extraFlag, collision)
        SE -> isBlockedSouthEast(level, x, y, size, extraFlag, collision)
        NW -> isBlockedNorthWest(level, x, y, size, extraFlag, collision)
        NE -> isBlockedNorthEast(level, x, y, size, extraFlag, collision)
        else -> error("Invalid direction: $direction")
    }

    @Suppress("NOTHING_TO_INLINE")
    private inline operator fun ClipMaskSupplier.get(x: Int, y: Int, level: Int): Int {
        return getClippingFlag(level, x, y)
    }

    private fun isBlockedWest(
        level: Int, x: Int, y: Int, size: Int, extraFlag: Int, collision: CollisionStrategy
    ): Boolean {
        if (
            !collision.canMove(flags[x - 1, y, level], BLOCK_SOUTH_WEST or extraFlag) ||
            !collision.canMove(flags[x - 1, y + size - 1, level], BLOCK_NORTH_WEST or extraFlag)
        ) {
            return true
        }
        for (midY in y + 1 until y + size - 1) {
            if (!collision.canMove(
                    flags[x - 1, midY, level],
                    BLOCK_NORTH_AND_SOUTH_EAST or extraFlag
                )
            ) {
                return true
            }
        }
        return false
    }

    private fun isBlockedEast(
        level: Int, x: Int, y: Int, size: Int, extraFlag: Int, collision: CollisionStrategy
    ): Boolean {
        if (
            !collision.canMove(flags[x + size, y, level], BLOCK_SOUTH_EAST or extraFlag) ||
            !collision.canMove(
                flags[x + size, y + size - 1, level],
                BLOCK_NORTH_EAST or extraFlag
            )
        ) {
            return true
        }
        for (midY in y + 1 until y + size - 1) {
            if (!collision.canMove(
                    flags[x + size, midY, level],
                    BLOCK_NORTH_AND_SOUTH_WEST or extraFlag
                )
            ) {
                return true
            }
        }
        return false
    }

    private fun isBlockedSouth(
        level: Int, x: Int, y: Int, size: Int, extraFlag: Int, collision: CollisionStrategy
    ): Boolean {
        if (
            !collision.canMove(flags[x, y - 1, level], BLOCK_SOUTH_WEST or extraFlag) ||
            !collision.canMove(flags[x + size - 1, y - 1, level], BLOCK_SOUTH_EAST or extraFlag)
        ) {
            return true
        }
        for (midX in x + 1 until x + size - 1) {
            if (!collision.canMove(
                    flags[midX, y - 1, level],
                    BLOCK_NORTH_EAST_AND_WEST or extraFlag
                )
            ) {
                return true
            }
        }
        return false
    }

    private fun isBlockedNorth(
        level: Int, x: Int, y: Int, size: Int, extraFlag: Int, collision: CollisionStrategy
    ): Boolean {
        if (
            !collision.canMove(flags[x, y + size, level], BLOCK_NORTH_WEST or extraFlag) ||
            !collision.canMove(
                flags[x + size - 1, y + size, level],
                BLOCK_NORTH_EAST or extraFlag
            )
        ) {
            return true
        }
        for (midX in x + 1 until x + size - 1) {
            if (!collision.canMove(
                    flags[midX, y + size, level],
                    BLOCK_SOUTH_EAST_AND_WEST or extraFlag
                )
            ) {
                return true
            }
        }
        return false
    }

    private fun isBlockedSouthWest(
        level: Int, x: Int, y: Int, size: Int, extraFlag: Int, collision: CollisionStrategy
    ): Boolean {
        if (!collision.canMove(flags[x - 1, y - 1, level], BLOCK_SOUTH_WEST or extraFlag)) {
            return true
        }
        for (mid in 1 until size) {
            if (
                !collision.canMove(
                    flags[x - 1, y + mid - 1, level],
                    BLOCK_NORTH_AND_SOUTH_EAST or extraFlag
                ) ||
                !collision.canMove(
                    flags[x + mid - 1, y - 1, level],
                    BLOCK_NORTH_EAST_AND_WEST or extraFlag
                )
            ) {
                return true
            }
        }
        return false
    }

    private fun isBlockedSouthEast(
        level: Int, x: Int, y: Int, size: Int, extraFlag: Int, collision: CollisionStrategy
    ): Boolean {
        if (!collision.canMove(
                flags[x + size, y - 1, level],
                BLOCK_SOUTH_EAST or extraFlag
            )
        ) return true
        for (mid in 1 until size) {
            if (
                !collision.canMove(
                    flags[x + size, y + mid - 1, level],
                    BLOCK_NORTH_AND_SOUTH_WEST or extraFlag
                ) ||
                !collision.canMove(
                    flags[x + mid, y - 1, level],
                    BLOCK_NORTH_EAST_AND_WEST or extraFlag
                )
            ) {
                return true
            }
        }
        return false
    }

    private fun isBlockedNorthWest(
        level: Int, x: Int, y: Int, size: Int, extraFlag: Int, collision: CollisionStrategy
    ): Boolean {
        if (!collision.canMove(flags[x - 1, y + size, level], BLOCK_NORTH_WEST or extraFlag)) {
            return true
        }
        for (mid in 1 until size) {
            if (
                !collision.canMove(
                    flags[x - 1, y + mid, level],
                    BLOCK_NORTH_AND_SOUTH_EAST or extraFlag
                ) ||
                !collision.canMove(
                    flags[x + mid - 1, y + size, level],
                    BLOCK_SOUTH_EAST_AND_WEST or extraFlag
                )
            ) {
                return true
            }
        }
        return false
    }

    private fun isBlockedNorthEast(
        level: Int, x: Int, y: Int, size: Int, extraFlag: Int, collision: CollisionStrategy
    ): Boolean {
        if (!collision.canMove(flags[x + size, y + size, level], BLOCK_NORTH_EAST or extraFlag)) {
            return true
        }
        for (mid in 1 until size) {
            if (
                !collision.canMove(
                    flags[x + mid, y + size, level],
                    BLOCK_SOUTH_EAST_AND_WEST or extraFlag
                ) ||
                !collision.canMove(
                    flags[x + size, y + mid, level],
                    BLOCK_NORTH_AND_SOUTH_WEST or extraFlag
                )
            ) {
                return true
            }
        }
        return false
    }

    private companion object {
        const val W = 0
        const val E = 1
        const val S = 2
        const val N = 3
        const val SW = 4
        const val SE = 5
        const val NW = 6
        const val NE = 7

        val directions = IntArray(16) { -1 }.apply {
            this[4] = W
            this[6] = E
            this[1] = S
            this[9] = N
            this[0] = SW
            this[2] = SE
            this[8] = NW
            this[10] = NE
        }
    }
}
