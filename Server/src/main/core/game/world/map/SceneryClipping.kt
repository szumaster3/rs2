package core.game.world.map

import core.game.world.map.build.RegionFlags.ClipSource

/**
 * Tracks each scenery placement so removing it preserves overlapping blockers.
 */
internal class SceneryClipping {
    private val heads = arrayOfNulls<IntArray>(256)

    private fun zone(index: Int): Int = (index ushr 12) * 64 + ((index ushr 9) and 7) * 8 + ((index ushr 3) and 7)
    private fun tile(index: Int): Int = ((index ushr 6) and 7) * 8 + (index and 7)
    private fun head(index: Int): Int = heads[zone(index)]?.get(tile(index)) ?: 0
    private fun setHead(index: Int, value: Int) {
        val zone = zone(index)
        val entries = heads[zone] ?: if (value == 0) return else IntArray(64).also { heads[zone] = it }
        entries[tile(index)] = value
        if (value == 0 && entries.all { it == 0 }) heads[zone] = null
    }
    private var keys = LongArray(16)
    private var masks = IntArray(16)
    private var links = IntArray(16)
    private var extended: MutableMap<Int, ClipSource>? = null
    private var used = 1
    private var free = 0

    private fun allocate(): Int {
        if (free != 0) {
            val slot = free
            free = links[slot]
            return slot
        }
        if (used == keys.size) {
            val size = keys.size + keys.size / 2
            keys = keys.copyOf(size)
            masks = masks.copyOf(size)
            links = links.copyOf(size)
        }
        return used++
    }

    private fun release(slot: Int) {
        extended?.remove(slot)
        masks[slot] = 0
        links[slot] = free
        free = slot
    }

    private fun matches(slot: Int, key: Long, source: ClipSource): Boolean =
        keys[slot] == key && (key != SceneryClipKey.UNPACKED || extended?.get(slot) == source)

    fun add(index: Int, mask: Int, source: ClipSource) {
        val key = SceneryClipKey.pack(source)
        var slot = head(index)
        while (slot != 0) {
            if (matches(slot, key, source)) {
                masks[slot] = masks[slot] or mask
                return
            }
            slot = links[slot]
        }
        slot = allocate()
        keys[slot] = key
        masks[slot] = mask
        if (key == SceneryClipKey.UNPACKED) {
            val map = extended ?: HashMap<Int, ClipSource>().also { extended = it }
            map[slot] = source
        }
        links[slot] = head(index)
        setHead(index, slot)
    }

    fun remove(index: Int, mask: Int, source: ClipSource): Int {
        val key = SceneryClipKey.pack(source)
        var previous = 0
        var slot = head(index)
        while (slot != 0 && !matches(slot, key, source)) {
            previous = slot
            slot = links[slot]
        }
        if (slot == 0) return 0
        val removed = masks[slot] and mask
        if (removed == 0) return 0
        masks[slot] = masks[slot] and removed.inv()
        if (masks[slot] == 0) {
            if (previous == 0) setHead(index, links[slot]) else links[previous] = links[slot]
            release(slot)
        }
        return removed
    }

    fun mask(index: Int): Int {
        var result = 0
        var slot = head(index)
        while (slot != 0) {
            result = result or masks[slot]
            slot = links[slot]
        }
        return result
    }

    fun clear(index: Int) {
        var slot = head(index)
        setHead(index, 0)
        while (slot != 0) {
            val next = links[slot]
            release(slot)
            slot = next
        }
    }

    fun anchored(index: Int, regionId: Int, plane: Int, x: Int, y: Int): List<ClipSource> {
        var result: MutableList<ClipSource>? = null
        var slot = head(index)
        while (slot != 0) {
            val key = keys[slot]
            val source = if (key == SceneryClipKey.UNPACKED) {
                extended?.get(slot)?.takeIf { it.regionId == regionId && it.plane == plane && it.localX == x && it.localY == y }
            } else if (SceneryClipKey.anchoredAt(key, regionId, plane, x, y)) SceneryClipKey.unpack(key) else null
            if (source != null) {
                if (result == null) result = ArrayList()
                result.add(source)
            }
            slot = links[slot]
        }
        return result ?: emptyList()
    }
}
