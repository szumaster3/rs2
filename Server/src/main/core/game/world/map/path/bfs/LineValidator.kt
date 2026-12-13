/*
 * Based on rsmod pathfinder (c) 2020 RS Mod, ISC License.
 * Permission to use, copy, modify, and/or distribute this software for any purpose
 * with or without fee is hereby granted, provided that the above copyright notice
 * and this permission notice appear in all copies.
 *//*
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
@file:Suppress("MemberVisibilityCanBePrivate", "DuplicatedCode")

package core.game.world.map.path.bfs

import core.game.node.Node
import core.game.node.scenery.Scenery
import core.game.world.map.Direction
import core.game.world.map.Point
import core.game.world.map.RegionManager
import core.game.world.map.path.ClipMaskSupplier
import core.game.world.map.path.Path
import core.game.world.map.path.EntityCollision
import core.game.world.map.path.bfs.flag.CollisionFlag
import kotlin.math.abs

internal object LineValidator {
    private val projectileFlags = ClipMaskSupplier { z, x, y ->
        val clipping = RegionManager.getClippingFlag(z, x, y)
        RegionManager.getProjectileFlag(z, x, y) or (clipping and PROJECTILE_MASK)
    }
    private val projectileSteps = StepValidator(ClipMaskSupplier { z, x, y ->
        val flags = projectileFlags.getClippingFlag(z, x, y)
        flags or ((flags and PROJECTILE_MASK) ushr 9)
    })

    /**
     * Checks visibility between occupied tiles, optionally limiting the check to adjacent tiles.
     */
    @JvmStatic
    fun hasLineOfSight(source: Node, target: Node?, checkClose: Boolean = false): Boolean {
        if (target == null) return false
        val start = source.location ?: return false
        val end = target.location ?: return false
        val sourceWidth = if (source is Scenery) source.sizeX else source.size()
        val sourceHeight = if (source is Scenery) source.sizeY else sourceWidth
        val targetWidth = if (target is Scenery) target.sizeX else target.size()
        val targetHeight = if (target is Scenery) target.sizeY else targetWidth
        if (start.z != end.z || sourceWidth < 1 || sourceHeight < 1 || targetWidth < 1 || targetHeight < 1) return false
        val flags = sightFlags(source, target)
        for (srcX in start.x until start.x + sourceWidth) {
            for (srcY in start.y until start.y + sourceHeight) {
                for (destX in end.x until end.x + targetWidth) {
                    if (checkClose && abs(srcX - destX) > 1) continue
                    for (destY in end.y until end.y + targetHeight) {
                        if (checkClose && abs(srcY - destY) > 1) continue
                        if (hasLineOfSight(srcX, srcY, start.z, destX, destY, flags, 1, 1, 1)) return true
                    }
                }
            }
        }
        return false
    }

    /**
     * Checks visibility between footprint tiles within the same approach distance.
     */
    fun hasLineOfSightWithin(source: Node, target: Node, width: Int, height: Int, range: Int): Boolean {
        val start = source.location ?: return false
        val end = target.location ?: return false
        val size = source.size()
        if (start.z != end.z || size < 1 || width < 1 || height < 1 || range < 0) return false
        val minX = maxOf(start.x, end.x - range)
        val maxX = minOf(start.x + size - 1, end.x + width - 1 + range)
        val minY = maxOf(start.y, end.y - range)
        val maxY = minOf(start.y + size - 1, end.y + height - 1 + range)
        if (minX > maxX || minY > maxY) return false
        val flags = sightFlags(source, target)
        for (x in minX..maxX) {
            for (y in minY..maxY) {
                for (tx in maxOf(end.x, x - range)..minOf(end.x + width - 1, x + range)) {
                    for (ty in maxOf(end.y, y - range)..minOf(end.y + height - 1, y + range)) {
                        if (hasLineOfSight(x, y, start.z, tx, ty, flags, 1, 1, 1)) return true
                    }
                }
            }
        }
        return false
    }

    private fun sightFlags(source: Node?, target: Node?): ClipMaskSupplier =
        if (EntityCollision.hasProjectileBlockers()) {
            ClipMaskSupplier { level, x, y ->
                val tile = projectileFlags.getClippingFlag(level, x, y)
                if (EntityCollision.blocksProjectile(level, x, y, source, target)) {
                    tile or CollisionFlag.OBJECT_PROJECTILE_BLOCKER
                } else tile
            }
        } else projectileFlags

    /**
     * Checks visibility between two individual tiles using live world collision.
     */
    fun hasLineOfSight(
        srcX: Int, srcY: Int, z: Int, destX: Int, destY: Int,
        source: Node? = null, target: Node? = null
    ): Boolean = hasLineOfSight(srcX, srcY, z, destX, destY, sightFlags(source, target), 1, 1, 1)

    fun hasLineOfSight(
        srcX: Int, srcY: Int, z: Int, destX: Int, destY: Int,
        flags: ClipMaskSupplier, srcSize: Int = 1, destWidth: Int = 0, destHeight: Int = 0
    ): Boolean = rayCast(srcX, srcY, z, destX, destY, srcSize, destWidth, destHeight, flags,
        SIGHT_WEST, SIGHT_EAST, SIGHT_SOUTH, SIGHT_NORTH, true)

    fun hasLineOfWalk(
        srcX: Int, srcY: Int, z: Int, destX: Int, destY: Int,
        flags: ClipMaskSupplier, srcSize: Int = 1, destWidth: Int = 0, destHeight: Int = 0
    ): Boolean = rayCast(srcX, srcY, z, destX, destY, srcSize, destWidth, destHeight, flags,
        WALK_WEST, WALK_EAST, WALK_SOUTH, WALK_NORTH, false)

    /**
     * Traces a projectile-style movement route using map clipping only.
     */
    fun traceProjectilePath(srcX: Int, srcY: Int, z: Int, destX: Int, destY: Int, size: Int, path: Path): Boolean =
        traceMovement(srcX, srcY, z, destX, destY, projectileSteps, size, CollisionFlag.PROJECTILE_TRAVERSAL_EXTRA, path)

    /**
     * Builds adjacent, validated movement steps along the ray.
     */
    fun traceWalkingPath(
        srcX: Int, srcY: Int, z: Int, destX: Int, destY: Int, steps: StepValidator, size: Int, path: Path
    ): Boolean = traceMovement(srcX, srcY, z, destX, destY, steps, size, 0, path)

    private fun rayCast(
        srcX: Int, srcY: Int, z: Int, destX: Int, destY: Int,
        srcSize: Int, destWidth: Int, destHeight: Int, flags: ClipMaskSupplier,
        flagWest: Int, flagEast: Int, flagSouth: Int, flagNorth: Int, los: Boolean
    ): Boolean {
        val startX = coordinate(srcX, destX, srcSize)
        val startY = coordinate(srcY, destY, srcSize)
        val endX = coordinate(destX, srcX, destWidth)
        val endY = coordinate(destY, srcY, destHeight)
        if (startX == endX && startY == endY) return true
        if (los && flags.getClippingFlag(z, startX, startY) and CollisionFlag.OBJECT_PROJECTILE_BLOCKER != 0) return false
        val xFlags = if (endX >= startX) flagWest else flagEast
        val yFlags = if (endY >= startY) flagSouth else flagNorth
        return traverseRay(startX, startY, endX, endY, { x, y, horizontal ->
            var mask = if (horizontal) xFlags else yFlags
            if (los && x == endX && y == endY) mask = mask and LAST_TILE_EXCLUDED_FLAGS.inv()
            flags.getClippingFlag(z, x, y) and mask == 0
        }, { _, _, _, _ -> true })
    }

    private fun traceMovement(
        srcX: Int, srcY: Int, z: Int, destX: Int, destY: Int,
        steps: StepValidator, size: Int, extraFlag: Int, path: Path
    ): Boolean = traverseRay(srcX, srcY, destX, destY, { _, _, _ -> true }, { x, y, nextX, nextY ->
        val dx = nextX - x
        val dy = nextY - y
        if (!steps.canTravel(z, x, y, dx, dy, size, extraFlag)) false
        else {
            path.points.add(Point(nextX, nextY, Direction.getDirection(dx, dy)))
            true
        }
    })

    private inline fun traverseRay(
        startX: Int, startY: Int, endX: Int, endY: Int,
        visitTile: (Int, Int, Boolean) -> Boolean,
        visitStep: (Int, Int, Int, Int) -> Boolean
    ): Boolean {
        val deltaX = endX - startX
        val deltaY = endY - startY
        if (deltaX == 0 && deltaY == 0) return true
        val travelEast = deltaX >= 0
        val travelNorth = deltaY >= 0
        if (abs(deltaX) > abs(deltaY)) {
            val offsetX = if (travelEast) 1 else -1
            var scaledY = HALF_TILE + if (travelNorth) 0 else -1
            val tangent = (deltaY shl SCALE) / abs(deltaX)
            var currX = startX
            while (currX != endX) {
                val nextX = currX + offsetX
                val currY = startY + (scaledY shr SCALE)
                if (!visitTile(nextX, currY, true)) return false
                scaledY += tangent
                val nextY = startY + (scaledY shr SCALE)
                if (nextY != currY && !visitTile(nextX, nextY, false)) return false
                if (!visitStep(currX, currY, nextX, nextY)) return false
                currX = nextX
            }
        } else {
            val offsetY = if (travelNorth) 1 else -1
            var scaledX = HALF_TILE + if (travelEast) 0 else -1
            val tangent = (deltaX shl SCALE) / abs(deltaY)
            var currY = startY
            while (currY != endY) {
                val nextY = currY + offsetY
                val currX = startX + (scaledX shr SCALE)
                if (!visitTile(currX, nextY, false)) return false
                scaledX += tangent
                val nextX = startX + (scaledX shr SCALE)
                if (nextX != currX && !visitTile(nextX, nextY, true)) return false
                if (!visitStep(currX, currY, nextX, nextY)) return false
                currY = nextY
            }
        }
        return true
    }

    private fun coordinate(a: Int, b: Int, size: Int): Int = b.coerceIn(a, a + size.coerceAtLeast(1) - 1)

    private const val SCALE = 16
    private const val HALF_TILE = 1 shl (SCALE - 1)
    private const val PROJECTILE_MASK = 0x3FE00
    private const val LAST_TILE_EXCLUDED_FLAGS = CollisionFlag.OBJECT_PROJECTILE_BLOCKER or CollisionFlag.BLOCK_PLAYERS
    private const val SIGHT_WEST = LAST_TILE_EXCLUDED_FLAGS or CollisionFlag.WALL_WEST_PROJECTILE_BLOCKER
    private const val SIGHT_EAST = LAST_TILE_EXCLUDED_FLAGS or CollisionFlag.WALL_EAST_PROJECTILE_BLOCKER
    private const val SIGHT_SOUTH = LAST_TILE_EXCLUDED_FLAGS or CollisionFlag.WALL_SOUTH_PROJECTILE_BLOCKER
    private const val SIGHT_NORTH = LAST_TILE_EXCLUDED_FLAGS or CollisionFlag.WALL_NORTH_PROJECTILE_BLOCKER
    private const val WALK_COMMON = CollisionFlag.OBJECT or CollisionFlag.FLOOR_DECORATION or CollisionFlag.FLOOR or CollisionFlag.BLOCK_PLAYERS
    private const val WALK_WEST = WALK_COMMON or CollisionFlag.WALL_WEST
    private const val WALK_EAST = WALK_COMMON or CollisionFlag.WALL_EAST
    private const val WALK_SOUTH = WALK_COMMON or CollisionFlag.WALL_SOUTH
    private const val WALK_NORTH = WALK_COMMON or CollisionFlag.WALL_NORTH
}
