package core.game.world.map.path

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class LocalClippingReuseTests {
    private val clear = ClipMaskSupplier { _, _, _ -> 0 }

    @Test
    fun nestedQueriesDoNotShareBorrowedMaps() {
        RegionClipping.query(clear, 0, 100, 100, 3, 3) { outer, _, _, _ ->
            RegionClipping.query(clear, 0, 100, 100, 3, 3) { inner, _, _, _ ->
                assertNotSame(outer, inner)
            }
        }
    }

    @Test
    fun mapIsReturnedAfterAnExceptionAndReloaded() {
        var borrowed: RoutingMap? = null
        assertThrows(IllegalStateException::class.java) {
            RegionClipping.query<Unit>(clear, 0, 100, 100, 3, 3) { map, _, _, _ ->
                borrowed = map
                error("test failure")
            }
        }
        val blocked = ClipMaskSupplier { _, _, _ -> 256 }
        RegionClipping.query(blocked, 0, 100, 100, 3, 3) { map, _, _, _ ->
            assertSame(borrowed, map)
            assertEquals(256, map.flags.get(1, 1, 0))
        }
    }
}
