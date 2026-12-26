package core

import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.map.Point
import core.game.world.map.path.ClipMaskSupplier
import core.game.world.map.path.Path
import core.game.world.map.path.Pathfinder
import core.game.world.map.path.LiveStepValidator
import org.rsmod.game.pathfinder.flag.CollisionFlag
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class PathfindingRegressionTests {
    private val start = Location.create(3200, 3200, 0)
    private val destination = start.transform(4, 0, 0)
    private val clearFlags = ClipMaskSupplier { _, _, _ -> 0 }

    @Test
    fun rsmodDetoursButDirectMovementStopsAtAnObstruction() {
        val blockedX = start.x + 2
        val flags = ClipMaskSupplier { _, x, y ->
            if (x == blockedX && y == start.y) CollisionFlag.OBJECT else 0
        }
        val smart = Pathfinder.SMART.find(start, 1, destination, 0, 0, 0, 0, 0, false, flags)
        val direct = Pathfinder.DIRECT.find(start, 1, destination, 0, 0, 0, 0, 0, false, flags)

        assertTrue(smart.isSuccessful)
        assertFalse(smart.isMoveNear)
        assertEquals(destination.x, smart.points.last.x)
        assertEquals(destination.y, smart.points.last.y)
        assertTrue(smart.points.none { it.x == blockedX && it.y == start.y })
        assertFalse(direct.isSuccessful)
        assertTrue(direct.isMoveNear)
        assertEquals(start.x + 1, direct.points.last.x)
        assertEquals(start.y, direct.points.last.y)
    }

    @Test
    fun windingRouteKeepsItsEndpointBeyondTheInitialWaypointLimit() {
        // Fourteen alternating gates require more than 25 changes of direction.
        val flags = ClipMaskSupplier { _, x, y ->
            val dx = x - start.x
            val dy = y - start.y
            when {
                dx !in 0..28 || dy !in 0..3 -> CollisionFlag.OBJECT
                dx % 2 == 0 -> 0
                dy == (if (dx % 4 == 1) 3 else 0) -> 0
                else -> CollisionFlag.OBJECT
            }
        }
        val goal = start.transform(28, 0, 0)
        val route = Pathfinder.SMART.find(start, 1, goal, 0, 0, 0, 0, 0, false, flags)
        assertTrue(route.isSuccessful)
        assertFalse(route.isMoveNear)
        assertEquals(goal.x, route.lastPoint?.x)
        assertEquals(goal.y, route.lastPoint?.y)
        assertEquals(70, route.stepCount)
        assertTrue(route.points.all { flags.getClippingFlag(0, it.x, it.y) == 0 })
    }

    @Test
    fun rsmodSnapshotIsRefreshedBetweenSearches() {
        var blocked = false
        val flags = ClipMaskSupplier { _, x, _ ->
            if (blocked && x == destination.x) CollisionFlag.OBJECT else 0
        }
        assertTrue(Pathfinder.SMART.find(start, 1, destination, 0, 0, 0, 0, 0, false, flags).isSuccessful)
        blocked = true
        assertFalse(Pathfinder.SMART.find(start, 1, destination, 0, 0, 0, 0, 0, false, flags).isSuccessful)
        blocked = false
        assertTrue(Pathfinder.SMART.find(start, 1, destination, 0, 0, 0, 0, 0, false, flags).isSuccessful)
    }

    @Test
    fun diagonalStepChecksBothAdjacentTiles() {
        val sideTiles = listOf(start.transform(1, 0, 0), start.transform(0, 1, 0))
        assertTrue(LiveStepValidator(clearFlags).canTravel(0, start.x, start.y, 1, 1, 1, 0))
        for (blocked in sideTiles) {
            val flags = ClipMaskSupplier { _, x, y ->
                if (x == blocked.x && y == blocked.y) CollisionFlag.OBJECT else 0
            }
            assertFalse(LiveStepValidator(flags).canTravel(0, start.x, start.y, 1, 1, 1, 0))
        }
    }

    @Test
    fun movementChecksEntireLeadingEdgeForLargeEntities() {
        val flags = ClipMaskSupplier { _, x, y ->
            if (x == start.x + 3 && y == start.y + 1) CollisionFlag.OBJECT else 0
        }
        val validator = LiveStepValidator(flags)
        assertTrue(validator.canTravel(0, start.x, start.y, 1, 0, 1, 0))
        assertFalse(validator.canTravel(0, start.x, start.y, 1, 0, 3, 0))
    }

    @Test
    fun plannedStepsUseOriginalLiveSupplierAndRejectStaleCoordinates() {
        var blocked = false
        val flags = ClipMaskSupplier { _, x, y ->
            if (blocked && x == start.x + 1 && y == start.y) CollisionFlag.OBJECT else 0
        }
        val path: Path = Pathfinder.SMART.find(start, 1, destination, 0, 0, 0, 0, 0, false, flags)
        assertTrue(path.isSuccessful)
        val validation = requireNotNull(path.getStepValidation())
        val step = Point(start.x + 1, start.y, Direction.EAST, 1, 0)
        assertTrue(validation.canTravel(0, start.x, start.y, step, 1))
        assertFalse(validation.canTravel(1, start.x, start.y, step, 1))
        assertFalse(validation.canTravel(0, start.x - 1, start.y, step, 1))
        blocked = true
        assertFalse(validation.canTravel(0, start.x, start.y, step, 1))
        blocked = false
        assertTrue(validation.canTravel(0, start.x, start.y, step, 1))
    }

    @Test
    fun pathfindersRejectCrossPlaneRoutes() {
        for (finder in listOf(Pathfinder.SMART, Pathfinder.DIRECT, Pathfinder.PROJECTILE_MOVEMENT)) {
            val path: Path = finder.find(start, 1, destination.transform(0, 0, 1), 0, 0, 0, 0, 0, false, clearFlags)
            assertFalse(path.isSuccessful)
            assertTrue(path.points.isEmpty())
            assertNull(path.getStepValidation())
        }
    }
}
