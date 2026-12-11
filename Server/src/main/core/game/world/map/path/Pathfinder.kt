package core.game.world.map.path

import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.item.GroundItem
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.map.path.clip.MovementClipping
import core.game.world.map.path.reach.ObjectAccessFlag
import core.game.world.map.path.clip.EntityClipping
import core.game.world.map.path.clip.WorldClipMaskSupplier
import core.game.world.map.path.clip.routeMovementStrategy

/**
 * Selects routing and clipping rules for movement towards a tile, entity or scenery.
 */
abstract class Pathfinder {
    /**
     * Finds a route using the supplied footprint, target geometry and collision flags.
     */
    abstract fun find(
        start: Location, size: Int, end: Location, sizeX: Int, sizeY: Int,
        rotation: Int, type: Int, walkingFlag: Int, near: Boolean, clipMaskSupplier: ClipMaskSupplier
    ): Path

    companion object {
        internal const val ENTITY_TARGET_TYPE = -1

        @JvmField val SMART = BfsPathfinder()
        @JvmField val DUMB: Pathfinder = DumbPathfinder(false)
        @JvmField val PROJECTILE_MOVEMENT: Pathfinder = DumbPathfinder(true)

        @JvmStatic
        fun find(mover: Entity, destination: Node): Path = find(mover, destination, true, SMART)

        @JvmStatic
        fun find(mover: Entity, destination: Node, near: Boolean, finder: Pathfinder): Path =
            find(mover, destination, near, finder, clippingSupplier(mover))

        /**
         * Resolves the collision provider used by an entity's routing and reach checks.
         */
        internal fun clippingSupplier(mover: Entity): ClipMaskSupplier =
            (if (mover is NPC) mover.behavior?.getClippingSupplier(mover) else null) ?: WorldClipMaskSupplier

        /**
         * Finds a replacement BFS route around blocking NPCs using a temporary collision snapshot.
         */
        @JvmStatic
        fun findAvoidingEntities(mover: Entity, destination: Node, near: Boolean, finder: Pathfinder): Path {
            val supplier = clippingSupplier(mover)
            if (finder !is BfsPathfinder) return find(mover, destination, near, finder, supplier)
            val start = mover.location
            val detour = EntityClipping.movementDetourSupplier(mover, supplier)
            val path = find(start, mover.size(), destination, near, finder, detour)
            if (detour !== supplier && path.getStepValidation() != null) {
                path.setStepValidation(start.z, MovementClipping(supplier), supplier.routeMovementStrategy())
            }
            return path
        }

        @JvmStatic
        fun findWater(mover: Entity, destination: Node, near: Boolean, finder: Pathfinder): Path =
            find(mover, destination, near, finder, ClipMaskSupplier { z, x, y -> RegionManager.getWaterClipFlag(z, x, y) })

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
            return resolveTarget(destination, finder is BfsPathfinder) { end, sizeX, sizeY, rotation, type, walkingFlag ->
                finder.find(start, moverSize, end, sizeX, sizeY, rotation, type, walkingFlag, near, clipMaskSupplier)
            }
        }

        /**
         * Checks exact BFS reachability using the same target geometry as route construction.
         */
        internal fun canReach(start: Location, moverSize: Int, destination: Node, clipMaskSupplier: ClipMaskSupplier): Boolean =
            resolveTarget(destination, true) { end, sizeX, sizeY, rotation, type, walkingFlag ->
                SMART.canReach(start, moverSize, end, sizeX, sizeY, rotation, type, walkingFlag, clipMaskSupplier)
            }

        private inline fun <T> resolveTarget(
            destination: Node, bfs: Boolean,
            action: (Location, Int, Int, Int, Int, Int) -> T
        ): T {
            if (destination is Scenery) {
                val type = destination.type
                val rotation = destination.rotation
                if (type == 10 || type == 11 || type == 22) {
                    val definition = destination.definition
                    val sizeX = if (rotation % 2 == 0) definition.sizeX else definition.sizeY
                    val sizeY = if (rotation % 2 == 0) definition.sizeY else definition.sizeX
                    val walkingFlag = ObjectAccessFlag.rotate(definition.walkingFlag, rotation)
                    return action(destination.location, sizeX, sizeY, 0, 0, walkingFlag)
                }
                return action(destination.location, 0, 0, rotation, 1 + type, 0)
            }
            val size = when {
                destination is Entity -> destination.size()
                destination is GroundItem && !RegionManager.isTeleportPermitted(destination.location) -> 1
                else -> 0
            }
            val type = if (destination is Entity && bfs) ENTITY_TARGET_TYPE else 0
            return action(destination.location, size, size, 0, type, 0)
        }
    }
}
