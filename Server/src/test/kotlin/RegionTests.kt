import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.map.Region
import core.game.world.map.RegionChunk
import core.game.world.map.RegionManager
import core.game.world.map.build.DynamicRegion
import core.game.world.map.path.ProjectileClipping
import core.game.world.update.MapChunkRenderer
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

class RegionTests {
    companion object {
        init {
            TestUtils.preTestSetup()
        }
    }

    @Test fun surroundingPlayersCountOnlyVisibleEligibleTargets() {
        TestUtils.getMockPlayer("nearby").use { player ->
            val plane = RegionManager.getRegionPlane(player.location)
            val added = player !in plane.players
            if (added) plane.players.add(player)
            try {
                Assertions.assertEquals(listOf(player), RegionManager.getSurroundingPlayers(player, 1))
                Assertions.assertTrue(RegionManager.getSurroundingPlayers(player, 0).isEmpty())
                Assertions.assertTrue(RegionManager.getSurroundingPlayers(player, 1, player).isEmpty())
                player.isInvisible = true
                Assertions.assertTrue(RegionManager.getSurroundingPlayers(player, 1).isEmpty())
            } finally {
                if (added) plane.players.remove(player)
            }
        }
    }

    @Test fun rendererReusesGridButStillUpdatesVisibleChunks() {
        TestUtils.getMockPlayer("gridtest").use { player ->
            val location = player.location
            val plane = RegionManager.getRegionPlane(location)
            val x = location.localX / RegionChunk.SIZE
            val y = location.localY / RegionChunk.SIZE
            val original = plane.getRegionChunk(x, y)
            val tracked = object : RegionChunk(original.currentBase, 0, plane) {
                var baseReads = 0
                var snapshots = 0
                var updates = 0

                override fun getCurrentBase(): Location {
                    baseReads++
                    return super.getCurrentBase()
                }

                override fun synchronize(player: Player) { snapshots++ }
                override fun update(player: Player) { updates++ }
            }
            try {
                plane.setRegionChunk(x, y, tracked)
                player.playerFlags.isUpdateSceneGraph = true
                MapChunkRenderer.render(player)
                Assertions.assertEquals(1, tracked.snapshots)
                val reads = tracked.baseReads
                Assertions.assertTrue(reads > 0)

                player.playerFlags.isUpdateSceneGraph = false
                MapChunkRenderer.render(player)
                Assertions.assertEquals(reads, tracked.baseReads)
                Assertions.assertEquals(1, tracked.updates)

                player.playerFlags.isUpdateSceneGraph = true
                MapChunkRenderer.render(player)
                Assertions.assertEquals(2, tracked.snapshots)
                player.playerFlags.isUpdateSceneGraph = false
                plane.setRegionChunk(x, y, original)
                MapChunkRenderer.render(player)
                Assertions.assertSame(original, player.playerFlags.lastViewport[2][2])
            } finally {
                plane.setRegionChunk(x, y, original)
            }
        }
    }

    @Test fun testRegionLoad() {
        val region = RegionManager.forId(12850)
        Region.load(region)
        Assertions.assertNotEquals(0, region.objectCount, "Region has no objects! (Failed to parse?)")
    }

    @Test fun shouldHaveDifferentIdForDynamicCopy() {
        val region = RegionManager.forId(12850)
        val dynamic = DynamicRegion.create(12850)
        Assertions.assertNotEquals(region.regionId, (dynamic.x shl 8) or dynamic.y)
    }

    @Test fun dynamicRegionCreationShouldNotReplaceOriginal() {
        val region = RegionManager.forId(12850)
        val dynamic = DynamicRegion.create(12850)
        Assertions.assertEquals(false, RegionManager.forId(12850) is DynamicRegion)
    }

    @Test fun testDynamicRegionHasSameObjects() {
        val base = RegionManager.forId(12850)
        Region.load(base)
        val sourceClipping = RegionManager.getFlags(base.id, false).copyOf()
        val sourceProjectiles = RegionManager.getFlags(base.id, true).copyOf()
        val sourceObjects = snapshotObjects(base)
        Assertions.assertTrue(sourceObjects.isNotEmpty(), "Source region has no stored objects!")
        val dynamic = DynamicRegion.create(12850)
        Assertions.assertTrue(dynamic.isLoaded, "Dynamic copy must already be initialized")
        Assertions.assertTrue(dynamic.isHasFlags)
        Region.load(dynamic)

        val copiedObjects = snapshotObjects(dynamic)
        Assertions.assertTrue(copiedObjects.isNotEmpty(), "Dynamic copy has no objects!")
        Assertions.assertEquals(sourceObjects, copiedObjects, "Copied scenery differs from the source region!")
        Assertions.assertEquals(sourceObjects, snapshotObjects(base), "Source scenery was modified!")
        Assertions.assertArrayEquals(sourceClipping, RegionManager.getFlags(base.id, false))
        Assertions.assertArrayEquals(sourceProjectiles, RegionManager.getFlags(base.id, true))
    }

    private fun snapshotObjects(region: Region): List<ScenerySnapshot> = buildList {
        for (plane in region.planes) {
            for (chunkColumn in plane.chunks) {
                for (chunk in chunkColumn) {
                    if (chunk == null) continue
                    for (x in 0 until 8) {
                        for (y in 0 until 8) {
                            for (obj in chunk.getObjects(x, y)) {
                                if (obj == null || obj.id == 0 || !obj.isRenderable) continue
                                add(
                                    ScenerySnapshot(
                                        obj.id,
                                        obj.type,
                                        obj.rotation,
                                        obj.location.x - region.baseLocation.x,
                                        obj.location.y - region.baseLocation.y,
                                        obj.location.z,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Identifies a stored scenery placement independently of the region's origin.
     */
    private data class ScenerySnapshot(
        val id: Int,
        val type: Int,
        val rotation: Int,
        val x: Int,
        val y: Int,
        val z: Int,
    )

    @Test fun testObjectExistsInStandardRegion() {
        val base = RegionManager.forId(12850)
        Region.load(base)

        val targetLoc = base.baseLocation.transform(23, 17, 0) // location of a bush
        Assertions.assertEquals(
            36782,
            RegionManager.getObject(targetLoc)?.id ?: -1,
            "Object does not exist at expected location!",
        )
    }

    @Test fun testObjectExistsInDynamicRegion() {
        val base = RegionManager.forId(12850)
        val dynamic = DynamicRegion.create(12850)
        Region.load(base)
        Region.load(dynamic)

        val targetLoc = dynamic.baseLocation.transform(23, 17, 0)
        Assertions.assertEquals(
            36782,
            RegionManager.getObject(targetLoc)?.id ?: -1,
            "Object does not exist at expected location!",
        )
    }

    @Test fun testObjectExistsInCopiedChunk() {
        val base = RegionManager.forId(12850)
        val dynamic = DynamicRegion.create(12851)
        Region.load(base)
        Region.load(dynamic)
        val targetLoc = dynamic.baseLocation.transform(23, 17, 0)
        Assertions.assertEquals(null, RegionManager.getObject(targetLoc), "Object exists pre-copy?")
        val replacement = base.planes[0].getRegionChunk(2, 2)
        dynamic.replaceChunk(0, 2, 2, replacement.copy(dynamic.planes[0]), base)
        Assertions.assertEquals(
            36782,
            RegionManager.getObject(targetLoc)?.id ?: -1,
            "Object does not exist at expected location!",
        )
    }

    @Test fun emptyCopiedTileAllowsProjectilesAfterChunkReinstallation() {
        val base = RegionManager.forId(12850)
        Region.load(base)
        val dynamic = DynamicRegion.create(12850)
        val source = base.planes[0]
        val dest = dynamic.planes[0]
        val tile = (0 until 63).asSequence().filter { it % 8 != 7 }.flatMap { x ->
            (0 until 64).asSequence().map { y -> x to y }
        }.first { (x, y) ->
            (x..x + 1).all { tx ->
                source.flags.getFlag(tx, y) == 0 && source.projectileFlags.getFlag(tx, y) == 0 &&
                    dest.flags.getFlag(tx, y) == 0 && dest.projectileFlags.getFlag(tx, y) == 0
            }
        }
        val (x, y) = tile
        val from = dynamic.baseLocation.transform(x, y, 0)
        val to = from.transform(1, 0, 0)
        val chunkX = x shr 3
        val chunkY = y shr 3
        val replacement = source.getRegionChunk(chunkX, chunkY)
        Assertions.assertTrue(ProjectileClipping.hasLineOfSight(from.x, from.y, 0, to.x, to.y))
        dynamic.replaceChunk(0, chunkX, chunkY, null, base)
        Assertions.assertEquals(-1, dest.projectileFlags.getFlag(x + 1, y))
        dynamic.replaceChunk(0, chunkX, chunkY, replacement.copy(dest), base)
        Assertions.assertEquals(0, dest.flags.getFlag(x + 1, y))
        Assertions.assertEquals(0, dest.projectileFlags.getFlag(x + 1, y))
        Assertions.assertTrue(ProjectileClipping.hasLineOfSight(from.x, from.y, 0, to.x, to.y))
    }

    @Test fun testObjectExistsInCopiedChunkUsingBuildFlag() {
        val base = RegionManager.forId(12850)
        Region.load(base, true)
        val dynamic = DynamicRegion.create(12851)
        // The destination is already initialized. Loading it in build mode would replace its copied state.
        val targetLoc = dynamic.baseLocation.transform(23, 17, 0)
        Assertions.assertEquals(null, RegionManager.getObject(targetLoc), "Object exists pre-copy?")
        val replacement = base.planes[0].getRegionChunk(2, 2)
        dynamic.replaceChunk(0, 2, 2, replacement.copy(dynamic.planes[0]), base)
        Assertions.assertEquals(
            36782,
            RegionManager.getObject(targetLoc)?.id ?: -1,
            "Object does not exist at expected location!",
        )
    }

    @Test fun testObjectExistsInCopiedChunkCopiedIntoBlankRegion() {
        val base = RegionManager.forId(12850)
        val borders = DynamicRegion.reserveArea(8, 8)
        val dynamic = DynamicRegion(-1, borders.southWestX shr 6, borders.southWestY shr 6)
        dynamic.borders = borders
        dynamic.isUpdateAllPlanes = true
        RegionManager.addRegion(dynamic.id, dynamic)
        val targetLoc = dynamic.baseLocation.transform(23, 17, 0)
        val replacement = base.planes[0].getRegionChunk(2, 2)
        dynamic.replaceChunk(0, 2, 2, replacement.copy(dynamic.planes[0]), base)
        Assertions.assertEquals(
            36782,
            RegionManager.getObject(targetLoc)?.id ?: -1,
            "Object does not exist at expected location!",
        )
    }

    @Test fun testObjectExistsInCopiedChunkInLinkedRegion() {
        val base = DynamicRegion.create(12850)
        val borders = DynamicRegion.reserveArea(8, 8)
        val dynamic = DynamicRegion(-1, borders.southWestX shr 6, borders.southWestY shr 6)
        dynamic.borders = borders
        dynamic.isUpdateAllPlanes = true
        RegionManager.addRegion(dynamic.id, dynamic)
        val targetLoc = dynamic.baseLocation.transform(23, 17, 0)
        val replacement = base.planes[0].getRegionChunk(2, 2)
        dynamic.replaceChunk(0, 2, 2, replacement.copy(dynamic.planes[0]), base)
        base.link(dynamic)
        Assertions.assertEquals(
            36782,
            RegionManager.getObject(targetLoc)?.id ?: -1,
            "Object does not exist at expected location!",
        )
    }
}
