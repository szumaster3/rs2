package core.game.world.map

import TestUtils
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import kotlin.concurrent.withLock

class RegionCacheTests {
    companion object {
        init { TestUtils.preTestSetup() }
    }

    @Test
    fun indexedLookupTracksReplacementAndRollback() = RegionManager.LOCK.withLock {
        val id = (253 shl 8) or 253
        val cleanup = RegionManager.snapshotRegionSlot(id)
        try {
            val original = RegionManager.forId(id)
            assertSame(original, RegionManager.peekRegion(253, 253))
            val rollback = RegionManager.snapshotRegionSlot(id)
            val replacement = Region(253, 253)
            RegionManager.addRegion(id, replacement)
            assertSame(replacement, RegionManager.forId(id))
            assertSame(replacement, RegionManager.regionCache[id])
            rollback.run()
            assertSame(original, RegionManager.forId(id))
            assertSame(original, RegionManager.peekRegion(253, 253))
        } finally {
            cleanup.run()
        }
    }

    @Test
    fun rollbackRestoresAbsentSlot() = RegionManager.LOCK.withLock {
        val id = (254 shl 8) or 254
        val previous = RegionManager.peekRegion(254, 254)
        val rollback = RegionManager.snapshotRegionSlot(id)
        try {
            RegionManager.addRegion(id, Region(254, 254))
            assertNotNull(RegionManager.peekRegion(254, 254))
        } finally {
            rollback.run()
        }
        assertSame(previous, RegionManager.peekRegion(254, 254))
        assertSame(previous, RegionManager.regionCache[id])
    }
}
