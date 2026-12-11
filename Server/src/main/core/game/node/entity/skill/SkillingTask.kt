package core.game.node.entity.skill

import core.api.*
import core.game.interaction.Clocks
import core.game.interaction.InteractionReach
import core.game.interaction.QueueStrength
import core.game.interaction.QueuedScript
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.node.item.GroundItem
import core.game.world.map.RegionManager
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation

/**
 * Represents a queued task action executed in game tick cycles.
 *
 * Original SkillPulse class by Emperor.
 */
abstract class SkillingTask<T : Node>(
    protected val player: Player,
    protected val node: T? = null,
    private val cycleTicks: Int = 3,
    private val strength: QueueStrength = QueueStrength.NORMAL,
    private val persist: Boolean = false,
    private val processDelay: Int = 0,
    private val resetAnimation: Boolean = false,
    private val interactionRange: Int? = -1,
    private val waitForSkillingClock: Boolean = true,
) {
    private var submitted = false
    private var started = false
    private var stopped = false
    private var ownedAnimation: Animation? = null
    private var awaitingReward = false
    private var remainingCycleTicks = 0
    private var queuedScript: QueuedScript? = null

    init {
        require(cycleTicks > 0) { "Cycle duration must be positive." }
        require(processDelay >= 0) { "Processing delay cannot be negative." }
        require(interactionRange == null || interactionRange in -1..10) {
            "Interaction range must be between -1 and 10."
        }
    }

    /**
     * Starts the skilling task.
     */
    fun start() {
        if (submitted || stopped || !player.isActive) return
        if (strength == QueueStrength.WEAK && player.scripts.hasTypeInQueue(QueueStrength.STRONG)) return

        val previous = player.getAttribute<SkillingTask<*>>(ACTIVE_TASK)
        if (previous != null && (previous.strength == QueueStrength.STRONG || previous.strength == QueueStrength.SOFT)) return

        val location = player.location ?: return
        val origin = Location.create(location.x, location.y, location.z)
        submitted = true

        try {
            previous?.stopTask()
            // Stopping the previous action may already have started its successor.
            if (stopped || !player.isActive || player.getAttribute<SkillingTask<*>>(ACTIVE_TASK) != null) {
                finish(cancelled = true)
                return
            }
            player.setAttribute(ACTIVE_TASK, this)
            val script = queueScript(
                entity = player,
                delay = 1,
                strength = strength,
                persist = persist,
                onEnd = { finish(cancelled = true) },
            ) { tick(origin) }
            // STRONG admission can run callbacks while it removes WEAK entries.
            if (script == null || stopped) {
                if (script != null) player.scripts.cancelQueuedScript(script)
                finish(cancelled = true)
                return
            }
            queuedScript = script
            onSubmitted()
        } catch (e: Exception) {
            try {
                finish(cancelled = true)
            } catch (cleanup: Exception) {
                if (cleanup !== e) e.addSuppressed(cleanup)
            }
            throw e
        }
    }

    /**
     * Processes the current task cycle.
     */
    private fun tick(origin: Location): Boolean {
        if (stopped) return true
        if (!player.isActive || player.location != origin || !isTargetValid()) {
            return finish(cancelled = true)
        }

        if (awaitingReward) {
            if (!canContinue()) return finish(cancelled = true)
            if (stopped) return true

            awaitingReward = false
            if (trackAnimation { process() } || stopped) return finish(cancelled = false)

            if (remainingCycleTicks > 0) {
                val delay = remainingCycleTicks
                remainingCycleTicks = 0
                delayScript(player, delay)
                return false
            }
            if (!player.isActive || player.location != origin || !isTargetValid()) return finish(cancelled = true)
        }

        if (!clockReady(player, Clocks.SKILLING)) {
            return if (waitForSkillingClock) false else finish(cancelled = true)
        }

        if (!started) {
            if (!canStart()) return finish(cancelled = true)
            if (stopped) return true
            if (!canContinue()) return finish(cancelled = true)
            if (stopped) return true

            started = true
            trackAnimation { onStart() }
            if (stopped) return true
        } else {
            if (!canContinue()) return finish(cancelled = true)
            if (stopped) return true
        }

        if (!player.isActive || player.location != origin || !isTargetValid()) return finish(cancelled = true)

        val duration = nextCycleTicks()
        require(duration > 0) { "Cycle duration must be positive." }
        require(processDelay <= duration) { "Processing delay cannot exceed the cycle duration." }
        if (stopped) return true

        delayClock(player, Clocks.SKILLING, duration)
        trackAnimation { playAnimation() }
        if (stopped) return true

        if (processDelay == 0) {
            if (trackAnimation { process() } || stopped) return finish(cancelled = false)
            delayScript(player, duration)
        } else {
            awaitingReward = true
            remainingCycleTicks = duration - processDelay
            delayScript(player, processDelay)
        }
        return false
    }

    /**
     * Tracks only animations applied by this task.
     */
    private inline fun <R> trackAnimation(action: () -> R): R {
        val previous = player.animator.animation
        try {
            return action()
        } finally {
            val current = player.animator.animation
            if (!stopped && current !== previous) ownedAnimation = current?.takeIf { it.id != -1 }
        }
    }

    /**
     * Checks whether the interaction target remains valid and reachable.
     */
    protected open fun isTargetValid(): Boolean {
        val target = node ?: return true
        if (!target.isActive) return false
        if (target is GroundItem) {
            if (target.isRemoved || RegionManager.getRegionChunk(target.location).items.none { it === target }) return false
        } else if (target is Item) return true

        val source = player.location ?: return false
        val destination = target.location ?: return false
        if (source.z != destination.z) return false

        return when (val range = interactionRange) {
            null -> true
            -1 -> InteractionReach.operable(player, target)
            else -> InteractionReach.approachable(player, target, range)
        }
    }

    /**
     * Returns the duration of the next cycle in game ticks.
     */
    protected open fun nextCycleTicks(): Int = cycleTicks

    /**
     * Checks the initial task requirements.
     */
    open fun canStart(): Boolean = true

    /**
     * Called once when the queue accepts this action.
     */
    protected open fun onSubmitted() {}

    /**
     * Checks the requirements for continuing the task.
     */
    open fun canContinue(): Boolean = true

    /**
     * Handles task initialization.
     */
    protected open fun onStart() {}

    /**
     * Plays the animation for the current cycle.
     */
    open fun playAnimation() {}

    /**
     * Processes the current cycle.
     *
     * @return True if the task has completed.
     */
    abstract fun process(): Boolean

    /**
     * Stops the task without interrupting unrelated scripts.
     */
    fun stopTask() {
        finish(cancelled = true)
    }

    /**
     * Finishes the task and releases its resources.
     */
    private fun finish(cancelled: Boolean): Boolean {
        if (stopped) return true

        stopped = true
        awaitingReward = false
        remainingCycleTicks = 0
        val script = queuedScript
        queuedScript = null
        if (player.getAttribute<SkillingTask<*>>(ACTIVE_TASK) === this) {
            player.removeAttribute(ACTIVE_TASK)
        }

        try {
            if (script != null) player.scripts.cancelQueuedScript(script)
            if (resetAnimation && ownedAnimation != null &&
                player.animator.animation === ownedAnimation &&
                !player.updateMasks.isForceMoveActive() &&
                !player.settings.isResting &&
                !player.settings.isStandingUpFromRest
            ) {
                resetAnimator(player)
            }
        } finally {
            ownedAnimation = null
            onStop(cancelled)
        }
        return true
    }

    /**
     * Handles task completion or cancellation.
     *
     * @param cancelled Whether the task was cancelled.
     */
    protected open fun onStop(cancelled: Boolean) {}

    private companion object {
        const val ACTIVE_TASK = "skilling:active-task"
    }
}
