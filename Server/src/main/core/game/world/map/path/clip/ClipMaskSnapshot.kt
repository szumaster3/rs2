package core.game.world.map.path.clip

import core.game.world.map.path.ClipMaskSupplier
import core.game.world.map.path.search.DEFAULT_SEARCH_MAP_SIZE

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