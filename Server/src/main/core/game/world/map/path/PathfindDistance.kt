package core.game.world.map.path

import core.ServerConstants
import core.game.world.map.Location
import core.game.world.map.path.search.DEFAULT_SEARCH_MAP_SIZE
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sqrt

/**
 * Server movement distance policy within the local BFS search window.
 */
internal object PathfindDistance {
    private const val NPC_LIMIT = 14
    private const val SEARCH_RADIUS = DEFAULT_SEARCH_MAP_SIZE / 2

    fun limit(moverSize: Int, npc: Boolean = false): Int {
        val configured = ServerConstants.MAX_PATHFIND_DISTANCE.coerceIn(1, SEARCH_RADIUS - 1)
        val footprintLimit = (SEARCH_RADIUS - moverSize.coerceIn(1, SEARCH_RADIUS))
        return minOf(configured, footprintLimit, if (npc) NPC_LIMIT else configured)
    }

    /**
     * Returns a projected tile within the limit, or null if no truncation is needed.
     * Destinations on another plane must be rejected by the caller's movement rules.
     */
    fun truncate(origin: Location, destination: Location, limit: Int): Location? {
        if (origin.z != destination.z) return null
        val dx = destination.x.toDouble() - origin.x
        val dy = destination.y.toDouble() - origin.y
        val distance = hypot(dx, dy)
        if (distance <= limit) return null
        if (limit == 0) return origin
        val scale = limit / distance
        var stepX = (dx * scale).toInt()
        var stepY = (dy * scale).toInt()
        if (stepX == 0 && stepY == 0) {
            if (abs(dx) >= abs(dy)) stepX = dx.compareTo(0.0)
            else stepY = dy.compareTo(0.0)
        }
        return Location.create(origin.x + stepX, origin.y + stepY, origin.z)
    }

    fun squareRadius(moverSize: Int): Int = (limit(moverSize) / sqrt(2.0)).toInt()
}
