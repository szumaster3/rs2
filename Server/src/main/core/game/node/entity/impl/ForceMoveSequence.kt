package core.game.node.entity.impl

import core.api.log
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.update.flag.EntityFlag
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.ForceMoveCtx
import core.tools.Log
import core.tools.cyclesToTicks
import shared.consts.Animations

/**
 * A forced movement with optional approach and landing animations.
 */
class ForceMoveSequence internal constructor(
    private val entity: Entity,
    start: Location,
    dest: Location,
    private val approachAnimation: Animation?,
    private val travelAnimation: Animation?,
    val direction: Direction,
    private val approachSpeed: Int,
    private val travelSpeed: Int,
    landing: Location,
    private val lockOnStart: Boolean,
    private val delayScripts: Boolean,
    private val onFinished: ((Boolean) -> Unit)?,
) : Pulse(1, entity) {
    private val start = Location.create(start)
    private val dest = Location.create(dest)
    private val landing = Location.create(landing)
    var endAnimation: Animation? = null
    private var request: ForceMoveCtx? = null
    private var travelTick = 0
    private var arrivalTick = 0
    private var started = false
    private var travelling = false
    private var completed = false
    private var finished = false

    internal fun schedule(delay: Int) {
        if (delay > 0) {
            this.delay = delay
        } else if (!begin()) {
            stop()
            return
        }
        GameWorld.Pulser.submit(this)
    }

    private fun begin(): Boolean {
        if (entity.properties.teleportLocation != null) return false
        val approach = ForceMoveCtx.cyclesForDistance(start.getDistance(entity.location), approachSpeed)
        val travel = ForceMoveCtx.cyclesForDistance(start.getDistance(dest), travelSpeed)
        val now = GameWorld.ticks
        travelTick = now + cyclesToTicks(approach)
        travelling = approach == 0
        val initialAnimation = if (travelling) travelAnimation else approachAnimation
        if (entity is Player) {
            val movement = ForceMoveCtx(start, dest, approach, travel, direction,
                ForceMoveCtx.supportsDeferredLanding(initialAnimation?.id ?: entity.animator.animation?.id ?: -1))
            if (!entity.updateMasks.register(EntityFlag.ForceMove, movement)) {
                log(ForceMoveSequence::class.java, Log.WARN, "Rejected force movement from ${entity.location} to $dest")
                return false
            }
            request = movement
            arrivalTick = now + movement.durationTicks
            if (delayScripts) entity.scripts.delay = maxOf(entity.scripts.delay, arrivalTick + 1)
        } else {
            arrivalTick = travelTick + maxOf(1, cyclesToTicks(travel))
        }
        entity.walkingQueue.reset()
        started = true
        if (lockOnStart) {
            if (delayScripts) entity.lock(arrivalTick - now + 1) else entity.lock()
        }
        play(initialAnimation)
        entity.impactHandler.disabledTicks = arrivalTick - now + 1
        delay = 1
        return true
    }

    private fun play(animation: Animation?) {
        if (animation == null) return
        val copy = animation.copy()
        if (delayScripts) {
            entity.animator.forceAnimation(copy)
        } else {
            copy.priority = Animator.Priority.VERY_HIGH
            entity.animate(copy)
        }
    }

    override fun pulse(): Boolean {
        if (!started) return !begin()
        if (entity is Player && (entity.properties.teleportLocation != null ||
                request?.let { entity.updateMasks.ownsForceMove(it) } != true)) return true
        val now = GameWorld.ticks
        if (!travelling && now >= travelTick) {
            play(travelAnimation)
            travelling = true
            if (entity !is Player) entity.properties.teleportLocation = start
        }
        if (now < arrivalTick) return false
        completed = true
        return true
    }

    override fun stop() {
        super.stop()
        if (finished) return
        finished = true
        request?.let { entity.updateMasks.finishForceMove(it, if (completed) landing else null) }
        if (completed) {
            entity.properties.teleportLocation = landing
            if (entity is Player) entity.walkingQueue.updateTeleport(true)
            play(endAnimation)
        }
        if (started && !entity.updateMasks.isForceMoveActive()) entity.unlock()
        onFinished?.invoke(completed)
    }

    companion object {
        const val WALKING_SPEED = 10
        const val RUNNING_SPEED = 20
        val WALK_ANIMATION: Animation get() = Animation.create(Animations.HUMAN_WALK_F_819)
    }
}
