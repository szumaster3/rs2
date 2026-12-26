package core.game.world.map

import core.game.world.map.build.RegionFlags.ClipSource
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class SceneryClippingTests {
    @Test fun overlappingAndExtendedSourcesRemainIndependent() {
        val ledger = SceneryClipping()
        val a = ClipSource(1, 0, 0, 0, 1, 10, 0)
        val b = a.copy(objectId = 2)
        val c = a.copy(rotation = 16)
        ledger.add(0, 3, a)
        ledger.add(0, 1, b)
        ledger.add(0, 4, c)
        assertEquals(7, ledger.mask(0))
        assertEquals(setOf(a, b, c), ledger.anchored(0, 1, 0, 0, 0).toSet())
        assertEquals(3, ledger.remove(0, 3, a))
        assertEquals(5, ledger.mask(0))
        ledger.clear(0)
        assertEquals(0, ledger.mask(0))
        ledger.add(16383, 8, a)
        assertEquals(8, ledger.mask(16383))
        assertEquals(0, ledger.mask(0))
    }
}
