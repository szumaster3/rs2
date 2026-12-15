package core.game.node.entity.impl

import kotlin.math.floor

/**
 * Calculate whole hundredths per tick before converting to the 0–100 scale used by Settings.
 */
internal object RunEnergy {
    fun drain(agility: Int, weight: Double): Double {
        val base = 60 + 67 * weight.coerceIn(0.0, 64.0) / 64
        return floor(base * (300 - agility) / 300) / 100
    }

    fun regeneration(agility: Int): Double = (agility / 10 + 15) / 100.0
}
