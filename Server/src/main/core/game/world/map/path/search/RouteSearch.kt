/*
 * Based on rsmod pathfinder (c) 2020 RS Mod, ISC License.
 * Permission to use, copy, modify, and/or distribute this software for any purpose
 * with or without fee is hereby granted, provided that the above copyright notice
 * and this permission notice appear in all copies.
 */
@file:Suppress("DuplicatedCode")

package core.game.world.map.path.search

import core.game.world.map.Point
import core.game.world.map.path.clip.SearchCollision
import core.game.world.map.path.ClipMaskSupplier
import core.game.world.map.path.clip.CollisionStrategy
import core.game.world.map.path.clip.ClipStrategies
import core.game.world.map.path.reach.InteractionStrategy
import core.game.world.map.path.reach.DefaultInteractionStrategy
import core.game.world.map.path.clip.MovementClipping
import java.util.ArrayDeque

internal const val DEFAULT_SEARCH_MAP_SIZE = 128
private const val SEARCH_MAP_SHIFT = 7
private const val SEARCH_MAP_MASK = DEFAULT_SEARCH_MAP_SIZE - 1
private const val SEARCH_MAP_CENTER = DEFAULT_SEARCH_MAP_SIZE / 2
private const val DEFAULT_DISTANCE_VALUE = 999
private const val DEFAULT_SRC_DIRECTION_VALUE = 99
private const val MAX_ALTERNATIVE_ROUTE_LOWEST_COST = 1000
private const val MAX_ALTERNATIVE_ROUTE_SEEK_RANGE = 100
private const val MAX_ALTERNATIVE_ROUTE_DISTANCE_FROM_DESTINATION = 10

/**
 * Searches the local collision map for a route using breadth-first traversal.
 */
internal class BfsSearch(private val useRouteBlockerFlags: Boolean = false) {
    private val searchMapSize = DEFAULT_SEARCH_MAP_SIZE
    private val graphInfo = IntArray(searchMapSize * searchMapSize)
    // Each tile is enqueued at most once.
    private val validLocalCoords = IntArray(graphInfo.size)
    private var bufReaderIndex = 0
    private var bufWriterIndex = 0
    private var frontierIndex = -1
    private var currLocalX = 0
    private var currLocalY = 0

    fun findPath(
        srcX: Int, srcY: Int, z: Int, destX: Int, destY: Int,
        srcSize: Int, destWidth: Int, destHeight: Int, rotation: Int, shape: Int,
        accessBitMask: Int, moveNear: Boolean, flags: ClipMaskSupplier,
        maxTurns: Int = 25, collisionStrategy: CollisionStrategy = ClipStrategies.Normal,
        interactionStrategy: InteractionStrategy = DefaultInteractionStrategy
    ): Route {
        require(maxTurns > 0)
        if (srcSize !in 1..SEARCH_MAP_CENTER) return FAILED_ROUTE
        val localSrcX = SEARCH_MAP_CENTER
        val localSrcY = SEARCH_MAP_CENTER
        val baseX = srcX - localSrcX
        val baseY = srcY - localSrcY
        val pathFound = search(srcX, srcY, z, destX, destY, srcSize, destWidth, destHeight,
            rotation, shape, accessBitMask, flags, collisionStrategy, interactionStrategy)
        if (!pathFound && (!moveNear ||
                !findClosestApproachPoint(destX - baseX, destY - baseY, destWidth, destHeight))) {
            return FAILED_ROUTE
        }
        val coordinates = ArrayDeque<Point>()
        var previousDirection = -1
        while (currLocalX != localSrcX || currLocalY != localSrcY) {
            val direction = getDirection(currLocalX, currLocalY)
            if (previousDirection != direction) {
                if (coordinates.size >= maxTurns) coordinates.removeLast()
                coordinates.addFirst(Point(currLocalX + baseX, currLocalY + baseY))
                previousDirection = direction
            }
            if (direction and DirectionMask.EAST != 0) currLocalX++
            if (direction and DirectionMask.WEST != 0) currLocalX--
            if (direction and DirectionMask.NORTH != 0) currLocalY++
            if (direction and DirectionMask.SOUTH != 0) currLocalY--
        }
        return Route(coordinates, alternative = !pathFound, success = true)
    }

    /**
     * Checks exact reachability without reconstructing the route.
     */
    fun canReach(
        srcX: Int, srcY: Int, z: Int, destX: Int, destY: Int,
        srcSize: Int, destWidth: Int, destHeight: Int, rotation: Int, shape: Int,
        accessBitMask: Int, flags: ClipMaskSupplier,
        collisionStrategy: CollisionStrategy = ClipStrategies.Normal,
        interactionStrategy: InteractionStrategy = DefaultInteractionStrategy
    ): Boolean {
        if (srcSize !in 1..SEARCH_MAP_CENTER) return false
        return search(srcX, srcY, z, destX, destY, srcSize, destWidth, destHeight,
            rotation, shape, accessBitMask, flags, collisionStrategy, interactionStrategy)
    }

    private fun search(
        srcX: Int, srcY: Int, z: Int, destX: Int, destY: Int,
        srcSize: Int, destWidth: Int, destHeight: Int, rotation: Int, shape: Int,
        accessBitMask: Int, flags: ClipMaskSupplier, collisionStrategy: CollisionStrategy,
        interactionStrategy: InteractionStrategy
    ): Boolean {
        val movementStrategy = if (useRouteBlockerFlags) ClipStrategies.withRouteBlockers(collisionStrategy) else collisionStrategy
        val localSrcX = SEARCH_MAP_CENTER
        val localSrcY = SEARCH_MAP_CENTER
        val baseX = srcX - localSrcX
        val baseY = srcY - localSrcY
        val limit = searchMapSize - srcSize
        // Every tile reachable in d steps lies in this square. If this pass succeeds,
        // it has visited the same nodes in the same order as an unrestricted BFS.
        val directDistance = maxOf(kotlin.math.abs(destX - srcX), kotlin.math.abs(destY - srcY))
        val radius = directDistance + 2
        val searchRadius = maxOf(localSrcX, localSrcY, limit - localSrcX, limit - localSrcY)
        val depth = if (radius >= searchRadius) graphInfo.size else radius
        val target = Target(destX, destY, destWidth, destHeight, rotation, shape, accessBitMask)
        fun search(depthLimit: Int, resume: Boolean = false): Boolean {
            collision.prepare(flags, z, baseX, baseY, localSrcX, localSrcY, srcSize, depthLimit)
            return when (srcSize) {
                1 -> expand(localSrcX, localSrcY, baseX, baseY, z, 1, target, depthLimit, interactionStrategy, resume) { x, y, direction ->
                    steps.canTravel1(z, x, y, direction, 0, movementStrategy)
                }
                2 -> expand(localSrcX, localSrcY, baseX, baseY, z, 2, target, depthLimit, interactionStrategy, resume) { x, y, direction ->
                    steps.canTravel2(z, x, y, direction, 0, movementStrategy)
                }
                else -> expand(localSrcX, localSrcY, baseX, baseY, z, srcSize, target, depthLimit, interactionStrategy, resume) { x, y, direction ->
                    steps.canTravelN(z, x, y, direction, srcSize, 0, movementStrategy)
                }
            }
        }
        collision.reset()
        var pathFound = search(depth)
        if (!pathFound && depth < graphInfo.size) {
            // The default reach rules only inspect the mover footprint and its border.
            // Its first pass can resume at the depth frontier instead of repeating visited tiles.
            val resume = interactionStrategy === DefaultInteractionStrategy && (
                movementStrategy === ClipStrategies.Normal || movementStrategy === ClipStrategies.RouteBlocker ||
                    movementStrategy === ClipStrategies.Blocked || movementStrategy === ClipStrategies.Fly ||
                    movementStrategy === ClipStrategies.Indoors || movementStrategy === ClipStrategies.Outdoors ||
                    movementStrategy === ClipStrategies.RouteMovement
                )
            pathFound = search(graphInfo.size, resume = resume)
        }
        return pathFound
    }

    private val collision = SearchCollision()
    private val steps = MovementClipping(collision)

    private class Target(val x: Int, val y: Int, val width: Int, val height: Int,
                         val rotation: Int, val shape: Int, val access: Int)

    private inline fun expand(
        localSrcX: Int, localSrcY: Int, baseX: Int, baseY: Int, z: Int,
        srcSize: Int, target: Target, depthLimit: Int,
        interactionStrategy: InteractionStrategy, resume: Boolean, canTravel: (x: Int, y: Int, direction: Int) -> Boolean
    ): Boolean {
        val limit = searchMapSize - srcSize
        if (resume) {
            if (frontierIndex == -1) return false
            bufReaderIndex = frontierIndex
        } else {
            reset()
            setNextValidLocalCoords(index(localSrcX, localSrcY), DEFAULT_SRC_DIRECTION_VALUE, 0)
        }
        frontierIndex = -1
        val exactTile = interactionStrategy === DefaultInteractionStrategy && target.shape == -1
        while (bufReaderIndex < bufWriterIndex) {
            val coord = validLocalCoords[bufReaderIndex++]
            currLocalX = coord ushr SEARCH_MAP_SHIFT
            currLocalY = coord and SEARCH_MAP_MASK
            val x = currLocalX + baseX
            val y = currLocalY + baseY
            if (if (exactTile) x == target.x && y == target.y else
                    interactionStrategy.reached(collision, x, y, z, target.x, target.y, target.width, target.height,
                        srcSize, target.rotation, target.shape, target.access)) {
                return true
            }
            val distance = (graphInfo[coord] ushr 7) + 1
            if (distance > depthLimit) {
                if (frontierIndex == -1) frontierIndex = bufReaderIndex - 1
                continue
            }
            // Cardinal directions precede diagonals in the client route search order.
            val west = currLocalX > 0
            val east = currLocalX < limit
            val south = currLocalY > 0
            val north = currLocalY < limit
            if (west) visit(coord - searchMapSize, DirectionMask.EAST, distance) { canTravel(x, y, 0) }
            if (east) visit(coord + searchMapSize, DirectionMask.WEST, distance) { canTravel(x, y, 1) }
            if (south) visit(coord - 1, DirectionMask.NORTH, distance) { canTravel(x, y, 2) }
            if (north) visit(coord + 1, DirectionMask.SOUTH, distance) { canTravel(x, y, 3) }
            if (west && south) visit(coord - searchMapSize - 1, DirectionMask.NORTH_EAST, distance) { canTravel(x, y, 4) }
            if (east && south) visit(coord + searchMapSize - 1, DirectionMask.NORTH_WEST, distance) { canTravel(x, y, 5) }
            if (west && north) visit(coord - searchMapSize + 1, DirectionMask.SOUTH_EAST, distance) { canTravel(x, y, 6) }
            if (east && north) visit(coord + searchMapSize + 1, DirectionMask.SOUTH_WEST, distance) { canTravel(x, y, 7) }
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

    private inline fun visit(index: Int, direction: Int, distance: Int, canTravel: () -> Boolean) {
        if (graphInfo[index] and 0x7F == 0 && canTravel()) {
            setNextValidLocalCoords(index, direction, distance)
        }
    }

    private fun setNextValidLocalCoords(index: Int, direction: Int, distance: Int) {
        graphInfo[index] = direction or (distance shl 7)
        validLocalCoords[bufWriterIndex++] = index
    }

    private fun index(localX: Int, localY: Int): Int = (localX shl SEARCH_MAP_SHIFT) or localY

    private fun getDistance(localX: Int, localY: Int): Int = graphInfo[index(localX, localY)] ushr 7

    private fun getDirection(localX: Int, localY: Int): Int = graphInfo[index(localX, localY)] and 0x7F

    private companion object {
        val FAILED_ROUTE = Route(ArrayDeque(), alternative = false, success = false)
    }
}
