package core.game.world.map

import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.map.BuildRegionChunk
import core.game.world.map.RegionChunk
import core.game.world.map.RegionManager
import core.game.world.map.build.DynamicRegion
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class SceneryTests {
    companion object {
        init { TestUtils.preTestSetup() }
    }

    private fun withRegion(block: (DynamicRegion) -> Unit) {
        val region = DynamicRegion.create(12850)
        try { block(region) } finally { if (RegionManager.peekRegion(region.id shr 8, region.id and 255) === region) RegionManager.removeRegion(region.id) }
    }

    private fun chunk(region: DynamicRegion): BuildRegionChunk =
        region.planes[0].getRegionChunk(2, 2) as BuildRegionChunk

    private fun timer(): Pulse = object : Pulse(1000) {
        override fun pulse(): Boolean = true
    }

    @Test fun emptyPrimaryStorageIsAllocatedOnlyOnWriteOrExplicitGridAccess() = withRegion { region ->
        val base = region.baseLocation.transform(16, 16, 0)
        val plane = region.planes[0]
        val chunk = RegionChunk(base, 0, plane)
        val field = RegionChunk::class.java.getDeclaredField("objects").apply { isAccessible = true }
        assertNull(field.get(chunk))
        assertNull(chunk.getLayer(0, 0, 0))
        assertNull(chunk.findLayered(0, 0, -1))
        assertTrue(chunk.getObjects(0, 0).all { it == null })
        chunk.clearLayers(0, 0)
        chunk.copy(plane)
        assertNull(field.get(chunk))
        val objectOnTile = Scenery(36782, base, 0, 0)
        chunk.storeLayer(0, 0, objectOnTile)
        assertSame(objectOnTile, chunk.getLayer(0, 0, 0))
        assertNotNull(field.get(chunk))
        val another = RegionChunk(base, 0, plane)
        val grid = another.getObjects()
        assertSame(grid, another.getObjects())
        grid[0][0] = objectOnTile
        assertSame(objectOnTile, another.getLayer(0, 0, 0))
    }

    @Test fun staticStoragePreservesFourLayersAndReplacesOnlyMatchingLayer() = withRegion { region ->
        val base = region.baseLocation.transform(16, 16, 0)
        val chunk = RegionChunk(base, 0, region.planes[0])
        val objects = listOf(0, 4, 10, 22).map { Scenery(36782, base, it, 0).apply { setRenderable(true) } }
        objects.forEach { chunk.storeLayer(0, 0, it) }
        objects.forEachIndexed { layer, obj -> assertSame(obj, chunk.getLayer(0, 0, layer)) }
        val replacement = Scenery(13609, base, 10, 0).apply { setRenderable(true) }
        chunk.storeLayer(0, 0, replacement)
        assertSame(replacement, chunk.findLayered(0, 0, 13609))
        assertSame(objects[0], chunk.getLayer(0, 0, 0))
        assertSame(objects[1], chunk.getLayer(0, 0, 1))
        assertSame(objects[3], chunk.getLayer(0, 0, 3))
        chunk.clearLayers(0, 0)
        for (layer in 0..3) assertNull(chunk.getLayer(0, 0, layer))
    }

    @Test fun dynamicStorageRemovalPreservesOtherObjects() = withRegion { region ->
        val base = region.baseLocation.transform(16, 16, 0)
        val chunk = BuildRegionChunk(base, 0, region.planes[0])
        val first = Scenery(36782, base, 10, 0)
        val second = Scenery(13609, base, 22, 0)
        chunk.store(first)
        chunk.store(second)
        chunk.store(first)
        assertEquals(2, chunk.getObjects(0, 0).count { it != null })
        chunk.remove(first)
        assertNull(chunk.find(0, 0, first.id))
        assertSame(second, chunk.find(0, 0, second.id))
        chunk.store(first)
        assertSame(first, chunk.find(0, 0, first.id))
    }

    @Test fun externalAnchorCopyDoesNotShareMutableScenery() = withRegion { region ->
        val base = region.baseLocation.transform(16, 16, 0)
        val owner = BuildRegionChunk(base, 0, region.planes[0])
        val external = Scenery(36782, base.transform(-1, 2, 0), 10, 0)
        owner.store(external)
        assertSame(external, owner.find(-1, 2, external.id))
        val copy = owner.copy(region.planes[0])
        val copied = copy.find(-1, 2, external.id)
        assertNotNull(copied)
        assertNotSame(external, copied)
        copy.remove(copied!!)
        assertSame(external, owner.find(-1, 2, external.id))
        assertNull(copy.find(-1, 2, external.id))
    }

    @Test fun rectangularAnchorRotationHandlesNegativeOffsets() {
        val expected = listOf(intArrayOf(7, 7), intArrayOf(7, -1), intArrayOf(-1, -2), intArrayOf(-2, 7))
        for (rotation in 0..3) assertArrayEquals(expected[rotation], RegionChunk.getRotatedPosition(7, 7, 2, 3, 0, rotation))
    }

    @Test fun invalidChunkReplacementPreservesInstalledChunk() = withRegion { region ->
        val original = chunk(region)
        val source = RegionManager.forId(12850)
        val invalid = original.copy(region.planes[1])
        assertThrows(IllegalArgumentException::class.java) { region.replaceChunk(0, 2, 2, invalid, source) }
        assertSame(original, chunk(region))
        assertTrue(original.isInstalled)
    }

    @Test fun replacingChunkCancelsOwnedAndDetachedTimers() = withRegion { region ->
        val original = chunk(region)
        val detached = timer()
        original.trackDetachedTimer(detached)
        val objectTimer = timer()
        val obj = original.getObjects(7, 1).filterNotNull().first { it.isRenderable }
        obj.restorePulse = objectTimer
        region.replaceChunk(0, 2, 2, null, RegionManager.forId(12850))
        assertFalse(detached.isRunning)
        assertFalse(objectTimer.isRunning)
        assertNull(obj.restorePulse)
        assertFalse(original.isInstalled)
    }

    @Test fun linkedRegionWithViewerPreventsPartialRetirement() = withRegion { parent ->
        withRegion { child ->
            parent.link(child)
            child.incrementViewAmount()
            try {
                assertFalse(parent.flagInactive(false))
                assertFalse(parent.isRetired)
                assertFalse(child.isRetired)
                assertTrue(chunk(parent).isInstalled)
            } finally { child.decrementViewAmount() }
            assertTrue(parent.flagInactive(false))
            assertTrue(parent.isRetired)
            assertTrue(child.isRetired)
        }
    }

    @Test fun retiredRegionCannotReactivateAndCacheEntryIsRemoved() = withRegion { region ->
        val old = chunk(region)
        RegionManager.removeRegion(region.id)
        assertTrue(region.isRetired)
        assertNull(RegionManager.peekRegion(region.id shr 8, region.id and 255))
        assertFalse(old.isInstalled)
        region.flagActive()
        assertFalse(region.isActive)
        assertTrue(region.chunks.all { plane -> plane.all { column -> column.all { it == null } } })
    }

    @Test fun missingExternalLookupDoesNotLoadNeighbours() = withRegion { region ->
        val x = region.id shr 8
        val y = region.id and 255
        val neighbours = listOf(x + 1 to y, x to y + 1, x + 1 to y + 1)
        val before = neighbours.map { (nx, ny) -> RegionManager.peekRegion(nx, ny) }
        assertNull(region.planes[0].getChunkObject(0, 0, Int.MAX_VALUE))
        neighbours.forEachIndexed { i, (nx, ny) -> assertSame(before[i], RegionManager.peekRegion(nx, ny)) }
    }

    @Test fun rollbackRestoresPreviousCacheAndFlagReferences() {
        val lock = RegionManager.lock
        lock.lock()
        try {
            val id = (254 shl 8) or 254
            val original = RegionManager.snapshotRegionSlot(id)
            try {
                val region = RegionManager.forId(id)
                val clipping = RegionManager.getFlags(id, false)
                val projectile = RegionManager.getFlags(id, true)
                val rollback = RegionManager.snapshotRegionSlot(id)
                RegionManager.resetFlags(id)
                assertNotSame(clipping, RegionManager.getFlags(id, false))
                rollback.run()
                assertSame(region, RegionManager.peekRegion(254, 254))
                assertSame(clipping, RegionManager.getFlags(id, false))
                assertSame(projectile, RegionManager.getFlags(id, true))
            } finally { original.run() }
        } finally { lock.unlock() }
    }

    @Test fun dynamicLayerLookupUsesDynamicStorage() = withRegion { region ->
        val base = region.baseLocation.transform(16, 16, 0)
        val chunk = BuildRegionChunk(base, 0, region.planes[0])
        val wall = Scenery(36782, base, 0, 0)
        val scenery = Scenery(13609, base, 10, 0)
        chunk.store(wall)
        chunk.store(scenery)
        assertSame(wall, chunk.find(0, 0, wall.id))
        assertSame(scenery, chunk.find(0, 0, scenery.id))
        assertEquals(0, RegionChunk.sceneryLayer(wall.type))
        assertEquals(2, RegionChunk.sceneryLayer(scenery.type))
        assertSame(wall, chunk.getLayer(0, 0, 0))
        assertNull(chunk.getLayer(0, 0, 1))
        assertSame(scenery, chunk.getLayer(0, 0, 2))
        assertNull(chunk.getLayer(0, 0, 3))
        chunk.remove(wall)
        assertFalse(wall.isRenderable)
        assertFalse(wall.isActive)
        assertNull(chunk.find(0, 0, wall.id))
        assertSame(wall, chunk.getLayer(0, 0, 0))
        assertSame(scenery, chunk.getLayer(0, 0, 2))
        assertTrue(scenery.isRenderable)
        chunk.store(wall)
        assertTrue(wall.isRenderable)
        assertSame(wall, chunk.getLayer(0, 0, 0))
        assertSame(scenery, chunk.getLayer(0, 0, 2))
    }
}
