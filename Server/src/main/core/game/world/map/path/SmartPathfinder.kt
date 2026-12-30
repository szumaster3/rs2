package core.game.world.map.path

import core.game.world.map.Location
import core.game.world.map.Point
import core.game.world.map.path.target.TargetStrategy
import java.util.ArrayDeque

internal const val DEFAULT_SEARCH_MAP_SIZE = 128
private const val INITIAL_WAYPOINTS = 25
private const val MAX_WAYPOINTS = DEFAULT_SEARCH_MAP_SIZE * DEFAULT_SEARCH_MAP_SIZE
private const val CENTER = DEFAULT_SEARCH_MAP_SIZE / 2 + 1

class SmartPathfinder : Pathfinder() {
    override fun route(
        start: Location, size: Int, end: Location, target: TargetStrategy,
        near: Boolean, clipMaskSupplier: ClipMaskSupplier
    ): Path {
        if (start.z != end.z || size !in 1..(DEFAULT_SEARCH_MAP_SIZE / 2)) return Path()
        val truncated = PathRange.truncate(start, end, PathRange.limit(size))
        if (truncated != null && !near) return Path().apply { isMoveNear = true }
        val destination = truncated ?: end
        val geometry = if (truncated == null) target else TargetStrategy.tile
        val movementStrategy = CollisionStrategyProvider.movement(clipMaskSupplier, smart = true)
        var turns: ArrayDeque<Point>? = null
        val route = RegionClipping.query(
            clipMaskSupplier, start.z, start.x - CENTER, start.y - CENTER, CENTER * 2, CENTER * 2
        ) { map, level, baseX, baseY ->
            // A full deque may have lost its final turns. Retry against the same
            // collision data before reporting the endpoint to MovementPulse.
            val finder = map.finder
            fun search(limit: Int) = finder.findPath(
                level = level, srcX = start.x - baseX, srcZ = start.y - baseY,
                destX = destination.x - baseX, destZ = destination.y - baseY, srcSize = size,
                destWidth = geometry.width, destHeight = geometry.height,
                objRot = geometry.rotation,
                objShape = geometry.shape,
                moveNear = near, blockAccessFlags = geometry.access,
                maxWaypoints = limit,
                collision = movementStrategy
            )
            var limit = INITIAL_WAYPOINTS
            var result = search(limit)
            while (result.size == limit && limit < MAX_WAYPOINTS) {
                limit = minOf(limit * 4, MAX_WAYPOINTS)
                result = search(limit)
            }
            if (result.success) {
                turns = ArrayDeque<Point>(result.size).also { points ->
                    result.mapTo(points) { Point(baseX + it.x, baseY + it.z) }
                }
            }
            result
        }
        val path = if (route.success) {
            Path.fromWaypoints(start.x, start.y, checkNotNull(turns)).apply {
                setStepValidation(start.z, LiveStepValidator(clipMaskSupplier, movementStrategy))
            }
        } else Path()
        path.isSuccessful = route.success
        path.isMoveNear = route.alternative || truncated != null
        return path
    }
}
