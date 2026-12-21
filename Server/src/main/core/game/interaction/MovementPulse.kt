package core.game.interaction

import core.api.clearHintIcon
import core.api.registerHintIcon
import core.api.sendMessage
import core.api.truncatedLocationOrNull
import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.map.Point
import core.game.world.map.RegionManager
import core.game.world.map.path.BfsPathfinder
import core.game.world.map.path.Path
import core.game.world.map.path.Pathfinder
import core.game.world.map.path.routeMovementStrategy
import core.game.world.map.path.bfs.StepValidator
import core.game.world.map.path.bfs.collision.CollisionStrategies
import core.game.world.map.path.bfs.bound.RectangleBoundaryUtils
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.PlayerContext
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sqrt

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

    private val pathfinder = pathfinder ?: when (val entity = this.mover) {
        is Player -> Pathfinder.SMART
        is NPC -> entity.behavior?.getPathfinderOverride(entity) ?: Pathfinder.DIRECT
        else -> Pathfinder.DIRECT
    }
    private var interactionRun = false
    private var optionHandler: OptionHandler? = null
    private var useHandler: UseWithHandler? = null
    private var destinationFlag: DestinationFlag? = if (destination is NPC || destination is Player) DestinationFlag.ENTITY else null
    private var overrideMethod: ((Entity, Node) -> Location)? = null
    private var interactLocation: Location? = null
    private var near = false
    private var previousLoc: Location? = null
    private var previousEntityReachSize = 0
    private var queuedValidation: Path.StepValidation? = null
    private var replanPending = false
    private var avoidEntitiesOnRetry = false
    private var retryUsed = false
    private var routeExhausted = false
    private var retryTarget: Location? = null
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
        this.optionHandler = optionHandler
    }
    constructor(mover: Entity?, destination: Node?, useHandler: UseWithHandler?) : this(mover, destination, null, false) {
        this.useHandler = useHandler
    }
    constructor(mover: Entity?, destination: Node?, destinationFlag: DestinationFlag?) : this(mover, destination, null, false) {
        this.destinationFlag = destinationFlag
    }
    constructor(mover: Entity?, destination: Node?, destinationFlag: DestinationFlag?, method: ((Entity, Node) -> Location)?) : this(mover, destination, null, false) {
        this.destinationFlag = destinationFlag
        overrideMethod = method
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
        queuedValidation = null
        previousLoc = null
        interactLocation = null
        usingTruncatedPath = false
        val target = destination?.location
        if (target == null) {
            exhaustRoute()
            return
        }
        if (retryTarget != target) {
            resetRetry()
            retryTarget = Location.create(target)
        }
        if (retryUsed) {
            exhaustRoute()
            return
        }
        retryUsed = true
        replanPending = true
        avoidEntitiesOnRetry = entityBlocked
    }

    private fun exhaustRoute() {
        replanPending = false
        avoidEntitiesOnRetry = false
        routeExhausted = true
        interactLocation = null
        previousLoc = null
    }

    private fun resetRetry() {
        replanPending = false
        avoidEntitiesOnRetry = false
        retryUsed = false
        routeExhausted = false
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
            if (routeExhausted || (!mover.walkingQueue.hasSteps() && !mover.scripts.isInteractionReady())) {
                cancelInteractionRoute()
                return true
            }
            return false
        }
        if (routeExhausted) {
            if (mover is Player) {
                mover.packetDispatch.sendMessage("You can't reach that.")
                clearMinimapFlag(mover)
            }
            stop()
            return true
        }
        if (tryInteract()) {
            stop()
            return true
        }
        return false
    }

    private fun tryInteract(): Boolean {
        val location = interactLocation ?: return false
        val current = mover.location
        if (current.z != location.z || routeExhausted || replanPending || usingTruncatedPath) return false
        val target = destination
        val radius = if (target is Entity && target.walkingQueue.hasSteps()) 1 else 0
        if (maxOf(abs(current.x - location.x), abs(current.y - location.y)) <= radius) {
            try {
                if (near || pulse()) {
                    if (mover is Player) {
                        if (near) mover.packetDispatch.sendMessage("You can't reach that.")
                        clearMinimapFlag(mover)
                    }
                    stop()
                    return true
                }
            } catch (e: Exception) {
                e.printStackTrace()
                stop()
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
        queuedValidation = null
        previousLoc = null
        interactLocation = null
        usingTruncatedPath = false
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
        if (routeExhausted) return

        val scriptReach = mover.scripts.ownsInteractionMovement(this)
        val entityReach = usesEntityReach(target)
        var loc: Location? = null
        if (!entityReach && !scriptReach) {
            val option = optionHandler
            val use = useHandler
            loc = when {
                option != null -> option.getDestination(mover, target)
                use != null -> use.getDestination(mover as Player, target)
                isInsideEntity(current, target) -> findBorderLocation(target)
                else -> null
            }
            if (loc == null) {
                val override = overrideMethod
                if (override == null) {
                    loc = destinationFlag?.getRoutingDestination(mover, target, pathfinder)
                } else {
                    loc = override(mover, target)
                    if (loc === target.location) loc = destinationFlag?.getRoutingDestination(mover, target, pathfinder)
                }
            }
            if (target is NPC && mover.properties.combatPulse.getVictim() !== target) {
                loc = checkForEntityPathInterrupt(loc ?: targetLocation, target)
            }
        }
        val routeDestination = if (entityReach || scriptReach) targetLocation else loc
        val entityReachSize = if (entityReach || (scriptReach && target is Entity)) target.size() else 0
        if (interactLocation == null) interactLocation = loc

        val queue = mover.walkingQueue
        val interaction = interactLocation
        if (replanPending || target is Entity || interaction == null ||
            (scriptReach && !queue.hasSteps()) || (!queue.hasSteps() && (usingTruncatedPath || interaction.getDistance(current) > 0)) ||
            (usingTruncatedPath && targetLocation.getDistance(current) < 14)) {
            if (!checkAllowMovement(target)) return
            if (target is Entity && previousLoc != null && previousLoc == routeDestination &&
                previousEntityReachSize == entityReachSize && queue.hasSteps()) return

            val truncated = truncatedLocationOrNull(mover, loc ?: targetLocation)
            usingTruncatedPath = truncated != null
            val routeTarget = truncated ?: loc ?: target
            val path = if (replanPending && avoidEntitiesOnRetry) {
                Pathfinder.findAvoidingEntities(mover, routeTarget, true, pathfinder)
            } else {
                Pathfinder.find(mover, routeTarget, true, pathfinder)
            }
            if (!usingTruncatedPath) interactLocation = null
            near = !path.isSuccessful || path.isMoveNear
            val end = path.lastPoint
            val noProgress = end == null || (end.x == current.x && end.y == current.y)
            if ((end == null && target !is Entity && !queue.hasSteps()) ||
                (replanPending && noProgress && near) || (usingTruncatedPath && noProgress)) {
                if (retryTarget == null) retryTarget = Location.create(targetLocation)
                exhaustRoute()
                return
            }
            if (replanPending && end == null) interactLocation = current
            replanPending = false
            avoidEntitiesOnRetry = false
            if (end != null) {
                if (forceRun) queue.reset(true) else queue.reset()
                val validation = if (shouldRevalidateSteps()) path.getStepValidation() else null
                queuedValidation = validation
                validation?.bindMovement(this)
                path.appendTo(queue, validation, mover.getAttribute("routedraw", false))
                mover.face(target as? Entity)
                if (interactLocation == null) interactLocation = Location.create(end.x, end.y, current.z)
            }
            previousLoc = if (entityReach) Location.create(targetLocation) else loc
            previousEntityReachSize = entityReachSize
        }
        if (mover is Player && mover.getAttribute("draw-intersect", false)) {
            clearHintIcon(mover)
            interactLocation?.let { registerHintIcon(mover, it, 5) }
        }
    }

    /**
     * Uses footprint reach for ordinary BFS interactions with stationary entities.
     */
    private fun usesEntityReach(target: Node): Boolean {
        if (pathfinder !is BfsPathfinder || target !is Entity || destinationFlag !== DestinationFlag.ENTITY ||
            optionHandler != null || useHandler != null || overrideMethod != null || mover.scripts.ownsInteractionMovement(this) ||
            mover.properties.combatPulse.getVictim() === target || !shouldRevalidateSteps()) return false
        return !target.walkingQueue.hasSteps() && !target.walkingQueue.isMoving
    }

    private fun checkAllowMovement(target: Node): Boolean {
        if (target !is Entity) return true
        val queue = target.walkingQueue
        val combat = target.properties.combatPulse
        if (!queue.hasSteps() || !combat.isRunning || combat.getVictim() !== mover) return true
        val point = queue.queue.peek()
        return queue.queue.size == 1 && point != null && point.x == target.location.x && point.y == target.location.y
    }

    private fun checkForEntityPathInterrupt(loc: Location, target: Entity): Location {
        val queue = target.walkingQueue
        if (!queue.hasSteps()) return loc
        val points = queue.queue
        var selected = points.firstOrNull { it.direction != null } ?: return loc
        val current = mover.location
        val stepsPerTick = if (mover.walkingQueue.isRunningBoth) 2 else 1
        val targetStepsPerTick = if (queue.isRunningBoth) 2 else 1
        var steps = 0
        for (point in points) {
            if (point.direction == null) continue
            steps++
            val closest = getClosestBorderToPoint(point, loc.z, target)
            if (!RegionManager.isTeleportPermitted(closest)) continue
            val distance = maxOf(abs(current.x - closest.x), abs(current.y - closest.y))
            val ticks = (steps + targetStepsPerTick - 1) / targetStepsPerTick
            if (distance.toLong() <= ticks.toLong() * stepsPerTick) {
                selected = point
                break
            }
            if (distance <= stepsPerTick) selected = point
        }
        val end = getClosestBorderToPoint(selected, loc.z, target)
        return if (RegionManager.isTeleportPermitted(end)) end else loc
    }

    private fun getClosestBorderToPoint(point: Point, plane: Int, target: Entity): Location {
        val targetLocation = target.location
        val differenceX = (point.x - targetLocation.x).toDouble()
        val differenceY = (point.y - targetLocation.y).toDouble()
        val center = target.mathematicalCenter
        val predicted = Location.create(floor(center.x + differenceX).toInt(), floor(center.y + differenceY).toInt(), plane)
        val moverCenter = mover.centerLocation
        val offsetX = (moverCenter.x - predicted.x).toDouble()
        val offsetY = (moverCenter.y - predicted.y).toDouble()
        val magnitude = sqrt(offsetX.pow(2.0) + offsetY.pow(2.0))
        val scale = target.size() + 1
        return predicted.transform(floor(offsetX / magnitude * scale).toInt(), floor(offsetY / magnitude * scale).toInt(), 0)
    }

    /**
     * Finds an adjacent location when the mover overlaps the destination.
     */
    private fun findBorderLocation(target: Node): Location? {
        val size = target.size()
        val current = mover.location
        val centerDest = target.location.transform(size shr 1, size shr 1, 0)
        val center = current.transform(mover.size() shr 1, mover.size() shr 1, 0)
        var direction = Direction.getLogicalDirection(centerDest, center)
        val delta = Location.getDelta(target.location, current)
        val supplier = Pathfinder.clippingSupplier(mover)
        val validator = StepValidator(supplier)
        val collision = if (pathfinder is BfsPathfinder) supplier.routeMovementStrategy() else CollisionStrategies.Normal
        val moverSize = mover.size()
        repeat(4) {
            val amount = when (direction) {
                Direction.NORTH -> size - delta.y
                Direction.EAST -> size - delta.x
                Direction.SOUTH -> moverSize + delta.y
                Direction.WEST -> moverSize + delta.x
                else -> return null
            }
            if (validator.canTravelStraight(current.z, current.x, current.y,
                    direction.stepX, direction.stepY, moverSize, amount, collision)) {
                return current.transform(direction, amount)
            }
            direction = Direction.get((direction.toInteger() + 1) and 3)
        }
        return null
    }

    private fun isInsideEntity(location: Location, target: Node): Boolean {
        if (target !is Entity || target.walkingQueue.isMoving) return false
        val loc = target.location
        val size = target.size()
        return RectangleBoundaryUtils.collides(location.x, location.y, loc.x, loc.y, mover.size(), mover.size(), size, size)
    }

    fun isForceRun(): Boolean = forceRun

    fun setForceRun(forceRun: Boolean) {
        this.forceRun = forceRun
    }

    /**
     * Sets the current destination and invalidates the previous route.
     */
    fun setDestination(destination: Node?) {
        this.destination = destination
        targetContext = (destination as? NPC)?.interactionContext
        queuedValidation = null
        previousLoc = null
        interactLocation = null
        usingTruncatedPath = false
        resetRetry()
    }
}
