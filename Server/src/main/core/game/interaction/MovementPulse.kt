package core.game.interaction

import core.api.clearHintIcon
import core.api.registerHintIcon
import core.api.sendMessage
import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.map.Location
import core.game.world.map.path.Path
import core.game.world.map.path.Pathfinder
import core.game.world.map.path.target.MovementTarget
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.PlayerContext
import kotlin.math.abs

/**
 * Handles a movement task.
 *
 * @author Emperor
 */
abstract class MovementPulse(
    mover: Entity?,
    destination: Node?,
    pathfinder: Pathfinder?,
    private var forceRun: Boolean
) : Pulse(1, mover, destination) {
    @JvmField
    protected val mover: Entity = requireNotNull(mover)
    @JvmField
    protected var destination: Node? = destination
    private var targetContext = (destination as? NPC)?.interactionContext

    private val pathfinder = pathfinder ?: Pathfinder.forMover(this.mover)
    private var interactionRun = false
    private val routing = MovementTarget(this.mover, this.pathfinder, destination)
    private var interactLocation: Location? = null
    private var near = false
    private var previousLoc: Location? = null
    private var previousEntityReachSize = 0
    private var queuedValidation: Path.StepValidation? = null

    // One replacement per target position. A moving target restores the budget.
    private enum class Retry { NONE, MAP, DETOUR, USED, EXHAUSTED }

    private var retry = Retry.NONE
    private var retryTarget: Location? = null
    private val replanPending get() = retry == Retry.MAP || retry == Retry.DETOUR
    private var usingTruncatedPath = false

    init {
        this.mover.currentMovement?.let {
            it.stop()
            this.mover.walkingQueue.reset()
        }
        this.mover.currentMovement = this
    }

    constructor(mover: Entity?, destination: Node?) : this(mover, destination, null, false)
    constructor(mover: Entity?, destination: Node?, forceRun: Boolean) : this(mover, destination, null, forceRun)
    constructor(mover: Entity?, destination: Node?, pathfinder: Pathfinder?) : this(mover, destination, pathfinder, false)
    constructor(mover: Entity?, destination: Node?, optionHandler: OptionHandler?) : this(mover, destination, null, false) {
        routing.optionHandler = optionHandler
    }
    constructor(mover: Entity?, destination: Node?, useHandler: UseWithHandler?) : this(mover, destination, null, false) {
        routing.useHandler = useHandler
    }
    constructor(mover: Entity?, destination: Node?, destinationFlag: DestinationFlag?) : this(mover, destination, null, false) {
        routing.destinationFlag = destinationFlag
    }
    constructor(mover: Entity?, destination: Node?, destinationFlag: DestinationFlag?, method: ((Entity, Node) -> Location)?) : this(mover, destination, null, false) {
        routing.destinationFlag = destinationFlag
        routing.overrideMethod = method
    }

    /**
     * Enables running for this movement without changing the persistent run toggle.
     */
    fun enableInteractionRun() {
        interactionRun = true
        forceRun = true
        if (mover.currentMovement === this && mover.walkingQueue.hasPath()) mover.walkingQueue.isRunning = true
    }

    /**
     * Determines whether the queued route should recheck live clipping.
     */
    protected open fun shouldRevalidateSteps(): Boolean = true

    /**
     * Replans an interrupted route rather than reusing its previous interaction tile.
     */
    fun onPathBlocked(validation: Path.StepValidation?) = onPathBlocked(validation, false)

    fun onPathBlocked(validation: Path.StepValidation?, entityBlocked: Boolean) {
        if (validation == null || queuedValidation !== validation) return
        forgetRoute()
        val target = destination?.location
        if (target == null || retryTarget == target) {
            retry = Retry.EXHAUSTED
            return
        }
        retryTarget = Location.create(target)
        retry = if (entityBlocked) Retry.DETOUR else Retry.MAP
    }

    private fun forgetRoute() {
        queuedValidation = null
        previousLoc = null
        previousEntityReachSize = 0
        interactLocation = null
        usingTruncatedPath = false
    }

    private fun resetRetry() {
        retry = Retry.NONE
        retryTarget = null
    }

    override fun update(): Boolean {
        if (!isRunning) return true
        if (mover is Player && targetContext?.isValid == false) {
            if (!mover.scripts.ownsInteractionMovement(this)) sendMessage(mover, "You can't do that right now.")
            cancelInteractionRoute()
            return true
        }
        if (mover.viewport.region == null || (mover is Player && mover.viewport.region?.isActive != true)) return false
        val target = destination
        if (target == null || hasInactiveNode()) {
            stop()
            return true
        }
        if (mover.updateMasks.isForceMoveActive()) {
            pauseInteractionRoute()
            return false
        }
        val scripted = mover.scripts.ownsInteractionMovement(this)
        if (scripted && (target.location == null || mover.location == null || target.location.z != mover.location.z)) {
            cancelInteractionRoute()
            return true
        }
        if (scripted && mover.scripts.isInteractionReady()) {
            pauseInteractionRoute()
            return false
        }
        mover.face(null)
        updatePath()
        if (scripted) {
            if (retry == Retry.EXHAUSTED || (!mover.walkingQueue.hasSteps() && !mover.scripts.isInteractionReady())) {
                cancelInteractionRoute()
                return true
            }
            return false
        }
        if (retry == Retry.EXHAUSTED) {
            if (mover is Player) {
                mover.packetDispatch.sendMessage("You can't reach that.")
                clearMinimapFlag(mover)
            }
            stop()
            return true
        }
        if (!tryInteract()) return false
        if (isRunning) stop()
        return true
    }

    private fun tryInteract(): Boolean {
        val location = interactLocation ?: return false
        val current = mover.location
        if (current.z != location.z || retry == Retry.EXHAUSTED || replanPending || usingTruncatedPath) return false
        val target = destination
        val radius = if (target is Entity && target.walkingQueue.hasSteps()) 1 else 0
        if (maxOf(abs(current.x - location.x), abs(current.y - location.y)) <= radius) {
            try {
                if (near || pulse()) {
                    if (mover is Player) {
                        if (near) mover.packetDispatch.sendMessage("You can't reach that.")
                        clearMinimapFlag(mover)
                    }
                    return true
                }
            } catch (e: Exception) {
                e.printStackTrace()
                return true
            }
        }
        return false
    }

    private fun clearMinimapFlag(player: Player) {
        PacketRepository.send(Encoders578.CLEAR_MINIMAP_FLAG, PlayerContext(player))
    }

    /**
     * Releases a script-owned route without cancelling its interaction.
     */
    fun pauseInteractionRoute() {
        if (mover.currentMovement !== this) return
        mover.walkingQueue.clearRoute(queuedValidation)
        if (queuedValidation != null && mover is Player) clearMinimapFlag(mover)
        forgetRoute()
        resetRetry()
    }

    /**
     * Cancels this interaction's movement without clearing another task's route.
     */
    fun cancelInteractionRoute() {
        if (mover.currentMovement === this && isRunning && queuedValidation == null && mover is Player) clearMinimapFlag(mover)
        pauseInteractionRoute()
        if (isRunning) stop()
    }

    override fun stop() {
        super.stop()
        if (mover.currentMovement === this) {
            mover.walkingQueue.clearRoute(queuedValidation)
        }
        queuedValidation = null
        resetRetry()
        if (interactionRun && mover.currentMovement === this) mover.walkingQueue.isRunning = false
        if (destination is Entity) mover.face(null)
    }

    /**
     * Finds a path to the destination, if necessary.
     */
    open fun updatePath() {
        if (mover is NPC && mover.isNeverWalks) return
        // Combat also calls this method independently of update().
        if (mover.updateMasks.isForceMoveActive()) return
        val target = destination ?: return
        val targetLocation = target.location ?: return
        val current = mover.location ?: return
        if (retryTarget != null && retryTarget != targetLocation) resetRetry()
        if (retry == Retry.EXHAUSTED) return

        val scriptReach = mover.scripts.ownsInteractionMovement(this)
        val useNode = scriptReach || (routing.usesEntityReach(target) && shouldRevalidateSteps())
        val loc = if (useNode) null else routing.approach(target)
        val routeDestination = loc ?: targetLocation
        val entityReachSize = if (loc == null && target is Entity) target.size() else 0
        if (interactLocation == null) interactLocation = loc

        val queue = mover.walkingQueue
        val interaction = interactLocation
        val hasSteps = queue.hasSteps()
        if (replanPending || target is Entity || interaction == null ||
            (!hasSteps && (scriptReach || usingTruncatedPath || interaction.getDistance(current) > 0)) ||
            (usingTruncatedPath && targetLocation.getDistance(current) < 14)) {
            if (!routing.allowsMovement(target)) return
            if (!replanPending && target is Entity && previousLoc != null && previousLoc == routeDestination &&
                previousEntityReachSize == entityReachSize && hasSteps &&
                (queuedValidation == null || queue.ownsRoute(queuedValidation))) return

            val route = pathfinder.planMovement(mover, loc ?: target, retry == Retry.DETOUR)
            val path = route.path
            usingTruncatedPath = route.truncated
            if (!usingTruncatedPath) interactLocation = null
            near = !path.isSuccessful || path.isMoveNear
            val end = path.lastPoint
            val noProgress = end == null || (end.x == current.x && end.y == current.y)
            if ((end == null && target !is Entity && !queue.hasSteps()) ||
                (replanPending && noProgress && near) || (usingTruncatedPath && noProgress)) {
                if (retryTarget == null) retryTarget = Location.create(targetLocation)
                retry = Retry.EXHAUSTED
                queue.clearRoute(queuedValidation)
                forgetRoute()
                return
            }
            if (replanPending && end == null) interactLocation = current
            if (replanPending) retry = Retry.USED
            if (end != null) {
                queuedValidation = queue.replaceRoute(path, forceRun, shouldRevalidateSteps(), this)
                mover.face(target as? Entity)
                if (interactLocation == null) interactLocation = Location.create(end.x, end.y, current.z)
            }
            previousLoc = if (target is Entity) Location.create(routeDestination) else null
            previousEntityReachSize = entityReachSize
        }
        if (mover is Player && mover.getAttribute("draw-intersect", false)) {
            clearHintIcon(mover)
            interactLocation?.let { registerHintIcon(mover, it, 5) }
        }
    }

    fun isForceRun(): Boolean = forceRun

    fun setForceRun(forceRun: Boolean) {
        this.forceRun = forceRun
    }

    /**
     * Sets the current destination and invalidates the previous route.
     */
    fun setDestination(destination: Node?) {
        if (this.destination !== destination) mover.walkingQueue.clearRoute(queuedValidation)
        addNodeCheck(1, destination)
        this.destination = destination
        targetContext = (destination as? NPC)?.interactionContext
        forgetRoute()
        resetRetry()
    }
}
