package core.game.world.map.path

import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.map.Point
import core.game.world.map.path.clip.LineOfSight
import core.game.world.map.path.clip.MovementClipping
import core.game.world.map.path.reach.DefaultInteractionStrategy

/**
 * Direct pursuit and projectile movement without a BFS detour.
 */
class DumbPathfinder(private val projectile: Boolean) : Pathfinder() {
    override fun find(
        start: Location, size: Int, end: Location, sizeX: Int, sizeY: Int,
        rotation: Int, type: Int, walkingFlag: Int, near: Boolean, clipMaskSupplier: ClipMaskSupplier
    ): Path {
        val path = Path()
        if (start.z != end.z || size < 1) return path
        if (projectile) {
            path.isSuccessful = LineOfSight.traceProjectilePath(start.x, start.y, start.z, end.x, end.y, size, path)
            path.isMoveNear = !path.isSuccessful && path.points.isNotEmpty()
            return path
        }

        val validator = MovementClipping(clipMaskSupplier)
        path.setStepValidation(start.z, validator)
        val shape = routeShape(type, sizeX, sizeY)
        var x = start.x
        var y = start.y
        if (type == 0 && sizeX == 0 && sizeY == 0) {
            if (LineOfSight.traceWalkingPath(x, y, start.z, end.x, end.y, validator, size, path)) {
                path.isSuccessful = true
                return path
            }
            // Try cardinal alternatives from the last traversable tile.
            path.points.peekLast()?.let { last ->
                x = last.x
                y = last.y
            }
        }
        while (!DefaultInteractionStrategy.reached(
                clipMaskSupplier, x, y, start.z, end.x, end.y,
                sizeX, sizeY, size, rotation, shape, walkingFlag
            )
        ) {
            val dx = end.x.compareTo(x)
            val dy = end.y.compareTo(y)
            if (dx == 0 && dy == 0) {
                path.isMoveNear = path.points.isNotEmpty()
                return path
            }
            // Prefer a cardinal approach to rectangular targets.
            val cardinalFirst = sizeX != 0 && sizeY != 0 && x + dx == end.x && y + dy == end.y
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
