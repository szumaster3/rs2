package core.game.world.map.path

import core.game.world.map.RegionManager
import kotlin.concurrent.withLock

object WorldClipMaskSupplier : ClipMaskSupplier {
    override fun getClippingFlag(z: Int, x: Int, y: Int): Int {
        if (z !in 0..3 || x !in 0..16383 || y !in 0..16383) return -1
        return RegionManager.getClippingFlag(z, x, y)
    }

    override fun readColumn(z: Int, x: Int, y: Int, length: Int, dest: IntArray, offset: Int) {
        if (z !in 0..3 || x !in 0..16383) {
            dest.fill(-1, offset, offset + length)
            return
        }
        // Detours and legacy arrays use this path. Resolve missing terrain once per region.
        RegionManager.LOCK.withLock {
            var checked = -1
            val column = (z shl 12) or ((x and 63) shl 6)
            for (i in 0 until length) {
                val tileY = y + i
                if (tileY !in 0..16383) {
                    dest[offset + i] = -1
                    continue
                }
                val id = ((x shr 6) shl 8) or (tileY shr 6)
                val mask = RegionClipping.read(id, false, column or (tileY and 63))
                dest[offset + i] = if (mask == -1 && checked != id) {
                    checked = id
                    RegionManager.getClippingFlag(z, x, tileY)
                } else mask
            }
        }
    }
}
