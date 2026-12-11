package core.game.node.entity.impl

import core.api.hasTimerActive
import core.api.log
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
import core.game.world.map.path.clip.EntityClipping
import core.game.world.map.path.Path
import core.tools.Log
import shared.consts.Items
import java.util.ArrayDeque
import java.util.Deque
import kotlin.math.abs

/**
 * Handles the execution of queued walking and running steps.
 * @author Emperor
 */
class WalkingQueue(private val entity: Entity) {
    val queue: Deque<Point> = ArrayDeque()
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
        var point = queue.pollFirst()
        if (point != null && point.direction == null) point = queue.pollFirst()
        if (player != null && (point != null || entity.inCombat())) player.settings.stopRest()
        if (point == null) {
            updateRunEnergy(false)
            if (player != null && entity.getAttribute("routedraw", false)) clearRouteItems()
            return
        }
        val walkDirection = point.direction ?: return
        if (player != null && player.settings.runEnergy < 1.0) {
            isRunning = false
            player.settings.isRunToggled = false
        }

        val start = entity.location
        if (discardIfBlocked(start.z, start.x, start.y, point)) {
            updateRunEnergy(false)
            return
        }
        val next = queue.peekFirst()
        var runPoint = if (isRunningBoth && !point.isRunDisabled && next != null &&
            !next.isRunDisabled && next.direction != null) queue.pollFirst() else null
        if (runPoint != null && discardIfBlocked(start.z, start.x + point.diffX, start.y + point.diffY, runPoint)) {
            runPoint = null
        }

        val walk = start.transform(point.diffX, point.diffY, 0)
        // Capture the active dialogue before zone hooks can open a replacement.
        val interruptDialogue = player != null && !entity.locks.isMovementLocked() &&
            player.interfaceManager.hasMovementInterruptibleChatbox()
        val chatbox = if (interruptDialogue) player?.interfaceManager?.chatbox else null
        val dialogue = if (interruptDialogue) player?.dialogueInterpreter?.dialogue else null
        if (!entity.zoneMonitor.move(start, walk)) {
            notifyStackingBlocked(point, walk)
            reset()
            updateRunEnergy(false)
            return
        }
        var dest = walk
        var resetAfterMove = false
        if (runPoint != null) {
            val run = walk.transform(runPoint.diffX, runPoint.diffY, 0)
            if (entity.zoneMonitor.move(walk, run)) {
                dest = run
            } else {
                notifyStackingBlocked(runPoint, run)
                runPoint = null
                resetAfterMove = true
            }
        }
        updateRunEnergy(runPoint != null)
        entity.direction = runPoint?.direction ?: walkDirection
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
        runDir = runPoint?.direction?.ordinal ?: -1
    }

    /**
     * Checks a planned step and notifies its owning movement task when blocked.
     */
    private fun discardIfBlocked(plane: Int, x: Int, y: Int, point: Point): Boolean {
        val validation = point.stepValidation ?: return false
        val mapBlocked = !validation.canTravel(plane, x, y, point, entity.size())
        val entityBlocked = !mapBlocked && EntityClipping.blocksMovement(entity, plane, x, y, point.x, point.y)
        if (!mapBlocked && !entityBlocked) return false
        entity.updateMasks.cancelDeferredPlayerFacing()
        queue.clear()
        validation.notifyBlocked(entityBlocked)
        return true
    }

    /**
     * Requests an entity-aware replacement route when a multiway stacking rule rejects a step.
     */
    private fun notifyStackingBlocked(point: Point, destination: Location) {
        val validation = point.stepValidation ?: return
        if (EntityClipping.hasStackingRestrictions(entity) && EntityClipping.blocksStacking(entity, destination)) {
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
        var rate = 0.55
        if (player.settings.weight > 0.0) rate *= 1 + player.settings.weight / 100
        if (hasTimerActive(player, "hamstrung")) rate *= 4
        return rate
    }

    private fun getEnergyRestore(player: Player): Double = when {
        player.settings.isListeningToMusician -> 3.8 * 0.6
        player.settings.isResting -> 2.8 * 0.6
        else -> 100 / ((175 - player.skills.getLevel(Skills.AGILITY)) / 0.6)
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

    fun addPath(x: Int, y: Int) = addPath(x, y, isRunDisabled, null)

    fun addPath(x: Int, y: Int, runDisabled: Boolean) = addPath(x, y, runDisabled, null)

    /**
     * Queues walking steps using the collision rules of the pathfinder route.
     */
    fun addPath(x: Int, y: Int, validation: Path.StepValidation?) = addPath(x, y, isRunDisabled, validation)

    private fun addPath(x: Int, y: Int, runDisabled: Boolean, validation: Path.StepValidation?) {
        val point = queue.peekLast() ?: return
        if (entity is Player && entity.getAttribute("routedraw", false)) {
            val item = GroundItem(Item(Items.ABYSSAL_WHIP_13444), Location.create(x, y, entity.location.z), entity)
            routeItems.add(item)
            RegionManager.getRegionPlane(item.location).add(item)
        }
        var previous = queue.peekLast() ?: return
        var dx = x - point.x
        var dy = y - point.y
        // Route drawing can invoke world hooks before the queue tail is read again.
        if (previous !== point || dx == Int.MIN_VALUE || dy == Int.MIN_VALUE) {
            repeat(maxOf(abs(dx), abs(dy))) {
                dx -= dx.compareTo(0)
                dy -= dy.compareTo(0)
                previous = appendPoint(previous, x - dx, y - dy, runDisabled, validation)
            }
            return
        }
        val distanceX = abs(dx)
        val distanceY = abs(dy)
        val diagonalSteps = minOf(distanceX, distanceY)
        val stepX = dx.compareTo(0)
        val stepY = dy.compareTo(0)
        var currentX = point.x
        var currentY = point.y
        if (diagonalSteps > 0) {
            val direction = Direction.getDirection(stepX, stepY)
            repeat(diagonalSteps) {
                currentX += stepX
                currentY += stepY
                queue.add(Point(currentX, currentY, direction, stepX, stepY, runDisabled, validation))
            }
        }
        val straightSteps = maxOf(distanceX, distanceY) - diagonalSteps
        if (straightSteps > 0) {
            val straightX = if (distanceX > distanceY) stepX else 0
            val straightY = if (distanceY > distanceX) stepY else 0
            val direction = Direction.getDirection(straightX, straightY)
            repeat(straightSteps) {
                currentX += straightX
                currentY += straightY
                queue.add(Point(currentX, currentY, direction, straightX, straightY, runDisabled, validation))
            }
        }
    }

    fun addPoint(x: Int, y: Int, runDisabled: Boolean) {
        val previous = queue.peekLast() ?: return
        appendPoint(previous, x, y, runDisabled, null)
    }

    private fun appendPoint(previous: Point, x: Int, y: Int, runDisabled: Boolean, validation: Path.StepValidation?): Point {
        val dx = x - previous.x
        val dy = y - previous.y
        if (dx == 0 && dy == 0) return previous
        val point = Point(x, y, Direction.getDirection(dx, dy), dx, dy, runDisabled, validation)
        queue.add(point)
        return point
    }

    val isRunningBoth: Boolean
        get() = !isRunDisabled && ((entity as? Player)?.settings?.isRunToggled == true || isRunning)

    fun hasPath(): Boolean = queue.isNotEmpty()

    /**
     * Returns whether at least one movement step remains, excluding the current-tile marker.
     */
    fun hasSteps(): Boolean {
        val first = queue.peekFirst() ?: return false
        return first.direction != null || queue.size > 1
    }

    /**
     * Clears a planned route only if it still owns the queued steps.
     */
    fun clearRoute(validation: Path.StepValidation?) {
        if (validation != null && queue.any { it.stepValidation === validation }) reset()
    }

    val isMoving: Boolean
        get() = walkDir != -1 || runDir != -1

    fun reset() = reset(isRunning)

    /**
     * Resets the walking queue to the entity's current tile.
     */
    fun reset(running: Boolean) {
        entity.updateMasks.cancelDeferredPlayerFacing()
        queue.clear()
        isRunning = running
        val loc = entity.location
        if (loc == null) {
            log(javaClass, Log.ERR, "The entity location provided was null. Are you sure anything down the stack trace isn't providing an NPC with a null location?")
            return
        }
        queue.add(Point(loc.x, loc.y))
    }
}
