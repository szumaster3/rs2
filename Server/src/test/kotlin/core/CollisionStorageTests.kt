package core

import core.game.world.map.RegionManager
import core.game.world.map.build.RegionFlags
import core.game.world.map.path.WorldClipMaskSupplier
import core.game.world.map.path.bfs.flag.CollisionFlag
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class CollisionStorageTests {
    private val baseX = 16256
    private val baseY = 16256
    private val regionId = ((baseX shr 6) shl 8) or (baseY shr 6)

    @Test
    fun removingSceneryPreservesSharedFlagsAndTerrain() {
        for (projectile in listOf(false, true)) {
            val flags = RegionFlags(0, baseX, baseY, projectile)
            val backing = RegionManager.getFlags(regionId, projectile)
            val index = 4 * 64 + 5
            val saved = backing[index]
            val first = RegionFlags.ClipSource(regionId, 0, 4, 5, 13609, 10, 0)
            val second = RegionFlags.ClipSource(regionId, 0, 4, 5, 36782, 10, 0)
            val mask = if (projectile) CollisionFlag.OBJECT_PROJECTILE_BLOCKER else CollisionFlag.OBJECT
            try {
                backing[index] = CollisionFlag.FLOOR
                flags.addFlag(4, 5, mask, first)
                flags.addFlag(4, 5, mask, first)
                flags.addFlag(4, 5, mask, second)
                assertEquals(CollisionFlag.FLOOR or mask, flags.getFlag(4, 5))
                flags.removeFlag(4, 5, mask, first)
                assertEquals(CollisionFlag.FLOOR or mask, flags.getFlag(4, 5))
                flags.removeFlag(4, 5, mask, second)
                assertEquals(CollisionFlag.FLOOR, flags.getFlag(4, 5))
            } finally {
                flags.removeFlag(4, 5, mask, first)
                flags.removeFlag(4, 5, mask, second)
                backing[index] = saved
            }
        }
    }

    @Test
    fun scenerySourcesAreFilteredByTheirAnchor() {
        val flags = RegionFlags(0, baseX, baseY)
        val backing = RegionManager.getFlags(regionId, false)
        val index = 6 * 64 + 5
        val saved = backing[index]
        val anchor = RegionFlags.ClipSource(regionId, 0, 6, 5, 36782, 10, 0)
        val neighbour = RegionFlags.ClipSource(regionId, 0, 5, 5, 13609, 10, 0)
        try {
            flags.addFlag(6, 5, CollisionFlag.OBJECT, anchor)
            flags.addFlag(6, 5, CollisionFlag.OBJECT, neighbour)
            assertEquals(listOf(anchor), RegionManager.getSceneryClippingSources(regionId, 0, 6, 5))
        } finally {
            flags.removeFlag(6, 5, CollisionFlag.OBJECT, anchor)
            flags.removeFlag(6, 5, CollisionFlag.OBJECT, neighbour)
            backing[index] = saved
        }
    }

    @Test
    fun columnSnapshotCopiesAcrossRegionBoundaryWithDestinationOffset() {
        val x = baseX + 8
        val y = baseY + 62
        val south = RegionManager.getFlags(regionId, false)
        val north = RegionManager.getFlags(regionId + 1, false)
        val indices = intArrayOf(8 * 64 + 62, 8 * 64 + 63, 8 * 64, 8 * 64 + 1)
        val saved = intArrayOf(south[indices[0]], south[indices[1]], north[indices[2]], north[indices[3]])
        try {
            south[indices[0]] = CollisionFlag.OBJECT
            south[indices[1]] = CollisionFlag.WALL_NORTH
            north[indices[2]] = CollisionFlag.WALL_SOUTH
            north[indices[3]] = 0
            val result = IntArray(6) { -7 }
            WorldClipMaskSupplier.readColumn(0, x, y, 4, result, 1)
            assertArrayEquals(intArrayOf(-7, CollisionFlag.OBJECT, CollisionFlag.WALL_NORTH, CollisionFlag.WALL_SOUTH, 0, -7), result)
        } finally {
            south[indices[0]] = saved[0]
            south[indices[1]] = saved[1]
            north[indices[2]] = saved[2]
            north[indices[3]] = saved[3]
        }
    }
}
