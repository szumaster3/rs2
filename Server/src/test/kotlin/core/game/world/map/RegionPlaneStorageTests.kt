package core.game.world.map

import core.game.node.scenery.Scenery
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class RegionPlaneStorageTests {
    @Test fun repeatedDoorRemovalPreservesFloorDecorationAndDoorLayer() {
        val region = Region(50, 50)
        val plane = region.planes[1]
        val tile = region.baseLocation.transform(10, 19, 1)
        val floor = Scenery(36782, tile, 22, 0)
        val door = Scenery(1530, tile, 0, 3)
        plane.add(floor, 10, 19, true)
        val chunk = plane.getRegionChunk(1, 2)

        repeat(2) {
            plane.add(door, 10, 19, false)
            assertSame(door, plane.getChunkObject(10, 19, door.id))
            plane.remove(10, 19, door.id)

            val marker = checkNotNull(chunk.getLayer(2, 3, 0))
            assertFalse(marker.isRenderable)
            assertEquals(door.type, marker.type)
            assertEquals(door.rotation, marker.rotation)
            assertEquals(tile, marker.location)
            assertNull(plane.getChunkObject(10, 19, door.id))
            assertSame(floor, chunk.getLayer(2, 3, 3))
            assertSame(floor, plane.getChunkObject(10, 19))
        }
    }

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
