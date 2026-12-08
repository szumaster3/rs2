package core.game.system.timer.impl

/**
 * Tick-based health regeneration timing for NPCs.
 */
internal object NpcRegenerationClock {
    const val DEFAULT_RATE = 25
    const val ATTACK_DELAY = 8
    const val HEAL = -1

    /**
     * Advances the counter or returns [HEAL] when one hitpoint is due.
     * Full health primes the counter; combat pauses it while injured.
     */
    fun advance(counter: Int, rate: Int, fullHealth: Boolean, inCombat: Boolean): Int = when {
        fullHealth -> if (counter < rate) counter + 1 else rate
        inCombat -> counter
        counter >= rate -> HEAL
        else -> counter + 1
    }

    /**
     * Checks the eight-tick attack window, including attacks on world tick zero.
     */
    fun recentAttack(lastAttack: Int, tick: Int): Boolean =
        lastAttack >= 0 && tick - lastAttack in 0 until ATTACK_DELAY
}
