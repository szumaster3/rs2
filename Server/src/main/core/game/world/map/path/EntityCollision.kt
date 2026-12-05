package core.game.world.map.path

import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.npc.NPC
import core.game.world.map.path.bfs.flag.CollisionFlag
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Tracks NPCs that explicitly block movement or projectiles, independently of map clipping.
 * Locations and sizes are read from live NPCs, so overlapping occupants cannot clear one another.
 *
 * Movement blocking is selective: NPCs may block players, other NPCs, or both.
 * Normal BFS searches remain independent of entity collision; live steps and replacement routes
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

    internal fun hasProjectileBlockers(): Boolean = blockers.any { it.blocksLineOfSight() }

    /**
     * Checks newly entered tiles of a normal movement step against NPCs that block the mover.
     * Existing overlapping tiles do not prevent an entity from stepping out of an overlap.
     */
    @JvmStatic
    fun blocksMovement(mover: Entity, z: Int, x: Int, y: Int, destX: Int, destY: Int): Boolean {
        if (blockers.isEmpty()) return false
        val size = mover.size()
        for (npc in blockers) {
            if (npc === mover) continue
            val loc = npc.location ?: continue
            if (loc.z != z) continue
            val npcSize = npc.size()
            val minX = maxOf(destX, loc.x)
            val minY = maxOf(destY, loc.y)
            val maxX = minOf(destX + size, loc.x + npcSize)
            val maxY = minOf(destY + size, loc.y + npcSize)
            if (minX >= maxX || minY >= maxY) continue
            if ((minX < x || minY < y || maxX > x + size || maxY > y + size) &&
                isPresent(npc) && npc.blocksMovement(mover)) return true
        }
        return false
    }

    /**
     * Supplies a temporary snapshot of NPCs that block the mover for a replacement route.
     * Normal searches and live map flags remain independent of entity collision.
     */
    @JvmStatic
    fun movementDetourSupplier(mover: Entity, delegate: ClipMaskSupplier): ClipMaskSupplier {
        val origin = mover.location ?: return delegate
        val plane = origin.z
        val startX = origin.x
        val startY = origin.y
        val moverSize = mover.size()
        val occupied = blockers.mapNotNull { npc ->
            if (npc === mover) return@mapNotNull null
            val loc = npc.location ?: return@mapNotNull null
            if (loc.z != plane || !isPresent(npc) || !npc.blocksMovement(mover)) return@mapNotNull null
            val size = npc.size()
            Footprint(loc.x, loc.y, loc.x + size, loc.y + size)
        }
        if (occupied.isEmpty()) return delegate
        return object : ClipMaskSupplier {
            private fun alreadyOccupied(x: Int, y: Int): Boolean =
                x >= startX && x < startX + moverSize && y >= startY && y < startY + moverSize

            override fun getClippingFlag(z: Int, x: Int, y: Int): Int {
                val flag = delegate.getClippingFlag(z, x, y)
                if (z != plane || alreadyOccupied(x, y)) return flag
                return if (occupied.any { x >= it.minX && x < it.maxX && y >= it.minY && y < it.maxY })
                    flag or CollisionFlag.OBJECT else flag
            }

            override fun readColumn(z: Int, x: Int, y: Int, length: Int, dest: IntArray, offset: Int) {
                delegate.readColumn(z, x, y, length, dest, offset)
                if (z != plane) return
                for (area in occupied) {
                    if (x < area.minX || x >= area.maxX) continue
                    for (tileY in maxOf(y, area.minY) until minOf(y + length, area.maxY)) {
                        if (alreadyOccupied(x, tileY)) continue
                        val index = offset + tileY - y
                        dest[index] = dest[index] or CollisionFlag.OBJECT
                    }
                }
            }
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

    private fun isPresent(npc: NPC): Boolean = npc.isActive && !npc.isInvisible && !DeathTask.isDead(npc)
}
