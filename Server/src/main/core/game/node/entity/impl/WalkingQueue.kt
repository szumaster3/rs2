package core.game.node.entity.impl

import core.api.hasTimerActive
import core.api.log
import core.game.interaction.MovementPulse
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.GroundItem
import core.game.node.item.Item
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.map.Point
import core.game.world.map.RegionManager
import core.game.world.map.build.DynamicRegion
import core.game.world.map.path.EntityCollision
import core.game.world.map.path.Path
import core.game.world.map.path.forEachLeg
import core.tools.Log
import shared.consts.Items
import java.util.ArrayDeque
import java.util.Deque
import kotlin.math.abs

private const val COORD_MASK = 0x3fff
private const val WALK_ONLY = Int.MIN_VALUE
private val EMPTY_WAYPOINTS = IntArray(0)

/**
 * Handles the execution of queued walking and running steps.
 * @author Emperor
 */
class WalkingQueue(private val entity: Entity) {
    // Store route waypoints, not individual tiles. The planned position must stay
    // independent of the entity's location so stale validated steps are rejected.
    private var waypoints = EMPTY_WAYPOINTS
    private var remaining = 0
    private var head = 0
    private var end = 0
    private var origin = false
    private var headX = 0
    private var headY = 0
    private val tailX get() = if (head == end) headX else waypointX(waypoints[end - 1])
    private val tailY get() = if (head == end) headY else waypointY(waypoints[end - 1])
    private var routeValidation: Path.StepValidation? = null
    private var exposed: Deque<Point>? = null

    // Scripts can retain and mutate both the deque and its Points. Once requested,
    // this same deque remains authoritative, including across resets.
    val queue: Deque<Point>
        get() {
            exposed?.let { return it }
            val points = ArrayDeque<Point>()
            if (origin) points.add(Point(headX, headY))
            visitWaypoints { x, y, dir, walkOnly ->
                points.add(Point(x, y, dir, dir.stepX, dir.stepY, walkOnly, routeValidation))
            }
            clearSteps()
            waypoints = EMPTY_WAYPOINTS
            exposed = points
            return points
        }

    private fun clearSteps() {
        exposed?.clear()
        head = 0
        end = 0
        remaining = 0
        origin = false
        routeValidation = null
    }

    private fun advance(): Direction {
        val target = waypoints[head]
        val x = waypointX(target)
        val y = waypointY(target)
        val direction = Direction.getDirection(x - headX, y - headY)
        headX += direction.stepX
        headY += direction.stepY
        remaining--
        if (headX == x && headY == y) {
            head++
            if (head == end) clearSteps()
        }
        return direction
    }

    internal val queuedCount: Int
        get() = exposed?.size ?: (remaining + if (origin) 1 else 0)

    internal fun endsAt(x: Int, y: Int, requireStep: Boolean = false): Boolean {
        val points = exposed
        if (points != null) {
            val last = points.peekLast() ?: return false
            return (!requireStep || last.direction != null) && last.x == x && last.y == y
        }
        return (head < end || (!requireStep && origin)) && tailX == x && tailY == y
    }

    /**
     * Visit future tiles in movement order, stopping when the visitor returns false.
     */
    internal inline fun visitQueuedTiles(visit: (Int, Int) -> Boolean) {
        val points = exposed
        if (points != null) {
            for (point in points) if (point.direction != null && !visit(point.x, point.y)) return
            return
        }
        visitWaypoints { x, y, _, _ -> if (!visit(x, y)) return }
    }

    private inline fun visitWaypoints(visit: (Int, Int, Direction, Boolean) -> Unit) {
        var x = headX
        var y = headY
        for (i in head until end) {
            val target = waypoints[i]
            forEachLeg(waypointX(target) - x, waypointY(target) - y) { dx, dy, length ->
                val direction = Direction.getDirection(dx, dy)
                repeat(length) {
                    x += dx
                    y += dy
                    visit(x, y, direction, target and WALK_ONLY != 0)
                }
            }
        }
    }

    private fun waypointX(id: Int) = (id ushr 14) and COORD_MASK
    private fun waypointY(id: Int) = id and COORD_MASK

    var walkDir: Int = -1
        private set
    var runDir: Int = -1
        private set
    var isRunning: Boolean = false
    var isRunDisabled: Boolean = false
    private var lastFootPrint: Location? = entity.location
    var footPrint: Location
        get() = lastFootPrint ?: entity.location
        set(value) { lastFootPrint = value }

    @JvmField
    var routeItems = ArrayList<GroundItem?>()

    /**
     * Executes up to two steps and synchronizes the entity with the world.
     */
    fun update() {
        walkDir = -1
        runDir = -1
        val player = entity as? Player
        if (entity.location == null) return
        if (updateTeleport() || entity.properties.isTeleporting) {
            player?.settings?.stopRest()
            return
        }
        if (player != null && updateRegion(entity.location, true)) return
        if (entity.updateMasks.isForceMoveActive()) {
            player?.settings?.stopRest()
            return
        }
        if (entity.locks.isStationaryAnimationLocked()) {
            reset()
            updateRunEnergy(false)
            return
        }
        if (hasTimerActive(entity, "frozen")) return
        if (player != null && hasSteps()) {
            player.settings.stopRest()
            if (player.settings.isStandingUpFromRest) {
                updateRunEnergy(false)
                return
            }
        }

        // The current-tile marker is not a movement step.
        origin = false
        var point = exposed?.pollFirst()
        if (point != null && point.direction == null) point = exposed?.pollFirst()
        val walkOnly = head < end && waypoints[head] and WALK_ONLY != 0
        val validation = point?.stepValidation ?: routeValidation
        val direction = if (head < end) advance() else point?.direction
        val plannedX = point?.x ?: headX
        val plannedY = point?.y ?: headY
        val hasPoint = point != null || direction != null
        if (player != null && (hasPoint || entity.inCombat())) player.settings.stopRest()
        if (!hasPoint) {
            updateRunEnergy(false)
            if (player != null && entity.getAttribute("routedraw", false)) clearRouteItems()
            return
        }
        val walkDirection = direction ?: return
        if (player != null && player.settings.runEnergy < 1.0) {
            isRunning = false
            player.settings.isRunToggled = false
        }

        val start = entity.location
        val dx = point?.diffX ?: walkDirection.stepX
        val dy = point?.diffY ?: walkDirection.stepY
        if (discardIfBlocked(start, plannedX, plannedY, dx, dy, validation)) {
            updateRunEnergy(false)
            return
        }
        val walk = start.transform(dx, dy, 0)
        var runDirection: Direction? = null
        var runValidation: Path.StepValidation? = null
        var runX = 0
        var runY = 0
        if (isRunningBoth && !(point?.isRunDisabled ?: walkOnly)) {
            val points = exposed
            val next = points?.peekFirst()
            runValidation = next?.stepValidation ?: routeValidation
            val dir = when {
                next != null && !next.isRunDisabled -> next.direction
                head < end && waypoints[head] and WALK_ONLY == 0 -> advance()
                else -> null
            }
            if (dir != null) {
                if (next != null) points.removeFirst()
                runX = next?.diffX ?: dir.stepX
                runY = next?.diffY ?: dir.stepY
                // A blocked second step cancels the run but preserves the walk.
                if (!discardIfBlocked(walk, next?.x ?: headX, next?.y ?: headY, runX, runY, runValidation)) {
                    runDirection = dir
                }
            }
        }
        // Capture the active dialogue before zone hooks can open a replacement.
        val interruptDialogue = player != null && !entity.locks.isMovementLocked() &&
            player.interfaceManager.shouldInterruptChatbox()
        val chatbox = if (interruptDialogue) player?.interfaceManager?.chatbox else null
        val dialogue = if (interruptDialogue) player?.dialogueInterpreter?.dialogue else null
        if (!entity.zoneMonitor.move(start, walk)) {
            notifyStackingBlocked(validation, walk)
            reset()
            updateRunEnergy(false)
            return
        }
        var dest = walk
        var resetAfterMove = false
        if (runDirection != null) {
            val run = walk.transform(runX, runY, 0)
            if (entity.zoneMonitor.move(walk, run)) {
                dest = run
            } else {
                notifyStackingBlocked(runValidation, run)
                runDirection = null
                resetAfterMove = true
            }
        }
        updateRunEnergy(runDirection != null)
        entity.direction = runDirection ?: walkDirection
        footPrint = start
        entity.location = dest
        if (resetAfterMove) reset()
        RegionManager.move(entity)
        if (player != null) {
            updateRegion(dest, false)
            if (interruptDialogue && start != dest && player.interfaceManager.chatbox === chatbox &&
                player.dialogueInterpreter.dialogue === dialogue) {
                player.interfaceManager.interruptChatbox()
            }
        }
        walkDir = walkDirection.ordinal
        runDir = runDirection?.ordinal ?: -1
    }

    /**
     * Checks a planned step and notifies its owning movement task when blocked.
     */
    private fun discardIfBlocked(from: Location, x: Int, y: Int, dx: Int, dy: Int, validation: Path.StepValidation?): Boolean {
        if (validation == null) return false
        val mapBlocked = !validation.canTravel(from.z, from.x, from.y, x, y, dx, dy, entity.size())
        val entityBlocked = !mapBlocked && EntityCollision.blocksMovement(entity, from.z, from.x, from.y, x, y)
        if (!mapBlocked && !entityBlocked) return false
        entity.updateMasks.cancelDeferredPlayerFacing()
        clearSteps()
        validation.notifyBlocked(entityBlocked)
        return true
    }

    /**
     * Requests an entity-aware replacement route when a multiway stacking rule rejects a step.
     */
    private fun notifyStackingBlocked(validation: Path.StepValidation?, destination: Location) {
        if (validation == null) return
        if (EntityCollision.hasStackingRestrictions(entity) && EntityCollision.blocksStacking(entity, destination)) {
            validation.notifyBlocked(true)
        }
    }

    private fun clearRouteItems() {
        for (item in routeItems) {
            if (item != null) RegionManager.getRegionPlane(item.location).remove(item)
        }
        routeItems.clear()
    }

    private fun getEnergyDrainRate(player: Player): Double {
        var rate = RunEnergy.drain(player.skills.getLevel(Skills.AGILITY), player.settings.weight)
        if (hasTimerActive(player, "hamstrung")) rate *= 4
        return rate
    }

    private fun getEnergyRestore(player: Player): Double = when {
        player.settings.isListeningToMusician -> 3.8 * 0.6
        player.settings.isResting -> 2.8 * 0.6
        else -> RunEnergy.regeneration(player.skills.getLevel(Skills.AGILITY))
    }

    /**
     * Drains energy for an executed running step or restores energy otherwise.
     */
    fun updateRunEnergy(decrease: Boolean) {
        val player = entity as? Player ?: return
        if (!decrease && player.settings.runEnergy >= 100.0) return
        player.settings.updateRunEnergy(if (decrease) getEnergyDrainRate(player) else -getEnergyRestore(player))
    }

    /**
     * Applies a pending teleport and resets the queue to the destination tile.
     */
    @JvmOverloads
    fun updateTeleport(forceMoveLanding: Boolean = false): Boolean {
        val destination = entity.properties.teleportLocation ?: return false
        if (entity is Player && !forceMoveLanding) entity.updateMasks.cancelForceMove()
        entity.location = destination
        entity.properties.teleportLocation = null
        reset(false)
        if (entity is Player) checkSceneGraph(entity, destination)
        RegionManager.move(entity)
        footPrint = entity.location
        entity.properties.isTeleporting = true
        return true
    }

    private fun checkSceneGraph(player: Player, location: Location) {
        val flags = player.playerFlags
        val last = flags.lastSceneGraph ?: location
        if (flags.isDynamicScene != (RegionManager.forId(location.regionId) is DynamicRegion) ||
            abs(last.regionX - location.regionX) >= 4 || abs(last.regionY - location.regionY) >= 4) {
            flags.isUpdateSceneGraph = true
        }
    }

    /**
     * Checks whether a player needs to rebuild the scene graph.
     */
    fun updateRegion(location: Location, move: Boolean): Boolean {
        val player = entity as Player
        checkSceneGraph(player, location)
        if (move && player.playerFlags.isUpdateSceneGraph) {
            RegionManager.move(entity)
            return true
        }
        return false
    }

    /**
     * Moves the entity back to its previous footprint.
     */
    fun walkBack() {
        entity.pulseManager.clear()
        reset()
        addPath(footPrint.x, footPrint.y)
    }

    /**
     * Install one route and associate its live checks with the pulse that can replan it.
     */
    internal fun replaceRoute(
        path: Path, forceRun: Boolean = false, validate: Boolean = true, movement: MovementPulse? = null
    ): Path.StepValidation? {
        val validation = if (validate) path.getStepValidation() else null
        if (movement != null) validation?.bindMovement(movement)
        reset(forceRun || isRunning)
        path.appendTo(this, validation, entity.getAttribute("routedraw", false))
        return validation
    }

    fun addPath(x: Int, y: Int) = addPath(x, y, isRunDisabled, null)

    fun addPath(x: Int, y: Int, runDisabled: Boolean) = addPath(x, y, runDisabled, null)

    /**
     * Queues walking steps using the collision rules of the pathfinder route.
     */
    fun addPath(x: Int, y: Int, validation: Path.StepValidation?) = addPath(x, y, isRunDisabled, validation)

    private fun appendWaypoint(x: Int, y: Int, runDisabled: Boolean, validation: Path.StepValidation?): Boolean {
        if (exposed != null) return false
        if (x == tailX && y == tailY) return true
        // Preserve arbitrary script coordinates and mixed validators without truncating them.
        if (x !in 0..COORD_MASK || y !in 0..COORD_MASK || tailX !in 0..COORD_MASK || tailY !in 0..COORD_MASK ||
            (head != end && routeValidation !== validation)) return false
        if (end == waypoints.size && head != 0) {
            waypoints.copyInto(waypoints, 0, head, end)
            end -= head
            head = 0
        }
        if (end == waypoints.size) {
            val capacity = if (end == 0) (if (entity is Player) 25 else 1) else end * 2
            waypoints = waypoints.copyOf(capacity)
        }
        routeValidation = validation
        remaining += maxOf(abs(x - tailX), abs(y - tailY))
        waypoints[end++] = (x shl 14) or y or (if (runDisabled) WALK_ONLY else 0)
        return true
    }

    private fun addPath(x: Int, y: Int, runDisabled: Boolean, validation: Path.StepValidation?) {
        if (!hasPath()) return
        if (entity is Player && entity.getAttribute("routedraw", false)) {
            val point = queue.peekLast() ?: return
            val item = GroundItem(Item(Items.ABYSSAL_WHIP_13444), Location.create(x, y, entity.location.z), entity)
            routeItems.add(item)
            RegionManager.getRegionPlane(item.location).add(item)
            // Drawing the marker may have triggered a world hook that replaced this route.
            if (queue.peekLast() !== point) return
        }
        if (appendWaypoint(x, y, runDisabled, validation)) return
        val points = queue
        val point = points.peekLast() ?: return
        var tileX = point.x
        var tileY = point.y
        forEachLeg(x - tileX, y - tileY) { dx, dy, length ->
            val direction = Direction.getDirection(dx, dy)
            repeat(length) {
                tileX += dx
                tileY += dy
                points.add(Point(tileX, tileY, direction, dx, dy, runDisabled, validation))
            }
        }
    }

    /**
     * Explicit single steps supplied by scripts do not carry a route validator.
     */
    fun addPoint(x: Int, y: Int, runDisabled: Boolean) {
        if (!hasPath()) return
        val previous = exposed?.peekLast()
        val dx = x - (previous?.x ?: tailX)
        val dy = y - (previous?.y ?: tailY)
        if (dx == 0 && dy == 0) return
        val direction = Direction.getDirection(dx, dy)
        if (dx == direction.stepX && dy == direction.stepY && appendWaypoint(x, y, runDisabled, null)) return
        queue.add(Point(x, y, direction, dx, dy, runDisabled, null))
    }

    val isRunningBoth: Boolean
        get() = !isRunDisabled && ((entity as? Player)?.settings?.isRunToggled == true || isRunning)

    fun hasPath(): Boolean = exposed?.isNotEmpty() ?: (origin || head < end)

    /**
     * Returns whether at least one movement step remains, excluding the current-tile marker.
     */
    fun hasSteps(): Boolean {
        val points = exposed ?: return head < end
        val first = points.peekFirst() ?: return false
        return first.direction != null || points.size > 1
    }

    /**
     * Ignore the current-tile marker when checking who owns the next step.
     */
    internal fun ownsRoute(validation: Path.StepValidation?): Boolean {
        if (validation == null) return false
        if (exposed == null) return routeValidation === validation && head < end
        val first = queue.peekFirst() ?: return false
        if (first.direction != null) return first.stepValidation === validation
        return queue.firstOrNull { it.direction != null }?.stepValidation === validation
    }

    /**
     * Clears a planned route only if it still owns the queued steps.
     */
    fun clearRoute(validation: Path.StepValidation?) {
        if (validation != null && (routeValidation === validation || exposed?.any { it.stepValidation === validation } == true)) reset()
    }

    val isMoving: Boolean
        get() = walkDir != -1 || runDir != -1

    fun reset() = reset(isRunning)

    /**
     * Resets the walking queue to the entity's current tile.
     */
    fun reset(running: Boolean) {
        entity.updateMasks.cancelDeferredPlayerFacing()
        clearSteps()
        isRunning = running
        val loc = entity.location
        if (loc == null) {
            log(javaClass, Log.ERR, "The entity location provided was null. Are you sure anything down the stack trace isn't providing an NPC with a null location?")
            return
        }
        val points = exposed
        if (points != null) {
            points.add(Point(loc.x, loc.y))
        } else {
            origin = true
            headX = loc.x
            headY = loc.y
        }
    }
}
