package core.game.world.map.path

import core.game.world.map.Location
import core.game.world.map.path.search.DEFAULT_SEARCH_MAP_SIZE
import core.game.world.map.path.search.BfsSearch
import core.game.world.map.path.clip.MovementClipping
import core.game.world.map.path.clip.routeCollisionStrategy
import core.game.world.map.path.clip.routeMovementStrategy
import kotlin.math.hypot

class BfsPathfinder : Pathfinder() {
    private val searches = ThreadLocal<BfsSearch>()

    override fun find(
        start: Location, moverSize: Int, dest: Location, sizeX: Int, sizeY: Int,
        rotation: Int, type: Int, walkingFlag: Int, near: Boolean, clipMaskSupplier: ClipMaskSupplier
    ): Path {
        if (start.z != dest.z || moverSize !in 1..(DEFAULT_SEARCH_MAP_SIZE / 2)) return Path()
        val truncated = PathfindDistance.truncate(start, dest, PathfindDistance.limit(moverSize))
        if (truncated != null && !near) return Path().apply { isMoveNear = true }
        val end = truncated ?: dest
        val partial = truncated != null
        val route = withSearch { search ->
            search.findPath(
                start.x, start.y, start.z,
                end.x, end.y, moverSize,
                if (partial) 0 else sizeX, if (partial) 0 else sizeY,
                if (partial) 0 else rotation, if (partial) EXACT_TILE else routeShape(type, sizeX, sizeY),
                if (partial) 0 else walkingFlag, near, clipMaskSupplier, maxTurns = Int.MAX_VALUE,
                collisionStrategy = clipMaskSupplier.routeCollisionStrategy()
            )
        }
        val path = if (route.success) {
            Path.fromWaypoints(start.x, start.y, route.coords).apply {
                setStepValidation(start.z, MovementClipping(clipMaskSupplier), clipMaskSupplier.routeMovementStrategy())
            }
        } else Path()
        path.isSuccessful = route.success
        path.isMoveNear = route.alternative || partial
        return path
    }

    /**
     * Checks whether the same exact route search can reach the target.
     */
    internal fun canReach(
        start: Location, moverSize: Int, dest: Location, sizeX: Int, sizeY: Int,
        rotation: Int, type: Int, walkingFlag: Int, clipMaskSupplier: ClipMaskSupplier
    ): Boolean {
        if (start.z != dest.z || moverSize !in 1..(DEFAULT_SEARCH_MAP_SIZE / 2)) return false
        val distance = hypot(dest.x.toDouble() - start.x, dest.y.toDouble() - start.y)
        if (distance > PathfindDistance.limit(moverSize)) return false
        return withSearch { search ->
            search.canReach(
                start.x, start.y, start.z, dest.x, dest.y, moverSize, sizeX, sizeY,
                rotation, routeShape(type, sizeX, sizeY), walkingFlag, clipMaskSupplier,
                collisionStrategy = clipMaskSupplier.routeCollisionStrategy()
            )
        }
    }

    private inline fun <T> withSearch(action: (BfsSearch) -> T): T {
        // A region load or a custom supplier may request another route on this thread.
        val search = searches.get() ?: BfsSearch()
        searches.set(null)
        return try {
            action(search)
        } finally {
            searches.set(search)
        }
    }
}

internal fun routeShape(type: Int, width: Int, height: Int): Int = when {
    type == Pathfinder.ENTITY_TARGET_TYPE -> EXCLUSIVE_RECTANGULAR_TARGET
    type != 0 -> type - 1 // The SRC facade encodes scenery shapes as shape + 1.
    width > 0 && height > 0 -> RECTANGULAR_TARGET
    else -> EXACT_TILE
}

private const val EXCLUSIVE_RECTANGULAR_TARGET = -2
private const val RECTANGULAR_TARGET = 10
private const val EXACT_TILE = -1
