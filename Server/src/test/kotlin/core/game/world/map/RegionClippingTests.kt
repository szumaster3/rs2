package core.game.world.map

import core.game.world.map.build.RegionFlags
import core.game.world.map.path.CollisionStrategyProvider
import core.game.world.map.path.LiveStepValidator
import core.game.world.map.path.ProjectileClipping
import core.game.world.map.path.WorldClipMaskSupplier
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.rsmod.game.pathfinder.flag.CollisionFlag
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.concurrent.withLock

class RegionClippingTests {
    private val id = (254 shl 8) or 254
    private val base = 254 * Region.SIZE
    private val steps = LiveStepValidator(WorldClipMaskSupplier)

    private fun withRegion(block: (RegionFlags) -> Unit) = RegionManager.LOCK.withLock {
        val restore = RegionManager.snapshotRegionSlot(id)
        try {
            RegionManager.resetFlags(id)
            RegionManager.addRegion(id, Region(254, 254).apply {
                setLoaded(true)
                setHasFlags(true)
            })
            val ground = RegionFlags(0, base, base)
            val upper = RegionFlags(1, base, base)
            for (x in 6..10) for (y in 6..8) {
                ground.clearFlag(x, y)
                upper.clearFlag(x, y)
            }
            block(ground)
        } finally {
            restore.run()
        }
    }

    private fun east(plane: Int = 0) = steps.canTravel(plane, base + 7, base + 7, 1, 0, 1, 0)
    private fun visible() = ProjectileClipping.hasLineOfSight(base + 7, base + 7, 0, base + 9, base + 7)

    @Test fun smartMovementChecksBothKindsOfBlocker() = withRegion { ground ->
        val strategy = CollisionStrategyProvider.movement(WorldClipMaskSupplier, smart = true)
        val smart = LiveStepValidator(WorldClipMaskSupplier, strategy)
        fun smartEast() = smart.canTravel(0, base + 7, base + 7, 1, 0, 1, 0)
        assertTrue(smartEast())
        ground.addFlag(8, 7, CollisionFlag.OBJECT_ROUTE_BLOCKER)
        assertFalse(smartEast())
        assertTrue(east())
        ground.clearFlag(8, 7)
        ground.addFlag(8, 7, CollisionFlag.OBJECT)
        assertFalse(smartEast())
        assertFalse(east())
    }

    @Test fun implingsCrossFloorRestrictionsButRespectBothSidesOfADoor() = withRegion { ground ->
        val impling = LiveStepValidator(CollisionStrategyProvider.Impling)
        fun forward() = impling.canTravel(0, base + 7, base + 7, 1, 0, 1, 0)
        fun backward() = impling.canTravel(0, base + 8, base + 7, -1, 0, 1, 0)
        ground.addFlag(8, 7, CollisionFlag.FLOOR or CollisionFlag.FLOOR_DECORATION)
        assertFalse(east())
        assertTrue(forward())
        ground.flagDoorObject(8, 7, 0, 0, true)
        assertFalse(forward())
        assertFalse(backward())
        assertFalse(visible())
        ground.unflagDoorObject(8, 7, 0, 0, true)
        assertTrue(forward())
        assertTrue(backward())
        assertTrue(visible())
    }

    @Test fun twoTileMoverChecksTheWholeLeadingEdge() = withRegion { ground ->
        fun move() = steps.canTravel(0, base + 6, base + 6, 1, 0, 2, 0)
        assertTrue(move())
        ground.flagSolidTile(8, 7)
        assertFalse(move())
        ground.clearFlag(8, 7)
        assertTrue(move())
    }

    @Test fun liveSceneryChangesAcrossZoneBoundaryOnlyAffectTheirPlane() = withRegion { flags ->
        assertTrue(east())
        assertTrue(east(1))
        assertTrue(visible())
        flags.flagSolidObject(8, 7, 1, 1, true)
        assertFalse(east())
        assertTrue(east(1))
        assertFalse(visible())
        flags.unflagSolidObject(8, 7, 1, 1, true)
        assertTrue(east())
        assertTrue(visible())
    }

    @Test fun independentProjectileEditsAndWritableArraysPreserveWalkingFlags() = withRegion { ground ->
        val missiles = RegionFlags(0, base, base, true)
        val blocker = CollisionFlag.OBJECT_PROJECTILE_BLOCKER
        missiles.addFlag(8, 7, blocker)
        assertTrue(east())
        assertFalse(visible())
        assertEquals(0, ground.getFlag(8, 7))
        assertEquals(blocker, missiles.getFlag(8, 7))
        val index = 8 * 64 + 7
        val walking = RegionManager.getFlags(id, false)
        val projectiles = RegionManager.getFlags(id, true)
        assertEquals(0, walking[index])
        assertEquals(blocker, projectiles[index])
        walking[index] = CollisionFlag.OBJECT
        projectiles[index] = 0
        assertFalse(east())
        assertTrue(visible())
    }

    @Test fun invalidatedTerrainRestoresBothLayers() = withRegion { ground ->
        val missiles = RegionFlags(0, base, base, true)
        ground.invalidateFlag(8, 7)
        missiles.invalidateFlag(8, 7)
        assertEquals(-1, ground.getFlag(8, 7))
        assertEquals(-1, missiles.getFlag(8, 7))
        assertFalse(east())
        ground.restoreCopiedTile(8, 7)
        missiles.restoreCopiedTile(8, 7)
        assertEquals(0, ground.getFlag(8, 7))
        assertEquals(0, missiles.getFlag(8, 7))
        assertTrue(east())
    }

    @Test fun rollbackDiscardsReplacementCollision() = withRegion { flags ->
        assertTrue(east())
        val rollback = RegionManager.snapshotRegionSlot(id)
        RegionManager.resetFlags(id)
        flags.clearFlag(7, 7)
        flags.flagSolidTile(8, 7)
        assertFalse(east())
        rollback.run()
        assertTrue(east())
    }
}
