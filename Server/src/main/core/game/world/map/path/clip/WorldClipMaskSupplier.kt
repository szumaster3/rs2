package core.game.world.map.path.clip

import core.game.world.map.Region
import core.game.world.map.RegionManager

/**
 * Copies contiguous tiles from src live region arrays before BFS starts.
 */
object WorldClipMaskSupplier : RouteClipMaskSupplier {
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
