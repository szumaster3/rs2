package core.game.system.timer.impl

import core.api.getWorldTicks
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.system.timer.RSTimer
import core.game.system.timer.TimerFlag

/**
 * Manages independent, temporary Sap and Leech stat modifiers for an entity.
 */
class CurseDrain : RSTimer(
    runInterval = DURATION,
    identifier = "curse_drain",
    isSoft = true,
    flags = arrayOf(TimerFlag.ClearOnDeath),
) {
    private data class Drain(val percentage: Int, val leech: Boolean, val expires: Int)

    private val drains = HashMap<Int, Drain>()

    /**
     * Applies or refreshes a drain without replacing a stronger active modifier.
     *
     * @return True if the modifier was applied.
     */
    fun apply(entity: Entity, skill: Int, percentage: Int, leech: Boolean): Boolean {
        val now = getWorldTicks()
        val previous = drains[skill]
        if (previous != null && previous.expires > now && previous.percentage > percentage) return false
        expire(entity, now)
        drains[skill] = Drain(percentage, leech, now + DURATION)
        nextExecution = drains.values.minOf { it.expires }
        return true
    }

    /**
     * Returns the active percentage reduction for a combat skill.
     */
    fun percentage(skill: Int): Int = activeDrain(skill)?.percentage ?: 0

    /**
     * Returns whether the active modifier originates from a Leech curse.
     */
    fun isLeeched(skill: Int): Boolean = activeDrain(skill)?.leech == true

    private fun activeDrain(skill: Int): Drain? = drains[skill]?.takeIf { it.expires > getWorldTicks() }

    override fun getInitialRunDelay(): Int =
        ((drains.values.minOfOrNull { it.expires } ?: (getWorldTicks() + DURATION)) - getWorldTicks()).coerceAtLeast(0)

    override fun run(entity: Entity): Boolean {
        val now = getWorldTicks()
        expire(entity, now)
        if (drains.isEmpty()) return false
        runInterval = (drains.values.minOf { it.expires } - now).coerceAtLeast(1)
        if (entity is Player) entity.prayer.curses.syncStats()
        return true
    }

    private fun expire(entity: Entity, now: Int) {
        val iterator = drains.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (entry.value.expires > now) continue
            val skill = entry.key
            iterator.remove()
            if (entity is Player) {
                entity.sendMessage("Your ${Skills.SKILL_NAME[skill]} is now unaffected by sap and leech curses.")
            }
        }
    }

    override fun onRemoval(entity: Entity) {
        drains.clear()
        if (entity is Player) entity.prayer.curses.syncStats()
    }

    private companion object {
        const val DURATION = 100
    }
}
