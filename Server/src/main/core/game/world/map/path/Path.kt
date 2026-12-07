package core.game.world.map.path

import core.game.interaction.MovementPulse
import core.game.node.entity.Entity
import core.game.node.entity.impl.WalkingQueue
import core.game.world.map.Point
import core.game.world.map.path.bfs.StepValidator
import core.game.world.map.path.bfs.collision.CollisionStrategies
import core.game.world.map.path.bfs.collision.CollisionStrategy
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
                while (x != turn.x || y != turn.y) {
                    x += turn.x.compareTo(x)
                    y += turn.y.compareTo(y)
                    expanded.add(if (x == turn.x && y == turn.y) turn else Point(x, y))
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

    @JvmOverloads
    fun setStepValidation(plane: Int, validator: StepValidator, collision: CollisionStrategy = CollisionStrategies.Normal) {
        stepValidation = StepValidation(plane, validator, collision)
    }

    fun getStepValidation(): StepValidation? = stepValidation

    /**
     * Rechecks queued steps using the live collision rules of the route.
     */
    class StepValidation internal constructor(
        private val plane: Int,
        private val validator: StepValidator,
        private val collision: CollisionStrategy
    ) {
        private var movement: MovementPulse? = null

        fun bindMovement(movement: MovementPulse) {
            this.movement = movement
        }

        fun notifyBlocked(entityBlocked: Boolean) {
            movement?.onPathBlocked(this, entityBlocked)
        }

        fun canTravel(level: Int, x: Int, y: Int, step: Point, size: Int): Boolean {
            val dx = step.diffX
            val dy = step.diffY
            return level == plane && size > 0 && dx in -1..1 && dy in -1..1 &&
                (dx != 0 || dy != 0) && x + dx == step.x && y + dy == step.y &&
                validator.canTravel(plane, x, y, dx, dy, size, 0, collision)
        }
    }

    fun walk(entity: Entity) = walk(entity, null)

    fun walkValidated(entity: Entity) = walk(entity, stepValidation)

    private fun walk(entity: Entity, validation: StepValidation?) {
        if (entity.locks.isMovementLocked()) return
        val queue = entity.walkingQueue
        queue.reset()
        appendTo(queue, validation, entity.getAttribute("routedraw", false))
    }

    /**
     * Queues the route's segments directly when their origin matches the queue tail.
     * Debug drawing and routes starting elsewhere use individual tiles.
     */
    fun appendTo(queue: WalkingQueue, validation: StepValidation?, drawTiles: Boolean) {
        val tail = queue.queue.peekLast()
        val turns = waypoints
        val segments = if (!drawTiles && turns != null && tail != null && tail.x == startX && tail.y == startY) turns else points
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
