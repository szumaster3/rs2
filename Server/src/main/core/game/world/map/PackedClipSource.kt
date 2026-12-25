package core.game.world.map

import core.game.world.map.build.RegionFlags.ClipSource

/**
 * Lossless packed identity for ordinary scenery clipping placements.
 */
internal object PackedClipSource {
    const val UNPACKED = -1L

    // 16 region, 2 plane, 9 signed X, 9 signed Y, 16 object, 5 type, 2 rotation.
    fun pack(source: ClipSource): Long {
        if (source.regionId !in 0..65535 || source.plane !in 0..3 ||
            source.localX !in -256..255 || source.localY !in -256..255 ||
            source.objectId !in 0..65535 || source.type !in 0..31 || source.rotation !in 0..3) return UNPACKED
        return source.regionId.toLong() or (source.plane.toLong() shl 16) or
            ((source.localX + 256).toLong() shl 18) or ((source.localY + 256).toLong() shl 27) or
            (source.objectId.toLong() shl 36) or (source.type.toLong() shl 52) or
            (source.rotation.toLong() shl 57)
    }

    fun unpack(key: Long): ClipSource {
        require(key != UNPACKED)
        return ClipSource((key and 65535L).toInt(), ((key ushr 16) and 3L).toInt(),
            ((key ushr 18) and 511L).toInt() - 256, ((key ushr 27) and 511L).toInt() - 256,
            ((key ushr 36) and 65535L).toInt(), ((key ushr 52) and 31L).toInt(),
            ((key ushr 57) and 3L).toInt())
    }

    fun anchoredAt(key: Long, regionId: Int, plane: Int, x: Int, y: Int): Boolean =
        (key and 65535L).toInt() == regionId && ((key ushr 16) and 3L).toInt() == plane &&
            ((key ushr 18) and 511L).toInt() - 256 == x && ((key ushr 27) and 511L).toInt() - 256 == y
}
