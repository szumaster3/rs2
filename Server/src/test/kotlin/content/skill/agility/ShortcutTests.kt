package content.global.skill.agility.shortcuts

import content.global.skill.agility.shortcuts.data.BalanceLog
import content.global.skill.agility.shortcuts.data.BasaltPath
import content.global.skill.agility.shortcuts.data.Railing
import content.global.skill.agility.shortcuts.data.RunningJump
import content.global.skill.agility.shortcuts.data.SteppingStone
import content.global.skill.agility.shortcuts.data.StileOrientation
import content.global.skill.agility.shortcuts.listeners.barriers.StileListener
import core.game.world.map.Direction
import core.game.world.map.Location
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

class ShortcutTests {
    @Test fun runningJumpsShouldLandOnTheCorrectSideOfEachBoundary() {
        val north = RunningJump.VARROCK.route(Location(3240, 3334, 0))
        val south = RunningJump.VARROCK.route(Location(3240, 3335, 0))
        Assertions.assertEquals(Location(3240, 3333, 0), north.takeoff)
        Assertions.assertEquals(Location(3240, 3335, 0), north.end)
        Assertions.assertEquals(Location(3240, 3336, 0), south.takeoff)
        Assertions.assertEquals(Location(3240, 3334, 0), south.end)

        val east = RunningJump.TAVERLEY.route(Location(2879, 9813, 0))
        val west = RunningJump.TAVERLEY.route(Location(2880, 9813, 0))
        Assertions.assertEquals(Location(2879, 9813, 0), east.takeoff)
        Assertions.assertEquals(east.takeoff, west.takeoff)
        Assertions.assertEquals(Location(2881, 9813, 0), east.end)
        Assertions.assertEquals(Location(2877, 9813, 0), west.end)
    }

    @Test fun railingsShouldCrossAlongTheirOwnAxis() {
        Assertions.assertEquals(Direction.EAST, Railing.DRAYNOR.direction(Location(3085, 0, 0)))
        Assertions.assertEquals(Direction.WEST, Railing.DRAYNOR.direction(Location(3086, 0, 0)))
        Assertions.assertEquals(Direction.EAST, Railing.MCGRUBOR.direction(Location(2661, 0, 0)))
        Assertions.assertEquals(Direction.WEST, Railing.MCGRUBOR.direction(Location(2662, 0, 0)))
        Assertions.assertEquals(Direction.NORTH, Railing.GNOME_VILLAGE.direction(Location(0, 3160, 0)))
        Assertions.assertEquals(Direction.SOUTH, Railing.GNOME_VILLAGE.direction(Location(0, 3161, 0)))
    }

    @Test fun logCrossingsShouldPreserveEndpointsAndMidpointTieBreaking() {
        for (log in BalanceLog.values()) {
            Assertions.assertEquals(log.start, log.entrance(log.start))
            Assertions.assertEquals(log.end, log.entrance(log.end))
            Assertions.assertEquals(log.end, log.destination(log.start))
            Assertions.assertEquals(log.start, log.destination(log.end))
        }
        val log = BalanceLog.LOG_2332
        val middle = Location(2908, 3049, 0)
        Assertions.assertEquals(log.end, log.entrance(middle))
        Assertions.assertEquals(log.end, log.destination(middle))
    }

    @Test fun steppingStonesShouldOnlyConnectTheirOwnEndpoints() {
        for (stone in SteppingStone.values()) {
            Assertions.assertEquals(stone.end, stone.destination(stone.start))
            Assertions.assertEquals(stone.start, stone.destination(stone.end))
            Assertions.assertNull(stone.destination(stone.start.transform(1, 1, 0)))
        }
    }

    @Test fun basaltPathsShouldHaveDistinctIdsAndReverseRoutes() {
        val paths = BasaltPath.values()
        Assertions.assertEquals(10, paths.map { it.id }.distinct().size)
        for (path in paths) {
            Assertions.assertEquals(1, paths.count { it.from == path.to && it.to == path.from })
        }
    }

    @Test fun stileGetInteractionLocShouldReturnCorrectLoc() {
        data class StileTestData(
            val playerLoc: Location,
            val expectedLoc: Location,
            val stileLoc: Location,
            val stileOrientation: StileOrientation,
        )
        val testData =
            arrayOf(
                // Horizontal
                StileTestData(
                    Location.create(3044, 3308, 0),
                    Location.create(3045, 3305, 0),
                    Location.create(3043, 3305, 0),
                    StileOrientation.HORIZONTAL,
                ),
                StileTestData(
                    Location.create(3048, 3303, 0),
                    Location.create(3045, 3305, 0),
                    Location.create(3043, 3305, 0),
                    StileOrientation.HORIZONTAL,
                ),
                StileTestData(
                    Location.create(3043, 3307, 0),
                    Location.create(3042, 3305, 0),
                    Location.create(3043, 3305, 0),
                    StileOrientation.HORIZONTAL,
                ),
                StileTestData(
                    Location.create(3039, 3301, 0),
                    Location.create(3042, 3305, 0),
                    Location.create(3043, 3305, 0),
                    StileOrientation.HORIZONTAL,
                ),
                // Vertical
                StileTestData(
                    Location.create(3203, 3276, 0),
                    Location.create(3197, 3275, 0),
                    Location.create(3197, 3276, 0),
                    StileOrientation.VERTICAL,
                ),
                StileTestData(
                    Location.create(3195, 3274, 0),
                    Location.create(3197, 3275, 0),
                    Location.create(3197, 3276, 0),
                    StileOrientation.VERTICAL,
                ),
                StileTestData(
                    Location.create(3191, 3280, 0),
                    Location.create(3197, 3278, 0),
                    Location.create(3197, 3276, 0),
                    StileOrientation.VERTICAL,
                ),
                StileTestData(
                    Location.create(3206, 3281, 0),
                    Location.create(3197, 3278, 0),
                    Location.create(3197, 3276, 0),
                    StileOrientation.VERTICAL,
                ),
            )

        for ((pLoc, expLoc, sLoc, ori) in testData) {
            Assertions.assertEquals(expLoc, StileListener.getInteractLocation(pLoc, sLoc, ori))
        }
    }

    @Test fun stileGetOrientationShouldReturnCorrectOrientation() {
        val testData =
            arrayOf(
                Pair(Direction.NORTH, StileOrientation.VERTICAL),
                Pair(Direction.SOUTH, StileOrientation.VERTICAL),
                Pair(Direction.NORTH_WEST, StileOrientation.VERTICAL),
                Pair(Direction.NORTH_EAST, StileOrientation.VERTICAL),
                Pair(Direction.SOUTH_EAST, StileOrientation.VERTICAL),
                Pair(Direction.SOUTH_WEST, StileOrientation.VERTICAL),
                Pair(Direction.EAST, StileOrientation.HORIZONTAL),
                Pair(Direction.WEST, StileOrientation.HORIZONTAL),
            )

        for ((dir, expOri) in testData) {
            Assertions.assertEquals(expOri, StileListener.getOrientation(dir))
        }
    }
}
