package core.game.interaction

import core.game.global.action.DoorActionHandler
import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.item.GroundItem
import core.game.node.scenery.Scenery
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.map.path.SmartPathfinder
import core.game.world.map.path.Pathfinder
import core.game.world.map.path.target.TargetStrategy
import kotlin.math.abs

/**
 * Resolves explicit approach locations for nodes and following movement.
 *
 * @author Emperor
 */
open class DestinationFlag {
    open fun getDestination(mover: Entity, node: Node): Location? = node.location

    /**
     * Leaves ground items, wall decorations with side checks, and rectangular scenery as nodes for RSMod.
     * Explicit approaches, doors and non-RSMod movement retain their destination rules.
     */
    fun getRoutingDestination(mover: Entity, node: Node, finder: Pathfinder): Location? {
        if (this === ITEM && finder is SmartPathfinder && node is GroundItem) return null
        if (this === OBJECT && finder is SmartPathfinder && node is Scenery &&
            TargetStrategy.usesSceneryShape(node)) return null
        return getDestination(mover, node)
    }

    open fun checkTraversal(location: Location, direction: Direction): Boolean =
        Direction.get((direction.toInteger() + 2) % 4).canMove(location)

    /**
     * Finds an accessible approach tile around a node, starting with the suggested side.
     */
    fun getClosestTo(mover: Entity, node: Node, suggested: Location): Location {
        val target = node.location
        val size = node.size()
        var suggestion = suggested
        var direction = when {
            suggestion.x < target.x -> Direction.EAST
            suggestion.x - target.x >= size -> Direction.WEST
            suggestion.y - target.y >= size -> Direction.SOUTH
            else -> Direction.NORTH
        }
        var distance = 9999.9
        var destination = suggestion
        repeat(4) {
            for (i in 0..size) {
                for (j in 0 until if (i == 0) 1 else 2) {
                    val current = Direction.get((direction.toInteger() + if (j == 1) 3 else 1) % 4)
                    val loc = suggestion.transform(current.stepX * i, current.stepY * i, 0)
                    if (direction.toInteger() % 2 == 0) {
                        if (loc.x !in target.x until target.x + size) continue
                    } else if (loc.y !in target.y until target.y + size) continue
                    if (checkTraversal(loc, direction)) {
                        val dist = mover.location.getDistance(loc)
                        if (dist < distance) {
                            distance = dist
                            destination = loc
                        }
                    }
                }
            }
            direction = Direction.get((direction.toInteger() + 1) % 4)
            val offsetX = abs(direction.stepY * (size shr 1))
            val offsetY = abs(direction.stepX * (size shr 1))
            val scale = if (direction.toInteger() < 2) 1 else size
            suggestion = target.transform(-direction.stepX * scale + offsetX, -direction.stepY * scale + offsetY, 0)
        }
        return destination
    }

    protected fun adjustForMover(mover: Entity, target: Node, location: Location): Location {
        val offset = mover.size() - 1
        if (offset <= 0) return location
        return location.transform(
            if (location.x < target.location.x) -offset else 0,
            if (location.y < target.location.y) -offset else 0,
            0
        )
    }

    companion object {
        @JvmField val LOCATION = DestinationFlag()

        @JvmField val ENTITY = object : DestinationFlag() {
            override fun getDestination(mover: Entity, node: Node): Location {
                val location = getClosestTo(mover, node, node.location.transform(0, -1, 0))
                return adjustForMover(mover, node, location)
            }
        }

        @JvmField val FOLLOW_ENTITY = object : DestinationFlag() {
            override fun getDestination(mover: Entity, node: Node): Location {
                val direction = node.direction
                var location = node.location.transform(-direction.stepX, -direction.stepY, 0)
                if (!checkTraversal(location, direction)) location = getClosestTo(mover, node, location)
                return adjustForMover(mover, node, location)
            }
        }

        @JvmField val ITEM = object : DestinationFlag() {
            override fun getDestination(mover: Entity, node: Node): Location =
                if (RegionManager.isTeleportPermitted(node.location)) node.location
                else getClosestTo(mover, node, node.location.transform(1, 0, 0))
        }

        @JvmField val OBJECT = object : DestinationFlag() {
            override fun getDestination(mover: Entity, node: Node): Location? {
                val scenery = node as Scenery
                if (scenery.type < 4 || scenery.type == 9) return DoorActionHandler.getDestination(mover, scenery)
                if (scenery.type == 4 || scenery.type == 5) return scenery.location
                val preferred = Direction.forWalkFlag(scenery.definition.walkingFlag, scenery.rotation)
                val direction = preferred ?: Direction.getLogicalDirection(scenery.location, mover.location)
                return SceneryApproach.find(scenery, direction, if (preferred == null) 4 else 1, mover.location)
            }

            override fun checkTraversal(location: Location, direction: Direction): Boolean =
                RegionManager.isTeleportPermitted(location) && direction.canMove(location)
        }
    }
}

/**
 * Finds a walkable tile along the sides of scenery for explicit approaches and ladder landings.
 */
internal object SceneryApproach {
    fun find(scenery: Scenery, firstSide: Direction, sideCount: Int, origin: Location? = null): Location? {
        val rotated = scenery.rotation % 2 != 0
        val sizeX = if (rotated) scenery.definition.sizeY else scenery.definition.sizeX
        val sizeY = if (rotated) scenery.definition.sizeX else scenery.definition.sizeY
        var direction = firstSide
        var closest: Location? = null
        var distance = 9999.9
        repeat(sideCount) {
            val horizontal = direction.stepX != 0
            val x = if (direction.stepX > 0) sizeX else direction.stepX
            val y = if (direction.stepY > 0) sizeY else direction.stepY
            for (offset in 0 until if (horizontal) sizeY else sizeX) {
                val location = scenery.location.transform(if (horizontal) x else offset, if (horizontal) offset else y, 0)
                if (!RegionManager.isTeleportPermitted(location) || !direction.canMove(location)) continue
                if (origin == null) return location
                val dist = origin.getDistance(location)
                if (dist < distance) {
                    distance = dist
                    closest = location
                }
            }
            direction = Direction.get((direction.toInteger() + 1) % 4)
        }
        return closest
    }
}
