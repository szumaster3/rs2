package core.game.world.map

import core.game.node.scenery.Scenery
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class RegionPlaneStorageTests {
    @Test fun emptyPlaneStorageIsLazyAndLegacyGridRemainsMutable() {
        val plane = Region(50, 50).planes[0]
        val field = RegionPlane::class.java.getDeclaredField("staticObjects").apply { isAccessible = true }
        assertNull(field.get(plane))
        assertNull(plane.getStaticObject(0, 0))
        plane.clearStaticObject(0, 0)
        assertTrue(plane.objectList.isEmpty())
        assertTrue(plane.entities.isEmpty())
        assertNull(field.get(plane))
        val grid = plane.objects!!
        assertSame(grid, plane.objects)
        val scenery = Scenery(36782, plane.region.baseLocation, 0, 0)
        grid[0][0] = scenery
        assertSame(scenery, plane.getStaticObject(0, 0))
        assertSame(scenery, plane.objectList.single())
        plane.clearStaticObject(0, 0)
        assertNull(grid[0][0])
        plane.resetMap()
        assertNull(field.get(plane))
        assertTrue(plane.hasStaticStorage())
        assertNotSame(grid, plane.objects)
    }
}
