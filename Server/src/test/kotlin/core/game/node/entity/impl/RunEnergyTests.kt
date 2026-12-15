package core.game.node.entity.impl

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class RunEnergyTests {
    @Test
    fun higherAgilityReducesDrainAtTheSameWeight() {
        assertEquals(0.59, RunEnergy.drain(1, 0.0))
        assertEquals(0.40, RunEnergy.drain(99, 0.0))
        assertEquals(0.39, RunEnergy.drain(105, 0.0))
    }

    @Test
    fun drainRoundsDownAfterApplyingWeightAndAgility() {
        assertEquals(0.77, RunEnergy.drain(50, 32.0))
        assertEquals(0.78, RunEnergy.drain(50, 32.5))
        assertEquals(1.26, RunEnergy.drain(1, 64.0))
        assertEquals(0.85, RunEnergy.drain(99, 64.0))
    }

    @Test
    fun drainClampsWeightToZeroAndSixtyFourKilograms() {
        assertEquals(0.40, RunEnergy.drain(99, -5.0))
        assertEquals(0.85, RunEnergy.drain(99, 80.0))
    }

    @Test
    fun regenerationIncreasesEveryTenLevels() {
        assertEquals(0.15, RunEnergy.regeneration(1))
        assertEquals(0.15, RunEnergy.regeneration(9))
        assertEquals(0.16, RunEnergy.regeneration(10))
        assertEquals(0.24, RunEnergy.regeneration(99))
        assertEquals(0.25, RunEnergy.regeneration(100))
    }
}
