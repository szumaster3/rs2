package core.game.world.map.path

import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.npc.NPC
import core.game.world.repository.Repository
import core.game.world.map.Location
import core.game.world.map.MapDistance
import core.game.world.map.RegionManager
import org.rsmod.game.pathfinder.reach.RectangleBoundaryUtils
import org.rsmod.game.pathfinder.flag.CollisionFlag
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Tracks blocking NPCs and checks player occupancy independently of map clipping.
 * Locations and sizes are read from live NPCs, so overlapping occupants cannot clear one another.
 *
 * Movement blocking is selective: NPCs may block players, other NPCs, or both.
 * Normal RSMod searches remain independent of entity collision; live steps and replacement routes
 * use the same mover-specific rules. Projectile blocking is configured separately.
 *
 * Source: [osrs-docs.com](https://osrs-docs.com/docs/mechanics/entity-collision/)
 */
object EntityCollision {
    private val blockers = CopyOnWriteArrayList<NPC>()

    /**
     * Registers an active NPC according to its current collision options.
     */
    @JvmStatic
    fun refresh(npc: NPC) {
        if (npc.isActive && (npc.blocksMovement() || npc.blocksLineOfSight())) {
            blockers.addIfAbsent(npc)
        } else {
            unregister(npc)
        }
    }

    @JvmStatic
    fun unregister(npc: NPC) {
        blockers.remove(npc)
    }

    /**
     * Only an NPC overlapping the sight rectangle needs a local collision overlay.
     */
    internal fun hasProjectileBlockers(
        source: Node?, target: Node?, plane: Int, minX: Int, minY: Int, maxX: Int, maxY: Int
    ): Boolean {
        for (npc in blockers) {
            if (npc === source || npc === target || !npc.blocksLineOfSight()) continue
            val loc = npc.location ?: continue
            if (loc.z != plane || loc.x > maxX || loc.y > maxY) continue
            val size = npc.size()
            if (loc.x + size > minX && loc.y + size > minY && isPresent(npc)) return true
        }
        return false
    }

    /**
     * Checks newly entered tiles of a normal movement step against blocking entities.
     * Existing overlapping tiles do not prevent an entity from stepping out of an overlap.
     */
    @JvmStatic
    fun blocksMovement(mover: Entity, z: Int, x: Int, y: Int, destX: Int, destY: Int): Boolean {
        val size = mover.size()
        if (mover !is NPC || mover.isBlockedByNpcs) {
            for (npc in blockers) {
                if (npc === mover || !entersFootprint(npc, z, x, y, destX, destY, size)) continue
                if (isPresent(npc) && npc.blocksMovement(mover)) return true
            }
        }
        if (mover is NPC && mover.isBlockedByPlayers) {
            for (player in Repository.players) {
                if (entersFootprint(player, z, x, y, destX, destY, size) && isPresent(player)) return true
            }
        }
        return false
    }

    /**
     * Checks the additional NPC stacking restrictions of a multiway combat zone.
     * Unlike ordinary occupancy checks, these restrictions also apply to scripted walking.
     */
    fun blocksStacking(mover: Entity, destination: Location): Boolean {
        val size = mover.size()
        forEachStackingBlocker(mover) { npc ->
            val loc = npc.location ?: return@forEachStackingBlocker
            if (loc.z != destination.z) return@forEachStackingBlocker
            val npcSize = npc.size()
            if (RectangleBoundaryUtils.collides(destination.x, destination.y, loc.x, loc.y,
                    size, size, npcSize, npcSize)) return true
        }
        return false
    }

    /**
     * Determines whether the mover is subject to the multiway stacking rules.
     */
    fun hasStackingRestrictions(mover: Entity): Boolean =
        !mover.properties.isNPCWalkable && mover.zoneMonitor.isInZone("Multicombat")

    private inline fun forEachStackingBlocker(mover: Entity, action: (NPC) -> Unit) {
        if (mover.properties.isNPCWalkable) return
        for (npc in RegionManager.getLocalNpcs(mover, MapDistance.RENDERING.distance / 2)) {
            if (npc !== mover && !npc.isInvisible && npc.definition.hasAttackOption() &&
                npc.behavior.blocksStacking(npc, mover)) action(npc)
        }
    }

    private fun entersFootprint(
        occupant: Entity, z: Int, x: Int, y: Int, destX: Int, destY: Int, size: Int,
    ): Boolean {
        val loc = occupant.location ?: return false
        if (loc.z != z) return false
        val occupantSize = occupant.size()
        val minX = maxOf(destX, loc.x)
        val minY = maxOf(destY, loc.y)
        val maxX = minOf(destX + size, loc.x + occupantSize)
        val maxY = minOf(destY + size, loc.y + occupantSize)
        return minX < maxX && minY < maxY &&
            (minX < x || minY < y || maxX > x + size || maxY > y + size)
    }

    /**
     * Supplies a temporary snapshot of entities that block the mover for a replacement route.
     * Normal searches and live map flags remain independent of entity collision.
     */
    @JvmStatic
    fun movementDetourSupplier(mover: Entity, delegate: ClipMaskSupplier): ClipMaskSupplier {
        val origin = mover.location ?: return delegate
        val plane = origin.z
        val startX = origin.x
        val startY = origin.y
        val moverSize = mover.size()
        val occupied = ArrayList<Footprint>()
        val radius = DEFAULT_SEARCH_MAP_SIZE / 2 + 1
        fun addOccupant(occupant: Entity, requirePresence: Boolean = true) {
            val loc = occupant.location ?: return
            if (loc.z != plane || (requirePresence && !isPresent(occupant))) return
            val size = occupant.size()
            if (loc.x >= startX + radius || loc.y >= startY + radius ||
                loc.x + size <= startX - radius || loc.y + size <= startY - radius) return
            occupied.add(Footprint(loc.x, loc.y, loc.x + size, loc.y + size))
        }
        if (mover !is NPC || mover.isBlockedByNpcs) {
            for (npc in blockers) {
                if (npc !== mover && isPresent(npc) && npc.blocksMovement(mover)) addOccupant(npc)
            }
        }
        if (mover is NPC && mover.isBlockedByPlayers) {
            for (player in Repository.players) addOccupant(player)
        }
        if (hasStackingRestrictions(mover)) {
            forEachStackingBlocker(mover) { npc -> addOccupant(npc, requirePresence = false) }
        }
        if (occupied.isEmpty()) return delegate
        val occupancy = DetourOccupancy(occupied)
        return object : CollisionStrategyProvider.Detour(delegate) {
            private val detourBlocker = CollisionFlag.OBJECT or
                (if (delegate === WorldClipMaskSupplier) CollisionFlag.OBJECT_ROUTE_BLOCKER else 0)
            private fun alreadyOccupied(x: Int, y: Int): Boolean =
                x >= startX && x < startX + moverSize && y >= startY && y < startY + moverSize

            override fun getClippingFlag(z: Int, x: Int, y: Int): Int {
                val flag = delegate.getClippingFlag(z, x, y)
                if (z != plane || alreadyOccupied(x, y)) return flag
                return if (occupancy.contains(x, y)) flag or detourBlocker else flag
            }

            override fun readColumn(z: Int, x: Int, y: Int, length: Int, dest: IntArray, offset: Int) {
                delegate.readColumn(z, x, y, length, dest, offset)
                if (z != plane) return
                occupancy.forEachInColumn(x) { area ->
                    val from = maxOf(y, area.minY)
                    val to = minOf(y + length, area.maxY)
                    if (x >= startX && x < startX + moverSize) {
                        // Leave the mover's original footprint unmodified.
                        applyColumn(from, minOf(to, startY), y, dest, offset)
                        applyColumn(maxOf(from, startY + moverSize), to, y, dest, offset)
                    } else {
                        applyColumn(from, to, y, dest, offset)
                    }
                }
            }

            private fun applyColumn(from: Int, to: Int, y: Int, dest: IntArray, offset: Int) {
                for (tileY in from until to) {
                    val index = offset + tileY - y
                    dest[index] = dest[index] or detourBlocker
                }
            }
        }
    }

    /**
     * Indexes larger detour snapshots by their X intervals. Prefix maxima allow a column
     * to skip footprints entirely to its left, including when different sizes overlap.
     * Small snapshots use a linear scan without an additional index.
     */
    private class DetourOccupancy(private val areas: ArrayList<Footprint>) {
        private val prefixMaxX: IntArray? = if (areas.size >= 16) {
            areas.sortBy { it.minX }
            var maxX = Int.MIN_VALUE
            IntArray(areas.size) { i ->
                maxX = maxOf(maxX, areas[i].maxX)
                maxX
            }
        } else null

        private fun firstCandidate(x: Int): Int {
            val ends = prefixMaxX ?: return 0
            var low = 0
            var high = ends.size
            while (low < high) {
                val mid = (low + high) ushr 1
                if (ends[mid] <= x) low = mid + 1 else high = mid
            }
            return low
        }

        inline fun forEachInColumn(x: Int, action: (Footprint) -> Unit) {
            for (i in firstCandidate(x) until areas.size) {
                val area = areas[i]
                if (area.minX > x) {
                    if (prefixMaxX != null) break
                    continue
                }
                if (x < area.maxX) action(area)
            }
        }

        fun contains(x: Int, y: Int): Boolean {
            forEachInColumn(x) { area ->
                if (y >= area.minY && y < area.maxY) return true
            }
            return false
        }
    }

    private data class Footprint(val minX: Int, val minY: Int, val maxX: Int, val maxY: Int)

    /**
     * Checks a projectile tile, ignoring the attacker and the intended target themselves.
     */
    internal fun blocksProjectile(z: Int, x: Int, y: Int, source: Node?, target: Node?): Boolean {
        for (npc in blockers) {
            if (npc === source || npc === target || !npc.blocksLineOfSight()) continue
            val loc = npc.location ?: continue
            val size = npc.size()
            if (loc.z == z && x >= loc.x && x < loc.x + size && y >= loc.y && y < loc.y + size && isPresent(npc)) return true
        }
        return false
    }

    private fun isPresent(entity: Entity): Boolean = entity.isActive && !entity.isInvisible && !DeathTask.isDead(entity)
}
