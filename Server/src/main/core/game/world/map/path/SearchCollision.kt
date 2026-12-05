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

    override fun getClippingFlag(z: Int, x: Int, y: Int): Int = tiles[(x - originX) * stride + y - originY]
}

/**
 * Copies contiguous tiles from src live region arrays before BFS starts.
 */
object WorldClipMaskSupplier : ClipMaskSupplier {
    override fun getClippingFlag(z: Int, x: Int, y: Int): Int = RegionManager.getClippingFlag(z, x, y)

    override fun readColumn(z: Int, x: Int, y: Int, length: Int, dest: IntArray, offset: Int) {
        val regionX = x shr 6
        val column = (z * Region.SIZE + (x and (Region.SIZE - 1))) * Region.SIZE
        var copied = 0
        while (copied < length) {
            val worldY = y + copied
            val regionY = worldY shr 6
            val localY = worldY and (Region.SIZE - 1)
            val count = minOf(length - copied, Region.SIZE - localY)
            var flags = RegionManager.getFlags(regionX, regionY, false)
            var checkedRegion = false
            for (i in 0 until count) {
                val index = column + localY + i
                if (flags[index] == -1 && !checkedRegion) {
                    // The region loader can replace the backing array.
                    RegionManager.getClippingFlag(z, x, worldY + i)
                    flags = RegionManager.getFlags(regionX, regionY, false)
                    checkedRegion = true
                }
                dest[offset + copied + i] = flags[index]
            }
            copied += count
        }
    }
}
