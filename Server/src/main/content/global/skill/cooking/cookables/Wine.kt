package content.global.skill.cooking.cookables

/**
 * Wine preparation and fermentation parameters.
 */
internal object Wine {
    const val LEVEL = 35
    const val EXPERIENCE = 200.0
    const val FERMENT_TICKS = 17

    fun successRate(level: Int): Double =
        0.60 + 0.40 * ((level - LEVEL) / 33.0).coerceIn(0.0, 1.0)
}
