package core.game.world.map.path.target

import core.game.interaction.DestinationFlag
import core.game.interaction.OptionHandler
import core.game.interaction.UseWithHandler
import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.map.Point
import core.game.world.map.RegionManager
import core.game.world.map.path.SmartPathfinder
import core.game.world.map.path.Pathfinder
import core.game.world.map.path.CollisionStrategyProvider
import core.game.world.map.path.LiveStepValidator
import org.rsmod.game.pathfinder.reach.RectangleBoundaryUtils
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Resolves explicit approach tiles without losing the target's RSMod geometry.
 */
internal class MovementTarget(
    private val mover: Entity,
    private val pathfinder: Pathfinder,
    destination: Node?
) {
    var optionHandler: OptionHandler? = null
    var useHandler: UseWithHandler? = null
    // Combat creates its pulse without a destination and supplies victims later.
    private var automatic = destination != null
    var destinationFlag: DestinationFlag? = null
        set(value) {
            automatic = false
            field = value
        }
    var overrideMethod: ((Entity, Node) -> Location)? = null

    private fun flagFor(target: Node): DestinationFlag? =
        if (automatic && (target is NPC || target is Player)) DestinationFlag.ENTITY else destinationFlag

    fun usesEntityReach(target: Node): Boolean {
        if (pathfinder !is SmartPathfinder || target !is Entity || flagFor(target) !== DestinationFlag.ENTITY ||
            optionHandler != null || useHandler != null || overrideMethod != null ||
            mover.properties.combatPulse.getVictim() === target) return false
        return !target.walkingQueue.hasSteps() && !target.walkingQueue.isMoving
    }

    /**
     * Null leaves the original node as the pathfinder target.
     */
    fun approach(target: Node): Location? {
        val option = optionHandler
        val use = useHandler
        val explicit = when {
            option != null -> option.getDestination(mover, target)
            use != null -> use.getDestination(mover as Player, target)
            isInsideEntity(mover.location, target) -> findBorderLocation(target)
            else -> null
        }
        val tile = explicit ?: defaultApproach(target)
        return if (target is NPC && mover.properties.combatPulse.getVictim() !== target)
            intercept(tile ?: target.location, target) else tile
    }

    private fun defaultApproach(target: Node): Location? {
        val override = overrideMethod?.invoke(mover, target)
        if (override != null && override !== target.location) return override
        return flagFor(target)?.getRoutingDestination(mover, target, pathfinder)
    }

    fun allowsMovement(target: Node): Boolean {
        if (target !is Entity) return true
        val queue = target.walkingQueue
        val combat = target.properties.combatPulse
        if (!queue.hasSteps() || !combat.isRunning || combat.getVictim() !== mover) return true
        val point = queue.queue.peek()
        return queue.queue.size == 1 && point != null && point.x == target.location.x && point.y == target.location.y
    }

    private fun intercept(loc: Location, target: Entity): Location {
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
        if (magnitude == 0.0) return predicted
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
        val collision = CollisionStrategyProvider.movement(supplier, smart = pathfinder is SmartPathfinder)
        val validator = LiveStepValidator(supplier, collision)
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
                    direction.stepX, direction.stepY, moverSize, amount)) {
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
}
