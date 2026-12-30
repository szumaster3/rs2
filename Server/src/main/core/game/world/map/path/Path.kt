package core.game.world.map.path

import core.game.interaction.MovementPulse
import core.game.node.entity.Entity
import core.game.node.entity.impl.WalkingQueue
import core.game.world.map.Point
import java.util.ArrayDeque
import java.util.Deque
import kotlin.math.abs

/**
 * A route represented by waypoints or explicit walking steps.
 *
 * @author Emperor
 */
class Path @JvmOverloads constructor(points: Deque<Point> = ArrayDeque()) {
    var isSuccessful = false
    var isMoveNear = false
    private var explicitPoints = points
    private var waypoints: Deque<Point>? = null
    private var startX = 0
    private var startY = 0
    private var originMarker: Point? = null
    private var stepValidation: StepValidation? = null

    /**
     * Returns mutable tile-by-tile coordinates for consumers that inspect or edit the route.
     */
    var points: Deque<Point>
        get() {
            val turns = waypoints ?: return explicitPoints
            val expanded = ArrayDeque<Point>()
            var x = startX
            var y = startY
            for (turn in turns) {
                forEachLeg(turn.x - x, turn.y - y) { dx, dy, length ->
                    repeat(length) {
                        x += dx
                        y += dy
                        expanded.add(if (x == turn.x && y == turn.y) turn else Point(x, y))
                    }
                }
            }
            originMarker?.let { expanded.add(it) }
            explicitPoints = expanded
            waypoints = null
            return expanded
        }
        set(value) {
            explicitPoints = value
            waypoints = null
            originMarker = null
        }

    /**
     * The last reachable tile, including the origin of a successful zero-length route.
     */
    val lastPoint: Point?
        get() {
            val turns = waypoints ?: return explicitPoints.peekLast()
            return turns.peekLast() ?: originMarker
        }

    /**
     * The number of tiles traversed by a waypoint route, or explicit points for a direct route.
     */
    val stepCount: Int
        get() {
            val turns = waypoints ?: return explicitPoints.size -
                if (originMarker != null && explicitPoints.peekFirst() === originMarker) 1 else 0
            var x = startX
            var y = startY
            var count = 0
            for (turn in turns) {
                count += maxOf(abs(turn.x - x), abs(turn.y - y))
                x = turn.x
                y = turn.y
            }
            return count
        }

    fun setStepValidation(plane: Int, validator: LiveStepValidator) {
        stepValidation = StepValidation(plane, validator)
    }

    fun getStepValidation(): StepValidation? = stepValidation

    /**
     * Rechecks queued steps using the live collision rules of the route.
     */
    class StepValidation internal constructor(
        private val plane: Int,
        private val validator: LiveStepValidator
    ) {
        private var movement: MovementPulse? = null

        fun bindMovement(movement: MovementPulse) {
            this.movement = movement
        }

        fun notifyBlocked(entityBlocked: Boolean) {
            movement?.onPathBlocked(this, entityBlocked)
        }

        fun canTravel(level: Int, x: Int, y: Int, step: Point, size: Int): Boolean =
            canTravel(level, x, y, step.x, step.y, step.diffX, step.diffY, size)

        internal fun canTravel(level: Int, x: Int, y: Int, destX: Int, destY: Int, dx: Int, dy: Int, size: Int): Boolean {
            return level == plane && size > 0 && dx in -1..1 && dy in -1..1 &&
                (dx != 0 || dy != 0) && x + dx == destX && y + dy == destY &&
                validator.canTravel(plane, x, y, dx, dy, size, 0)
        }
    }

    /**
     * Scripted walks deliberately bypass live blocking, e.g. cutscene choreography.
     */
    fun walk(entity: Entity) {
        if (!entity.locks.isMovementLocked()) entity.walkingQueue.replaceRoute(this, validate = false)
    }

    fun walkValidated(entity: Entity) {
        if (!entity.locks.isMovementLocked()) entity.walkingQueue.replaceRoute(this)
    }

    /**
     * Queues the route's segments directly when their origin matches the queue tail.
     * Debug drawing and routes starting elsewhere use individual tiles.
     */
    fun appendTo(queue: WalkingQueue, validation: StepValidation?, drawTiles: Boolean) {
        val turns = waypoints
        val segments = if (!drawTiles && turns != null && queue.endsAt(startX, startY)) turns else points
        for (point in segments) queue.addPath(point.x, point.y, validation)
    }

    companion object {
        internal fun fromWaypoints(x: Int, y: Int, turns: Deque<Point>): Path = Path().apply {
            startX = x
            startY = y
            waypoints = turns
            if (turns.isEmpty()) originMarker = Point(x, y)
        }
    }
}

/**
 * A segment walks diagonally first, then finishes on its longer axis.
 */
internal inline fun forEachLeg(dx: Int, dy: Int, visit: (Int, Int, Int) -> Unit) {
    val width = abs(dx)
    val height = abs(dy)
    val diagonal = minOf(width, height)
    val stepX = dx.compareTo(0)
    val stepY = dy.compareTo(0)
    if (diagonal > 0) visit(stepX, stepY, diagonal)
    if (width > height) visit(stepX, 0, width - height)
    if (height > width) visit(0, stepY, height - width)
}
