import core.cache.Cache
import core.game.world.map.build.DynamicRegion
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class InstanceAllocationTests {
    companion object {
        init { TestUtils.preTestSetup() }
    }
    @Test fun reservesAlignedCacheFreeInstanceArea() {
        val area = DynamicRegion.reserveArea(9, 17)
        try {
            assertTrue(area.southWestX >= DynamicRegion.INSTANCE_START_X)
            assertTrue(area.northEastX <= DynamicRegion.WORLD_SIZE)
            assertTrue(area.southWestY >= 0)
            assertTrue(area.northEastY <= DynamicRegion.WORLD_SIZE)
            assertEquals(0, area.southWestX % 64)
            assertEquals(0, area.southWestY % 64)
            assertEquals(128, area.northEastX - area.southWestX)
            assertEquals(192, area.northEastY - area.southWestY)
            val maps = Cache.getIndexes()[5]!!
            for (x in (area.southWestX shr 6) until (area.northEastX shr 6)) {
                for (y in (area.southWestY shr 6) until (area.northEastY shr 6)) {
                    assertEquals(-1, maps.getArchiveId("m${x}_${y}"))
                    assertEquals(-1, maps.getArchiveId("l${x}_${y}"))
                }
            }
        } finally { DynamicRegion.releaseReservation(area) }
    }
    @Test fun releasedAreaCanBeReused() {
        val first = DynamicRegion.reserveArea(8, 8)
        try {
            val second = DynamicRegion.reserveArea(8, 8)
            try {
                assertTrue(first.northEastX < second.southWestX || second.northEastX < first.southWestX ||
                    first.northEastY < second.southWestY || second.northEastY < first.southWestY)
            } finally { DynamicRegion.releaseReservation(second) }
        } finally { DynamicRegion.releaseReservation(first) }
        val reused = DynamicRegion.reserveArea(8, 8)
        try {
            assertEquals(first.southWestX, reused.southWestX)
            assertEquals(first.southWestY, reused.southWestY)
        } finally { DynamicRegion.releaseReservation(reused) }
    }
    @Test fun rejectsAreasOutsideInstancePartition() {
        assertThrows(IllegalArgumentException::class.java) { DynamicRegion.findZoneBorders(1249, 8) }
        assertThrows(IllegalArgumentException::class.java) { DynamicRegion.findZoneBorders(8, 2049) }
        assertThrows(IllegalArgumentException::class.java) { DynamicRegion.findZoneBorders(0, 8) }
    }
}
