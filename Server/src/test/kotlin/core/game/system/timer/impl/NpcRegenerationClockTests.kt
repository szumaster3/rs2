package core.game.system.timer.impl

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class NpcRegenerationClockTests {
    @Test
    fun regeneratesOnTwentySixthEligibleTick() {
        val rate = NpcRegenerationClock.DEFAULT_RATE
        var counter = 0
        repeat(rate) {
            counter = NpcRegenerationClock.advance(counter, rate, false, false)
            assertEquals(it + 1, counter)
        }
        assertEquals(NpcRegenerationClock.HEAL, NpcRegenerationClock.advance(counter, rate, false, false))
    }

    @Test
    fun fullHealthPrimesCounterAndCombatPausesIt() {
        val rate = NpcRegenerationClock.DEFAULT_RATE
        var counter = 0
        repeat(100) { counter = NpcRegenerationClock.advance(counter, rate, true, true) }
        assertEquals(rate, counter)
        repeat(100) { counter = NpcRegenerationClock.advance(counter, rate, false, true) }
        assertEquals(rate, counter)
        assertEquals(NpcRegenerationClock.HEAL, NpcRegenerationClock.advance(counter, rate, false, false))
    }

    @Test
    fun attackWindowIncludesTickZeroAndExpiresAtEightTicks() {
        assertFalse(NpcRegenerationClock.recentAttack(-1, 0))
        repeat(8) { assertTrue(NpcRegenerationClock.recentAttack(0, it)) }
        assertFalse(NpcRegenerationClock.recentAttack(0, 8))
        assertTrue(NpcRegenerationClock.recentAttack(100, 107))
        assertFalse(NpcRegenerationClock.recentAttack(100, 108))
    }

    @Test
    fun customRateUsesTheSameBoundary() {
        assertEquals(1, NpcRegenerationClock.advance(0, 1, false, false))
        assertEquals(NpcRegenerationClock.HEAL, NpcRegenerationClock.advance(1, 1, false, false))
        assertEquals(4, NpcRegenerationClock.advance(4, 10, false, true))
        assertEquals(5, NpcRegenerationClock.advance(4, 10, false, false))
    }
    @Test
    fun fullHealthIgnoresCombatAndClampsChangedRate() {
        for (rate in listOf(1, 25, 100)) {
            for (counter in 0..120) {
                val expected = minOf(counter + 1, rate)
                assertEquals(expected, NpcRegenerationClock.advance(counter, rate, true, false))
                assertEquals(expected, NpcRegenerationClock.advance(counter, rate, true, true))
            }
        }
    }

    @Test
    fun injuredNpcRetainsCounterWhenCombatPausesRegeneration() {
        for (counter in 0..30) {
            assertEquals(counter, NpcRegenerationClock.advance(counter, 25, false, true))
        }
    }
}
