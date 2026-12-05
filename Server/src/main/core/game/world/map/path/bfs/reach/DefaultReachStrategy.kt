/*
 * Based on rsmod pathfinder (c) 2020 RS Mod, ISC License.
 * Permission to use, copy, modify, and/or distribute this software for any purpose
 * with or without fee is hereby granted, provided that the above copyright notice
 * and this permission notice appear in all copies.
 */
package core.game.world.map.path.bfs.reach

import core.game.world.map.path.ClipMaskSupplier
import core.game.world.map.path.bfs.bound.reachExclusiveRectangle
import core.game.world.map.path.bfs.bound.reachRectangle
import core.game.world.map.path.bfs.bound.reachWall
import core.game.world.map.path.bfs.bound.reachWallDeco

private const val WALL_STRATEGY = 0
private const val WALL_DECO_STRATEGY = 1
private const val RECTANGLE_STRATEGY = 2
private const val NO_STRATEGY = 3
private const val RECTANGLE_EXCLUSIVE_STRATEGY = 4

public object DefaultReachStrategy : ReachStrategy {

    override fun reached(
        flags: ClipMaskSupplier,
        x: Int,
        y: Int,
        z: Int,
        destX: Int,
        destY: Int,
        destWidth: Int,
        destHeight: Int,
        srcSize: Int,
        rotation: Int,
        shape: Int,
        accessBitMask: Int,
    ): Boolean {
        val exitStrategy = shape.exitStrategy
        if (exitStrategy != RECTANGLE_EXCLUSIVE_STRATEGY && x == destX && y == destY) {
            return true
        }

        return when (exitStrategy) {
            WALL_STRATEGY -> reachWall(
                flags,
                x,
                y,
                z,
                destX,
                destY,
                srcSize,
                shape,
                rotation
            )

            WALL_DECO_STRATEGY -> reachWallDeco(
                flags,
                x,
                y,
                z,
                destX,
                destY,
                srcSize,
                shape,
                rotation
            )

            RECTANGLE_STRATEGY -> reachRectangle(
                flags,
                x,
                y,
                z,
                accessBitMask,
                destX,
                destY,
                srcSize,
                destWidth,
                destHeight
            )

            RECTANGLE_EXCLUSIVE_STRATEGY -> reachExclusiveRectangle(
                flags,
                x,
                y,
                z,
                accessBitMask,
                destX,
                destY,
                srcSize,
                destWidth,
                destHeight
            )

            else -> false
        }
    }

    private val Int.exitStrategy: Int
        get() = when {
            this == -2 -> RECTANGLE_EXCLUSIVE_STRATEGY
            this == -1 -> NO_STRATEGY
            this in 0..3 || this == 9 -> WALL_STRATEGY
            this < 9 -> WALL_DECO_STRATEGY
            this in 10..11 || this == 22 -> RECTANGLE_STRATEGY
            else -> NO_STRATEGY
        }
}
