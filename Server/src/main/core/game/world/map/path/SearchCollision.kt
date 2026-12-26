package core.game.world.map.path

import core.game.world.map.Region
import core.game.world.map.RegionManager
import core.game.world.map.path.bfs.DEFAULT_SEARCH_MAP_SIZE

/**
 * Per-search snapshot. A one-tile border covers reach checks on the target side of a wall.
 */
internal class SearchCollision : ClipMaskSupplier {
    private val stride = DEFAULT_SEARCH_MAP_SIZE + 2
    private val tiles = IntArray(stride * stride)
    private var originX = 0
    private var originY = 0
    private var originIndex = 0
    private var previousMinX = 1
    private var previousMaxX = 0
    private var previousMinY = 1
    private var previousMaxY = 0

    fun reset() {
        previousMinX = 1
        previousMaxX = 0
    }

    fun prepare(
        source: ClipMaskSupplier, z: Int, baseX: Int, baseY: Int, startX: Int, startY: Int,
        size: Int, depth: Int
    ) {
        originX = baseX - 1
        originY = baseY - 1
        originIndex = originX * stride + originY
        val minX = maxOf(0, startX - depth)
        val minY = maxOf(0, startY - depth)
        val maxX = minOf(stride - 1, startX + depth + size + 1)
        val maxY = minOf(stride - 1, startY + depth + size + 1)
        for (x in minX..maxX) {
            if (x !in previousMinX..previousMaxX) {
                read(source, z, x, minY, maxY)
            } else {
                read(source, z, x, minY, previousMinY - 1)
                read(source, z, x, previousMaxY + 1, maxY)
            }
        }
        previousMinX = minX
        previousMaxX = maxX
        previousMinY = minY
        previousMaxY = maxY
    }

    private fun read(source: ClipMaskSupplier, z: Int, x: Int, from: Int, to: Int) {
        if (from <= to) source.readColumn(z, originX + x, originY + from, to - from + 1, tiles, x * stride + from)
    }

    override fun getClippingFlag(z: Int, x: Int, y: Int): Int = tiles[x * stride + y - originIndex]
}

/**
 * Copies contiguous tiles from src live region arrays before BFS starts.
 */
object WorldClipMaskSupplier : RouteClipMaskSupplier {
    override fun getClippingFlag(z: Int, x: Int, y: Int): Int = RegionManager.getClippingFlag(z, x, y)

    override fun readColumn(z: Int, x: Int, y: Int, length: Int, dest: IntArray, offset: Int) {
        if (z !in 0..3 || x !in 0..16383) {
            dest.fill(-1, offset, offset + length)
            return
        }
        val regionX = x shr 6
        val column = (z * Region.SIZE + (x and (Region.SIZE - 1))) * Region.SIZE
        var copied = 0
        while (copied < length) {
            val worldY = y + copied
            val regionY = worldY shr 6
            val localY = worldY and (Region.SIZE - 1)
            val count = minOf(length - copied, Region.SIZE - localY)
            if (regionY !in 0..255) {
                dest.fill(-1, offset + copied, offset + copied + count)
                copied += count
                continue
            }
            val start = column + localY
            val end = start + count
            var flags = RegionManager.getFlags(regionX, regionY, false)
            var firstUnloaded = start
            while (firstUnloaded < end && flags[firstUnloaded] != -1) {
                firstUnloaded++
            }
            flags.copyInto(dest, offset + copied, start, firstUnloaded)
            if (firstUnloaded < end) {
                // Preserve the copied prefix: loading can replace the backing array.
                RegionManager.getClippingFlag(z, x, worldY + firstUnloaded - start)
                flags = RegionManager.getFlags(regionX, regionY, false)
                flags.copyInto(dest, offset + copied + firstUnloaded - start, firstUnloaded, end)
            }
            copied += count
        }
    }
}
