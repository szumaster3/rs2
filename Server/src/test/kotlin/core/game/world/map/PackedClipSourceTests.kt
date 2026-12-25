package core.game.world.map

import core.game.world.map.build.RegionFlags.ClipSource
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class PackedClipSourceTests {
    @Test fun packedIdentityPreservesAllFields() {
        val base = ClipSource(65535, 3, -256, 255, 65535, 31, 3)
        val variants = listOf(base, base.copy(regionId = 0), base.copy(plane = 0),
            base.copy(localX = 255), base.copy(localY = -256), base.copy(objectId = 0),
            base.copy(type = 0), base.copy(rotation = 0))
        val keys = variants.map { PackedClipSource.pack(it) }
        assertEquals(variants.size, keys.toSet().size)
        for ((source, key) in variants.zip(keys)) {
            assertEquals(source, PackedClipSource.unpack(key))
            assertTrue(PackedClipSource.anchoredAt(key, source.regionId, source.plane, source.localX, source.localY))
            assertFalse(PackedClipSource.anchoredAt(key, source.regionId, source.plane, source.localX + 1, source.localY))
        }
    }

    @Test
    fun outOfRangeSourcesRequireLosslessFallback() {
        val base = ClipSource(0, 0, 0, 0, 0, 0, 0)
        for (source in listOf(base.copy(regionId = 65536), base.copy(plane = -1),
            base.copy(localX = -257), base.copy(localY = 256), base.copy(objectId = 65536),
            base.copy(type = 32), base.copy(rotation = 4))) {
            assertEquals(PackedClipSource.UNPACKED, PackedClipSource.pack(source))
        }
    }
}
