package core.game.world.map.path

import core.ServerConstants
import core.api.utils.Vector
import core.game.world.map.Location
import core.game.world.map.path.bfs.PathFinder
import core.game.world.map.path.bfs.StepValidator
import kotlin.math.floor

class BfsPathfinder : Pathfinder() {
    private val searches = ThreadLocal<PathFinder>()

    override fun find(
        start: Location, moverSize: Int, dest: Location, sizeX: Int, sizeY: Int,
        rotation: Int, type: Int, walkingFlag: Int, near: Boolean, clipMaskSupplier: ClipMaskSupplier
    ): Path {
        if (start.z != dest.z) return Path()
        val vector = Vector.betweenLocs(start, dest)
        val distance = floor(vector.magnitude())
        val end = if (distance > ServerConstants.MAX_PATHFIND_DISTANCE) {
            if (distance >= TRUNCATION_LIMIT) {
                return Path().apply { isMoveNear = true }
            }
            start.transform(vector.normalized() * (ServerConstants.MAX_PATHFIND_DISTANCE - 1))
        } else dest
        // A region load or a custom supplier may request another route on this thread.
        val search = searches.get() ?: PathFinder()
        searches.set(null)
        val route = try {
            search.findPath(
                start.x, start.y, start.z,
                end.x, end.y, moverSize, sizeX, sizeY, rotation, routeShape(type, sizeX, sizeY),
                walkingFlag, near, clipMaskSupplier
            )
        } finally {
            searches.set(search)
        }
        val path = if (route.success) Path(route.coords) else Path()
        if (route.success && path.points.isNotEmpty()) {
            path.setStepValidation(start.z, StepValidator(clipMaskSupplier))
        }
        path.isSuccessful = route.success
        path.isMoveNear = route.alternative || (route.success && end != dest)
        return path
    }

    private companion object {
        const val TRUNCATION_LIMIT = 50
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
