package core.game.node.entity.player.link.prayer

import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.system.timer.impl.CurseDrain

/**
 * Resolves temporary curse modifiers independently of potion and skill restoration state.
 */
object CurseEffects {
    /**
     * Refreshes a non-stacking curse drain on a combat skill.
     */
    fun apply(entity: Entity, skill: Int, percentage: Int, leech: Boolean) {
        val timer = entity.timers.getTimer<CurseDrain>()
        if (timer == null) {
            val drain = CurseDrain()
            drain.apply(entity, skill, percentage, leech)
            entity.timers.registerTimer(drain)
        } else if (!timer.apply(entity, skill, percentage, leech)) {
            return
        }
        if (entity is Player) entity.prayer.curses.syncStats()
    }

    /**
     * Returns the skill reduction calculated from the entity's base level.
     */
    fun drainAmount(entity: Entity, skill: Int): Int =
        entity.skills.getStaticLevel(skill) * (entity.timers.getTimer<CurseDrain>()?.percentage(skill) ?: 0) / 100

    /**
     * Returns whether a skill is currently affected by a Leech curse.
     */
    fun isLeeched(entity: Entity, skill: Int): Boolean = entity.timers.getTimer<CurseDrain>()?.isLeeched(skill) == true

    /**
     * Returns the current combat level after temporary curse drains.
     */
    fun level(entity: Entity, skill: Int, discardAssist: Boolean = false): Int =
        (entity.skills.getLevel(skill, discardAssist) - drainAmount(entity, skill)).coerceAtLeast(0)

    /**
     * Removes the entity's active curse drains.
     */
    fun clear(entity: Entity) {
        entity.timers.getTimer<CurseDrain>()?.let { entity.timers.removeTimer(it) }
    }
}
