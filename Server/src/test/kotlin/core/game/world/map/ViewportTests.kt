package core.game.world.map

import TestUtils
import core.game.node.entity.npc.NPC
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class ViewportTests {
    companion object {
        init { TestUtils.preTestSetup() }
    }

    @Test
    fun movementReusesGridUntilChunkOrPlaneChanges() {
        val start = Location.create(16256, 16256, 0)
        val npc = NPC(0, start)
        val viewport = npc.viewport
        viewport.updateViewportIfNeeded(npc)
        val center = viewport.chunks[2][2]
        assertNotNull(center)
        // A sentinel distinguishes a skipped rebuild from a full rebuild.
        viewport.chunks[0][0] = null
        npc.setLocation(start.transform(1, 1, 0))
        viewport.updateViewportIfNeeded(npc)
        assertNull(viewport.chunks[0][0])
        assertSame(center, viewport.chunks[2][2])
        npc.setLocation(start.transform(8, 0, 0))
        viewport.updateViewportIfNeeded(npc)
        assertNotNull(viewport.chunks[0][0])
        assertSame(RegionManager.getRegionChunk(npc.location), viewport.chunks[2][2])
        npc.setLocation(start.transform(8, 0, 1))
        viewport.updateViewportIfNeeded(npc)
        assertSame(RegionManager.getRegionChunk(npc.location), viewport.chunks[2][2])
    }

    @Test
    fun replacementAndExplicitRefreshInvalidateGrid() {
        val start = Location.create(16192, 16192, 0)
        val npc = NPC(0, start)
        val viewport = npc.viewport
        viewport.updateViewportIfNeeded(npc)
        val plane = RegionManager.getRegionPlane(start)
        val original = RegionManager.getRegionChunk(start)
        val replacement = RegionChunk(original.currentBase, 0, plane)
        try {
            plane.setRegionChunk(0, 0, replacement)
            viewport.updateViewportIfNeeded(npc)
            assertSame(replacement, viewport.chunks[2][2])
            viewport.chunks[0][0] = null
            viewport.updateViewport(npc)
            assertNotNull(viewport.chunks[0][0])
        } finally {
            plane.setRegionChunk(0, 0, original)
        }
    }
}
