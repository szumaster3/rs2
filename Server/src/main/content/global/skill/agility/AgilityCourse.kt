package content.global.skill.agility

import core.api.Event
import core.api.registerLogoutListener
import core.api.rewardXP
import core.game.event.EventHook
import core.game.event.SelfDeathEvent
import core.game.interaction.OptionHandler
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.plugin.Plugin

/**
 * An abstract base class representing an agility course consisting of multiple obstacles.
 *
 * @author Emperor
 */
abstract class AgilityCourse(private val player: Player?, size: Int, internal val completionExperience: Double) : OptionHandler() {

    private val lap = LapProgress(size)

    protected open fun sharedStart(previous: AgilityCourse): Int = 0

    @Throws(Throwable::class)
    override fun newInstance(arg: Any?): Plugin<Any> {
        return if (arg == null) {
            configure()
            this
        } else {
            createInstance(arg as Player)
        }
    }

    override fun fireEvent(identifier: String, vararg args: Any?): Any? {
        return null
    }

    /**
     * Performs any course-specific configuration, such as registering obstacle interactions.
     */
    abstract fun configure()

    /**
     * Creates a new instance of the agility course for the given player.
     *
     * @param player the player
     * @return a new instance of the course
     */
    abstract fun createInstance(player: Player): AgilityCourse

    /**
     * Gets the active course instance for the specified player, creating one if necessary.
     *
     * @param player the player
     * @return the agility course instance
     */
    fun getCourse(player: Player): AgilityCourse {
        val current = player.getExtension<AgilityCourse>(AgilityCourse::class.java)
        if (current != null && current::class == this::class) return current
        if (current == null) {
            player.hook(Event.SelfDeath, DeathReset)
            registerLogoutListener(player, "agility-course") {
                it.getExtension<AgilityCourse>(AgilityCourse::class.java)?.reset()
            }
        }
        val course = createInstance(player)
        if (current != null) course.lap.inherit(current.lap, course.sharedStart(current))
        player.addExtension(AgilityCourse::class.java, course)
        return course
    }

    private object DeathReset : EventHook<SelfDeathEvent> {
        override fun process(entity: Entity, event: SelfDeathEvent) {
            if (entity !is Player) return
            entity.getExtension<AgilityCourse>(AgilityCourse::class.java)?.reset()
            entity.logoutListeners.remove("agility-phase")
        }
    }

    protected open fun onLapComplete(player: Player) {}

    internal val nextObstacle: Int get() = lap.next

    open fun reset() = lap.reset()

    fun flag(index: Int, failed: Boolean = false) {
        val perfect = lap.pass(index, failed) ?: return
        if (player == null) return
        if (completionExperience > 0) rewardXP(player, Skills.AGILITY, completionExperience)
        if (perfect) onLapComplete(player)
    }

    companion object {
        /**
         * Calculates the damage to take when failing an obstacle, based on the player's health.
         *
         * @param player the player
         * @return the damage amount
         */
        fun getHitAmount(player: Player): Int {
            val hit = player.skills.lifepoints / 12
            return maxOf(hit, 2)
        }
    }
}

internal class LapProgress(private val size: Int) {
    var next = 0
        private set
    private var perfect = true

    fun reset() {
        next = 0
        perfect = true
    }

    fun inherit(previous: LapProgress, shared: Int) {
        reset()
        if (shared > 0 && previous.next == shared) {
            next = shared
            perfect = previous.perfect
        }
    }

    // Only the final obstacle returns a result. A failed signpost still crosses the gap.
    fun pass(index: Int, failed: Boolean = false): Boolean? {
        if (index == 0) reset()
        if (index != next) {
            reset()
            return null
        }
        if (failed) perfect = false
        if (++next != size) return null
        val result = perfect
        reset()
        return result
    }
}
