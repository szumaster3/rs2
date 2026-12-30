package core

import core.game.world.map.path.ClipMaskSupplier
import core.game.world.map.path.LiveStepValidator
import core.game.world.map.path.RegionClipping
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class LiveStepValidatorTests {
    @Test
    fun nestedStepChecksKeepTheirOwnFlagsAndReadTheSameTilesInOrder() {
        val nested = LiveStepValidator(ClipMaskSupplier { _, _, _ -> -1 })
        val reads = mutableListOf<Pair<Int, Int>>()
        val validator = LiveStepValidator(ClipMaskSupplier { level, x, y ->
            assertEquals(2, level)
            reads.add(x to y)
            if (reads.size == 5) assertFalse(nested.canTravel(2, 400, 500, 1, 0, 1, 0))
            0
        })
        assertTrue(validator.canTravel(2, 400, 500, 1, 0, 1, 0))
        assertEquals((399..401).flatMap { x -> (499..501).map { y -> x to y } }, reads)
    }

    @Test
    fun failedFlagReadReturnsTheBorrowedMap() {
        val clear = ClipMaskSupplier { _, _, _ -> 0 }
        val original = RegionClipping.query(clear, 0, 400, 500, 3, 3) { map, _, _, _ -> map }
        val validator = LiveStepValidator(ClipMaskSupplier { _, _, _ -> error("flag read failed") })
        assertThrows(IllegalStateException::class.java) {
            validator.canTravel(0, 400, 500, 1, 0, 1, 0)
        }
        RegionClipping.query(clear, 0, 400, 500, 3, 3) { map, _, _, _ -> assertSame(original, map) }
    }

    @Test
    fun liveStepsObserveChangedCollisionFlags() {
        var blocked = false
        val source = ClipMaskSupplier { _, x, y ->
            if (blocked && x == 101 && y == 100) -1 else 0
        }
        val validator = LiveStepValidator(source)
        assertTrue(validator.canTravel(0, 100, 100, 1, 0, 1, 0))
        blocked = true
        assertFalse(validator.canTravel(0, 100, 100, 1, 0, 1, 0))
        blocked = false
        assertTrue(validator.canTravel(0, 100, 100, 1, 0, 1, 0))
    }

    @Test
    fun straightTravelStopsAtBlockedStep() {
        val source = ClipMaskSupplier { _, x, y -> if (x == 103 && y == 100) -1 else 0 }
        val validator = LiveStepValidator(source)
        assertTrue(validator.canTravelStraight(0, 100, 100, 1, 0, 1, 2))
        assertFalse(validator.canTravelStraight(0, 100, 100, 1, 0, 1, 3))
        assertFalse(validator.canTravelStraight(0, 100, 100, 1, 0, 1, 0))
    }

    @Test
    fun largeMoverChecksEntireLeadingEdge() {
        val source = ClipMaskSupplier { _, x, y -> if (x == 102 && y == 101) -1 else 0 }
        val validator = LiveStepValidator(source)
        assertTrue(validator.canTravel(0, 100, 100, 1, 0, 1, 0))
        assertFalse(validator.canTravel(0, 100, 100, 1, 0, 2, 0))
    }
}
