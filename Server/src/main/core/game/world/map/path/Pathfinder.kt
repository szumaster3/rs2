package core.game.world.map.path

import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.world.map.path.target.TargetStrategy
import core.game.node.entity.player.Player
import core.game.world.map.Direction
import core.game.world.map.Location

/**
 * Selects routing and clipping rules for movement towards a tile, entity or scenery.
 */
abstract class Pathfinder {
    /**
     * Finds a route using the supplied footprint, target geometry and collision flags.
     */
    fun find(
        start: Location, size: Int, end: Location, sizeX: Int, sizeY: Int,
        rotation: Int, type: Int, walkingFlag: Int, near: Boolean, clipMaskSupplier: ClipMaskSupplier
    ): Path = route(start, size, end, TargetStrategy.fromParameters(sizeX, sizeY, rotation, type, walkingFlag),
        near, clipMaskSupplier)

    internal abstract fun route(
        start: Location, size: Int, end: Location, target: TargetStrategy,
        near: Boolean, clipMaskSupplier: ClipMaskSupplier
    ): Path

    /**
     * A pulse keeps the original destination while walking successive local segments.
     */
    internal class MovementRoute(val path: Path, val truncated: Boolean)

    internal fun planMovement(mover: Entity, destination: Node, avoidEntities: Boolean): MovementRoute {
        val segment = PathRange.truncate(mover.location, destination.location, PathRange.limit(mover.size(), mover is NPC))
        val next = segment ?: destination
        val path = if (avoidEntities) findAvoidingEntities(mover, next, true, this)
            else find(mover, next, true, this)
        return MovementRoute(path, segment != null)
    }

    /**
     * Only replace an existing queue when a usable route was found.
     */
    fun walkTo(mover: Entity, destination: Node, near: Boolean): Boolean {
        if (mover.location == null || destination.location == null || !destination.isActive ||
            mover.locks.isMovementLocked() || mover.updateMasks.isForceMoveActive()) return false
        val path = find(mover, destination, near, this)
        if (!path.isSuccessful || (!near && path.isMoveNear)) return false
        path.walkValidated(mover)
        return true
    }

    companion object {

        @JvmField val SMART = SmartPathfinder()
        @JvmField val DIRECT: Pathfinder = DirectPathfinder(false)
        @JvmField val PROJECTILE_MOVEMENT: Pathfinder = DirectPathfinder(true)

        internal fun forMover(mover: Entity): Pathfinder = when (mover) {
            is Player -> SMART
            is NPC -> mover.behavior?.getPathfinderOverride(mover) ?: DIRECT
            else -> DIRECT
        }

        internal fun canStep(entity: Entity, direction: Direction): Boolean {
            val origin = entity.location ?: return false
            val flags = clippingSupplier(entity)
            val validator = LiveStepValidator(flags, CollisionStrategyProvider.movement(flags, smart = true))
            if (!validator.canTravel(origin.z, origin.x, origin.y, direction.stepX, direction.stepY, entity.size(), 0)) return false
            val x = origin.x + direction.stepX
            val y = origin.y + direction.stepY
            if (EntityCollision.blocksMovement(entity, origin.z, origin.x, origin.y, x, y)) return false
            return !EntityCollision.hasStackingRestrictions(entity) ||
                !EntityCollision.blocksStacking(entity, Location.create(x, y, origin.z))
        }

        @JvmStatic
        fun find(mover: Entity, destination: Node): Path = find(mover, destination, true, SMART)

        @JvmStatic
        fun find(mover: Entity, destination: Node, near: Boolean, finder: Pathfinder): Path =
            find(mover, destination, near, finder, clippingSupplier(mover))

        /**
         * Resolves the collision provider used by an entity's routing and reach checks.
         */
        internal fun clippingSupplier(mover: Entity): ClipMaskSupplier =
            CollisionStrategyProvider.source(mover)

        /**
         * Finds a replacement RSMod route around blocking NPCs using a temporary collision snapshot.
         */
        @JvmStatic
        fun findAvoidingEntities(mover: Entity, destination: Node, near: Boolean, finder: Pathfinder): Path {
            val supplier = clippingSupplier(mover)
            if (finder !is SmartPathfinder) return find(mover, destination, near, finder, supplier)
            val start = mover.location
            val detour = EntityCollision.movementDetourSupplier(mover, supplier)
            val path = find(start, mover.size(), destination, near, finder, detour)
            if (detour !== supplier && path.getStepValidation() != null) {
                val strategy = CollisionStrategyProvider.movement(supplier, smart = true)
                path.setStepValidation(start.z, LiveStepValidator(supplier, strategy))
            }
            return path
        }

        @JvmStatic
        fun findWater(mover: Entity, destination: Node, near: Boolean, finder: Pathfinder): Path =
            find(mover, destination, near, finder, CollisionStrategyProvider.water)

        @JvmStatic
        fun find(mover: Entity, destination: Node, near: Boolean, finder: Pathfinder, clipMaskSupplier: ClipMaskSupplier): Path =
            find(mover.location, mover.size(), destination, near, finder, clipMaskSupplier)

        @JvmStatic
        fun find(start: Location, destination: Node): Path = find(start, destination, true, SMART)

        @JvmStatic
        fun find(start: Location, destination: Node, moverSize: Int): Path =
            find(start, moverSize, destination, true, SMART, WorldClipMaskSupplier)

        @JvmStatic
        fun find(start: Location, destination: Node, near: Boolean, finder: Pathfinder): Path =
            find(start, 1, destination, near, finder, WorldClipMaskSupplier)

        /**
         * Resolves the target footprint and access mask before starting the selected route search.
         */
        @JvmStatic
        fun find(start: Location, moverSize: Int, destination: Node, near: Boolean, finder: Pathfinder, clipMaskSupplier: ClipMaskSupplier): Path {
            val target = TargetStrategy.forNode(destination, exclusiveEntity = finder is SmartPathfinder)
            return finder.route(start, moverSize, destination.location, target, near, clipMaskSupplier)
        }
    }
}
