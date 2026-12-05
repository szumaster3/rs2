/*
 * Based on rsmod pathfinder (c) 2020 RS Mod, ISC License.
 * Permission to use, copy, modify, and/or distribute this software for any purpose
 * with or without fee is hereby granted, provided that the above copyright notice
 * and this permission notice appear in all copies.
 */
@file:Suppress("DuplicatedCode")

package core.game.world.map.path.bfs

import core.game.world.map.Point
import core.game.world.map.path.SearchCollision
import core.game.world.map.path.ClipMaskSupplier
import core.game.world.map.path.bfs.flag.DirectionFlag
import core.game.world.map.path.bfs.reach.DefaultReachStrategy
import java.util.ArrayDeque

internal const val DEFAULT_SEARCH_MAP_SIZE = 128
private const val SEARCH_MAP_CENTER = DEFAULT_SEARCH_MAP_SIZE / 2
private const val DEFAULT_DISTANCE_VALUE = 999
private const val DEFAULT_SRC_DIRECTION_VALUE = 99
private const val MAX_ALTERNATIVE_ROUTE_LOWEST_COST = 1000
private const val MAX_ALTERNATIVE_ROUTE_SEEK_RANGE = 100
private const val MAX_ALTERNATIVE_ROUTE_DISTANCE_FROM_DESTINATION = 10

internal class PathFinder {
    private val searchMapSize = DEFAULT_SEARCH_MAP_SIZE
    private val graphInfo = IntArray(searchMapSize * searchMapSize)
    // Each tile is enqueued at most once.
    private val validLocalCoords = IntArray(graphInfo.size)
    private var bufReaderIndex = 0
    private var bufWriterIndex = 0
    private var currLocalX = 0
    private var currLocalY = 0

    fun findPath(
        srcX: Int, srcY: Int, z: Int, destX: Int, destY: Int,
        srcSize: Int, destWidth: Int, destHeight: Int, rotation: Int, shape: Int,
        accessBitMask: Int, moveNear: Boolean, flags: ClipMaskSupplier
    ): Route {
        val localSrcX = SEARCH_MAP_CENTER
        val localSrcY = SEARCH_MAP_CENTER
        val baseX = srcX - localSrcX
        val baseY = srcY - localSrcY
        val limit = searchMapSize - srcSize
        if (srcSize < 1 || localSrcX !in 0..limit || localSrcY !in 0..limit) return FAILED_ROUTE
        // Every tile reachable in d steps lies in this square. If this pass succeeds,
        // it has visited the same nodes in the same order as an unrestricted BFS.
        val directDistance = maxOf(kotlin.math.abs(destX - srcX), kotlin.math.abs(destY - srcY))
        val radius = directDistance + 2
        val searchRadius = maxOf(localSrcX, localSrcY, limit - localSrcX, limit - localSrcY)
        val depth = if (radius >= searchRadius) graphInfo.size else radius
        val target = Target(destX, destY, destWidth, destHeight, rotation, shape, accessBitMask)
        fun search(depthLimit: Int): Boolean {
            collision.prepare(flags, z, baseX, baseY, localSrcX, localSrcY, srcSize, depthLimit)
            return expand(localSrcX, localSrcY, baseX, baseY, z, srcSize, target, depthLimit)
        }
        collision.reset()
        var pathFound = search(depth)
        if (!pathFound && depth < graphInfo.size) {
            pathFound = search(graphInfo.size)
        }
        if (!pathFound && (!moveNear ||
                !findClosestApproachPoint(destX - baseX, destY - baseY, destWidth, destHeight))) {
            return FAILED_ROUTE
        }
        val coordinates = ArrayDeque<Point>()
        // Path consumers inspect the length and final point, including the terminal marker.
        coordinates.addFirst(Point(currLocalX + baseX, currLocalY + baseY))
        while (currLocalX != localSrcX || currLocalY != localSrcY) {
            coordinates.addFirst(Point(currLocalX + baseX, currLocalY + baseY))
            val direction = getDirection(currLocalX, currLocalY)
            if (direction and DirectionFlag.EAST != 0) currLocalX++
            if (direction and DirectionFlag.WEST != 0) currLocalX--
            if (direction and DirectionFlag.NORTH != 0) currLocalY++
            if (direction and DirectionFlag.SOUTH != 0) currLocalY--
        }
        return Route(coordinates, alternative = !pathFound, success = true)
    }

    private val collision = SearchCollision()
    private val steps = StepValidator(collision)

    private class Target(val x: Int, val y: Int, val width: Int, val height: Int,
                         val rotation: Int, val shape: Int, val access: Int)

    private fun expand(
        localSrcX: Int, localSrcY: Int, baseX: Int, baseY: Int, z: Int,
        srcSize: Int, target: Target, depthLimit: Int
    ): Boolean {
        val limit = searchMapSize - srcSize
        reset()
        setNextValidLocalCoords(localSrcX, localSrcY, DEFAULT_SRC_DIRECTION_VALUE, 0)
        while (bufReaderIndex < bufWriterIndex) {
            val coord = validLocalCoords[bufReaderIndex++]
            currLocalX = coord ushr 16
            currLocalY = coord and 0xFFFF
            val x = currLocalX + baseX
            val y = currLocalY + baseY
            if (DefaultReachStrategy.reached(collision, x, y, z, target.x, target.y, target.width, target.height,
                    srcSize, target.rotation, target.shape, target.access)) {
                return true
            }
            val distance = getDistance(currLocalX, currLocalY) + 1
            if (distance > depthLimit) continue
            for (i in dx.indices) {
                val nextX = currLocalX + dx[i]
                val nextY = currLocalY + dy[i]
                if (nextX in 0..limit && nextY in 0..limit && getDirection(nextX, nextY) == 0 &&
                    steps.canTravel(z, x, y, dx[i], dy[i], srcSize, 0)) {
                    setNextValidLocalCoords(nextX, nextY, reverseDirection[i], distance)
                }
            }
        }
        return false
    }

    private fun findClosestApproachPoint(
        localDestX: Int,
        localDestY: Int,
        width: Int,
        length: Int,
    ): Boolean {
        var lowestCost = MAX_ALTERNATIVE_ROUTE_LOWEST_COST
        var maxAlternativePath = MAX_ALTERNATIVE_ROUTE_SEEK_RANGE
        val alternativeRouteRange = MAX_ALTERNATIVE_ROUTE_DISTANCE_FROM_DESTINATION
        val radiusX = localDestX - alternativeRouteRange..localDestX + alternativeRouteRange
        val radiusY = localDestY - alternativeRouteRange..localDestY + alternativeRouteRange
        val range = 0 until searchMapSize
        for (x in radiusX) {
            for (y in radiusY) {
                if (x !in range ||
                    y !in range ||
                    getDistance(x, y) >= MAX_ALTERNATIVE_ROUTE_SEEK_RANGE
                ) {
                    continue
                }

                val dx = if (x < localDestX) {
                    localDestX - x
                } else if (x > localDestX + width - 1) {
                    x - (width + localDestX - 1)
                } else {
                    0
                }

                val dy = if (y < localDestY) {
                    localDestY - y
                } else if (y > localDestY + length - 1) {
                    y - (localDestY + length - 1)
                } else {
                    0
                }
                val cost = dx * dx + dy * dy
                if (cost < lowestCost || (cost == lowestCost && maxAlternativePath > getDistance(x, y))) {
                    currLocalX = x
                    currLocalY = y
                    lowestCost = cost
                    maxAlternativePath = getDistance(x, y)
                }
            }
        }
        return lowestCost != MAX_ALTERNATIVE_ROUTE_LOWEST_COST
    }

    private fun reset() {
        graphInfo.fill(DEFAULT_DISTANCE_VALUE shl 7)
        bufReaderIndex = 0
        bufWriterIndex = 0
    }

    private fun setNextValidLocalCoords(localX: Int, localY: Int, direction: Int, distance: Int) {
        val pathIndex = (localY * searchMapSize) + localX
        val bitpacked = direction or (distance shl 7)
        graphInfo[pathIndex] = bitpacked
        validLocalCoords[bufWriterIndex] = (localX shl 16) or localY
        bufWriterIndex++
    }

    @Suppress("NOTHING_TO_INLINE")
    private inline fun getDistance(localX: Int, localY: Int): Int {
        val pathIndex = (localY * searchMapSize) + localX
        return graphInfo[pathIndex] ushr 7
    }

    @Suppress("NOTHING_TO_INLINE")
    private inline fun getDirection(localX: Int, localY: Int): Int {
        val pathIndex = (localY * searchMapSize) + localX
        return graphInfo[pathIndex] and 0x7F
    }

    private companion object {
        val FAILED_ROUTE = Route(ArrayDeque(), alternative = false, success = false)
        // Cardinal directions precede diagonals in the client route search order.
        val dx = intArrayOf(-1, 1, 0, 0, -1, 1, -1, 1)
        val dy = intArrayOf(0, 0, -1, 1, -1, -1, 1, 1)
        val reverseDirection = intArrayOf(
            DirectionFlag.EAST, DirectionFlag.WEST, DirectionFlag.NORTH, DirectionFlag.SOUTH,
            DirectionFlag.NORTH_EAST, DirectionFlag.NORTH_WEST, DirectionFlag.SOUTH_EAST, DirectionFlag.SOUTH_WEST
        )
    }
}
