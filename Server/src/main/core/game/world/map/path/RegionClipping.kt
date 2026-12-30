package core.game.world.map.path

import core.game.world.map.Region
import core.game.world.map.RegionManager
import java.util.BitSet
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.withLock
import org.rsmod.game.pathfinder.LineValidator as RsmodLines
import org.rsmod.game.pathfinder.PathFinder as RsmodSearch
import org.rsmod.game.pathfinder.StepValidator as RsmodSteps
import org.rsmod.game.pathfinder.collision.CollisionFlagMap
import org.rsmod.game.pathfinder.collision.CollisionStrategy

private const val WINDOW = DEFAULT_SEARCH_MAP_SIZE + 2
private const val PROJECTILE_BITS = 0x3fe00

/**
 * The RSMod zone array owns world collision. [RegionManager] serializes region
 * changes. Searches share a read lock without holding the region cache lock.
 */
internal object RegionClipping {
    private val world = RoutingMap(CollisionFlagMap())
    private val access = ReentrantReadWriteLock()
    private val regions = arrayOfNulls<RegionData>(65536)

    private class RegionData {
        var missingTerrain: BitSet? = null
        var exceptions: MutableMap<Int, Layers>? = null
        var arrays: WritableFlags? = null
    }

    private class Layers(val walking: Int, val projectile: Int)
    private class WritableFlags(val walking: IntArray, val projectile: IntArray)

    private fun x(id: Int, index: Int) = (id ushr 8) * Region.SIZE + ((index ushr 6) and 63)
    private fun y(id: Int, index: Int) = (id and 255) * Region.SIZE + (index and 63)

    // Projectile walls/objects also carry their unshifted movement bits in
    // the legacy projectile API. An unallocated RSMod tile has no projectile layer.
    private fun projectileMask(combined: Int): Int {
        if (combined == -1) return 0
        val bits = combined and PROJECTILE_BITS
        return bits or (bits ushr 9)
    }

    fun read(id: Int, projectile: Boolean, index: Int): Int {
        require(index in 0 until 16384)
        if (id !in regions.indices) return if (projectile) 0 else -1
        val data = regions[id]
        data?.arrays?.let { return if (projectile) it.projectile[index] else it.walking[index] }
        if (data?.missingTerrain?.get(index) == true) return -1
        data?.exceptions?.get(index)?.let { return if (projectile) it.projectile else it.walking }
        val mask = world.flags.get(x(id, index), y(id, index), index ushr 12)
        return if (projectile) projectileMask(mask) else mask
    }

    fun write(id: Int, projectile: Boolean, index: Int, value: Int) {
        require(index in 0 until 16384)
        if (id !in regions.indices) return
        val data = regions[id] ?: RegionData().also { regions[id] = it }
        data.arrays?.let {
            if (projectile) it.projectile[index] = value else it.walking[index] = value
            return
        }
        val walking = if (projectile) read(id, false, index) else value
        val missiles = if (projectile) value else read(id, true, index)
        val mask = walking or (missiles and PROJECTILE_BITS)
        // Independent edits, floor decorations and missing instance terrain
        // can differ from the usual paired flags. Preserve those values exactly.
        val missing = walking == -1 && missiles == -1
        if (missing) {
            val absent = data.missingTerrain ?: BitSet().also { data.missingTerrain = it }
            absent.set(index)
        } else {
            data.missingTerrain?.clear(index)
        }
        if (missing || (walking == mask && missiles == projectileMask(mask))) {
            data.exceptions?.remove(index)
        } else {
            val exceptions = data.exceptions ?: HashMap<Int, Layers>().also { data.exceptions = it }
            exceptions[index] = Layers(walking, missiles)
        }
        val x = x(id, index)
        val y = y(id, index)
        val z = index ushr 12
        access.writeLock().withLock {
            if (!world.flags.isZoneAllocated(x, y, z)) {
                if (mask == -1) return
                world.flags.allocateIfAbsent(x, y, z).fill(-1)
            }
            world.flags.set(x, y, z, mask)
        }
    }

    // Only callers explicitly requesting writable legacy arrays use this storage.
    // Transfer ownership: direct array writes cannot notify the zone map.
    fun writable(id: Int, projectile: Boolean): IntArray {
        val data = regions[id] ?: RegionData().also { regions[id] = it }
        val arrays = data.arrays ?: WritableFlags(
            IntArray(16384) { read(id, false, it) },
            IntArray(16384) { read(id, true, it) }
        ).also {
            releaseZones(id)
            regions[id] = RegionData().apply { this.arrays = it }
        }
        return if (projectile) arrays.projectile else arrays.walking
    }

    private inline fun forEachZone(id: Int, visit: (Int, Int, Int) -> Unit) {
        val baseX = x(id, 0)
        val baseY = y(id, 0)
        for (z in 0..3) for (dx in 0 until Region.SIZE step 8) for (dy in 0 until Region.SIZE step 8) {
            visit(baseX + dx, baseY + dy, z)
        }
    }

    private fun releaseZones(id: Int) = access.writeLock().withLock {
        forEachZone(id) { x, y, z -> world.flags.deallocateIfPresent(x, y, z) }
    }

    fun invalidate(id: Int) {
        if (id !in regions.indices || regions[id] == null) return
        releaseZones(id)
        regions[id] = null
    }

    /**
     * Dynamic construction resets the slot before writing replacement zones.
     */
    fun snapshot(id: Int): Runnable {
        val saved = regions[id]
        if (saved == null || saved.arrays != null) return Runnable {
            invalidate(id)
            regions[id] = saved
        }
        val zones = arrayOfNulls<IntArray>(256)
        var next = 0
        forEachZone(id) { x, y, z ->
            if (world.flags.isZoneAllocated(x, y, z)) zones[next] = world.flags.allocateIfAbsent(x, y, z)
            next++
        }
        return Runnable {
            invalidate(id)
            regions[id] = saved
            access.writeLock().withLock {
                var slot = 0
                forEachZone(id) { x, y, z ->
                    zones[slot++]?.copyInto(world.flags.allocateIfAbsent(x, y, z))
                }
            }
        }
    }

    private fun prepare(id: Int): Boolean {
        if (regions[id]?.arrays != null) return false
        val region = RegionManager.forId(id)
        if (!region.isLoaded) Region.load(region)
        return region.isLoaded && regions[id]?.arrays == null
    }

    /**
     * Acquires the world read lock only when all regions can use shared collision flags.
     */
    private fun lockWorld(plane: Int, x: Int, y: Int, width: Int, height: Int): Boolean {
        if (plane !in 0..3 || x < 0 || y < 0 || x + width > 16384 || y + height > 16384) return false
        return RegionManager.LOCK.withLock {
            for (rx in (x shr 6)..((x + width - 1) shr 6)) {
                for (ry in (y shr 6)..((y + height - 1) shr 6)) {
                    if (!prepare((rx shl 8) or ry)) return@withLock false
                }
            }
            access.readLock().lock()
            true
        }
    }

    /**
     * Keeps the collision callback inline so live steps pass coordinates as primitive values.
     */
    inline fun <T> query(
        source: ClipMaskSupplier, plane: Int, x: Int, y: Int, width: Int, height: Int,
        useWorld: Boolean = source === WorldClipMaskSupplier,
        action: (RoutingMap, Int, Int, Int) -> T
    ): T {
        if (useWorld && lockWorld(plane, x, y, width, height)) {
            try {
                return action(world, plane, 0, 0)
            } finally {
                access.readLock().unlock()
            }
        }
        // Never apply NPC-specific masks or temporary detours to the shared world.
        val map = loadLocalMap(source, plane, x, y, width, height)
        return try {
            action(map, 0, x, y)
        } finally {
            if (height <= WINDOW) returnLocalMap(map)
        }
    }
}

internal open class RoutingMap(val flags: CollisionFlagMap) {
    val steps = RsmodSteps(flags)
    val lines = RsmodLines(flags)
    // The search buffers are mutable. A validator can be shared across threads.
    private val searches = ThreadLocal.withInitial {
        RsmodSearch(flags, searchMapSize = DEFAULT_SEARCH_MAP_SIZE, useRouteBlockerFlags = false)
    }
    val finder: RsmodSearch get() = searches.get()
}

private class LocalClippingSlot {
    var available: LocalClipping? = null
}

private val localSlot = ThreadLocal.withInitial { LocalClippingSlot() }

/**
 * Borrows a map before reading NPC-specific flags so nested checks use a separate buffer.
 */
private fun loadLocalMap(
    source: ClipMaskSupplier, plane: Int, x: Int, y: Int, width: Int, height: Int
): RoutingMap {
    val slot = if (height <= WINDOW) localSlot.get() else null
    val map = slot?.available ?: LocalClipping(maxOf(height, WINDOW))
    slot?.available = null
    try {
        map.load(source, plane, x, y, width, height)
    } catch (failure: Throwable) {
        slot?.available = map
        throw failure
    }
    return map
}

private fun returnLocalMap(map: RoutingMap) {
    localSlot.get().available = map as LocalClipping
}

// RSMod uses 2048 zones per row. Only allocate rows needed for the local rectangle.
private class LocalClipping(height: Int) :
    RoutingMap(CollisionFlagMap(arrayOfNulls(((height + 7) / 8) * 2048))) {
    private val column = IntArray(height)

    fun load(source: ClipMaskSupplier, plane: Int, x: Int, y: Int, width: Int, height: Int) {
        for (dx in 0 until width) {
            source.readColumn(plane, x + dx, y, height, column, 0)
            for (dy in 0 until height) flags.set(dx, dy, 0, column[dy])
        }
    }
}

/**
 * Checks each queued step against current collision flags and the mover's footprint.
 */
class LiveStepValidator @JvmOverloads constructor(
    source: ClipMaskSupplier,
    private val strategy: CollisionStrategy = CollisionStrategyProvider.movement(source, smart = false)
) {
    private val flags = if (source === CollisionStrategyProvider.Impling) WorldClipMaskSupplier else source

    internal fun canTravelStraight(
        level: Int, x: Int, y: Int, offsetX: Int, offsetY: Int,
        size: Int, steps: Int
    ): Boolean {
        require((offsetX == 0 && (offsetY == -1 || offsetY == 1)) ||
            (offsetY == 0 && (offsetX == -1 || offsetX == 1)))
        if (steps <= 0) return false
        for (i in 0 until steps) {
            if (!canTravel(level, x + i * offsetX, y + i * offsetY, offsetX, offsetY, size, 0)) return false
        }
        return true
    }

    fun canTravel(
        level: Int, x: Int, y: Int, offsetX: Int, offsetY: Int, size: Int, extraFlag: Int
    ): Boolean {
        if (size < 1 || offsetX !in -1..1 || offsetY !in -1..1 || offsetX == 0 && offsetY == 0) return false
        val span = size + 2
        return RegionClipping.query(flags, level, x - 1, y - 1, span, span) { map, z, bx, by ->
            map.steps.canTravel(z, x - bx, y - by, offsetX, offsetY, size, extraFlag, strategy)
        }
    }
}
