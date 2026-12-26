package core.game.world.map.path

import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.map.Point
import core.game.world.map.path.target.TargetStrategy

/**
 * Direct pursuit and projectile movement without detours.
 */
class DirectPathfinder(private val projectile: Boolean) : Pathfinder() {
    internal override fun route(
        start: Location, size: Int, end: Location, target: TargetStrategy,
        near: Boolean, clipMaskSupplier: ClipMaskSupplier
    ): Path {
        val path = Path()
        if (start.z != end.z || size < 1) return path
        if (projectile) {
            path.isSuccessful = ProjectileClipping.traceProjectilePath(start.x, start.y, start.z, end.x, end.y, size, path)
            path.isMoveNear = !path.isSuccessful && path.points.isNotEmpty()
            return path
        }

        val validator = LiveStepValidator(clipMaskSupplier)
        path.setStepValidation(start.z, validator)
        var x = start.x
        var y = start.y
        if (target.shape == -1 && target.width == 0 && target.height == 0) {
            if (ProjectileClipping.traceWalkingPath(x, y, start.z, end.x, end.y, validator, size, path)) {
                path.isSuccessful = true
                return path
            }
            // Try cardinal alternatives from the last traversable tile.
            path.points.peekLast()?.let { last ->
                x = last.x
                y = last.y
            }
        }
        while (!target.reached(clipMaskSupplier, x, y, start.z, end.x, end.y, size)) {
            val dx = end.x.compareTo(x)
            val dy = end.y.compareTo(y)
            if (dx == 0 && dy == 0) {
                path.isMoveNear = path.points.isNotEmpty()
                return path
            }
            // Prefer a cardinal approach to rectangular targets.
            val cardinalFirst = target.width != 0 && target.height != 0 && x + dx == end.x && y + dy == end.y
            val diagonal = dx != 0 && dy != 0
            var direction: Direction? = null
            val choices = if (diagonal) 3 else 1
            for (i in 0 until choices) {
                val choice = if (diagonal && cardinalFirst) 2 - i else i
                val stepX = if (choice == VERTICAL) 0 else dx
                val stepY = if (choice == HORIZONTAL) 0 else dy
                if (validator.canTravel(start.z, x, y, stepX, stepY, size, 0)) {
                    direction = Direction.getDirection(stepX, stepY)
                    break
                }
            }
            if (direction == null) {
                path.isMoveNear = path.points.isNotEmpty()
                return path
            }
            x += direction.stepX
            y += direction.stepY
            path.points.add(Point(x, y, direction))
        }
        path.isSuccessful = true
        return path
    }

    private companion object {
        const val HORIZONTAL = 1
        const val VERTICAL = 2
    }
}
