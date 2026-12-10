package core.cache.misc

import core.cache.bzip2.BZip2Decompressor
import core.cache.gzip.GZipDecompressor
import java.nio.ByteBuffer
import java.util.zip.CRC32

class ContainersInformation(packedData: ByteArray) {
    val data = packedData.copyOf()
    val informationContainer = Container().apply {
        require(packedData.size >= 5) { "Truncated reference table" }
        val compression = packedData[0].toInt() and 0xFF
        require(compression in 0..2) { "Invalid reference table compression $compression" }
        val header = if (compression == 0) 5 else 9
        val length = ByteBuffer.wrap(packedData, 1, 4).int
        require(length in 0..(packedData.size - header)) { "Invalid reference table length $length" }
        val end = header + length
        val trailerLength = packedData.size - end
        require(trailerLength == 0 || trailerLength == 2) { "Invalid reference table trailer length $trailerLength" }
        if (trailerLength == 2) {
            version = ByteBuffer.wrap(packedData, end, 2).short.toInt() and 0xFFFF
        }
        crc = CRC32().apply { update(packedData, 0, end) }.value.toInt()
    }
    var revision = 0
        private set
    var containersIndexes = IntArray(0)
        private set
    var containers: Array<FilesContainer?> = emptyArray()
        private set

    init {
        decodeContainersInformation(requireNotNull(unpackCacheContainer(packedData)))
    }

    private fun decodeContainersInformation(data: ByteArray) {
        val buffer = ByteBuffer.wrap(data)
        val protocol = buffer.get().toInt() and 0xFF
        require(protocol == 5 || protocol == 6) { "Unsupported cache reference protocol $protocol" }
        revision = if (protocol == 6) buffer.int else 0
        val flags = buffer.get().toInt() and 0xFF
        require(flags in 0..1) { "Unsupported reference flags $flags" }
        val named = flags == 1
        var id = 0
        val count = buffer.short.toInt() and 0xFFFF
        require(count.toLong() * (if (named) 16 else 12) <= buffer.remaining()) { "Truncated group metadata" }
        containersIndexes = IntArray(count) { index ->
            val delta = buffer.short.toInt() and 0xFFFF
            require(index == 0 || delta > 0) { "Duplicate group ID" }
            id += delta
            require(id <= 0xFFFF) { "Group ID outside sector range" }
            id
        }
        containers = arrayOfNulls((containersIndexes.maxOrNull() ?: -1) + 1)
        val entries = containersIndexes.map { index -> FilesContainer().also { containers[index] = it } }
        if (named) entries.forEach { it.nameHash = buffer.int }
        entries.forEach { it.crc = buffer.int }
        entries.forEach { it.version = buffer.int }
        val counts = IntArray(entries.size) { buffer.short.toInt() and 0xFFFF }
        require(counts.sumOf { it.toLong() } * (if (named) 6 else 2) == buffer.remaining().toLong()) { "Invalid file metadata length" }
        var totalCapacity = 0L
        for ((group, entry) in entries.withIndex()) {
            entry.filesIndexes = IntArray(counts[group])
            var fileId = 0
            for (index in entry.filesIndexes.indices) {
                val delta = buffer.short.toInt() and 0xFFFF
                require(index == 0 || delta > 0) { "Duplicate file ID" }
                fileId = Math.addExact(fileId, delta)
                entry.filesIndexes[index] = fileId
            }
            val capacity = (entry.filesIndexes.lastOrNull() ?: -1).toLong() + 1
            totalCapacity += capacity
            require(totalCapacity <= 20_000_000) { "Reference file capacity exceeds server limit" }
        }
        // File name hashes are not needed for numeric file lookup; the packed table retains them.
        if (named) buffer.position(buffer.limit())
    }

    internal fun matchesGroup(groupId: Int, packed: ByteArray): Boolean {
        val group = containers.getOrNull(groupId) ?: return false
        if (packed.size < 5) return false
        val compression = packed[0].toInt() and 0xFF
        if (compression !in 0..2) return false
        val header = if (compression == 0) 5 else 9
        val length = ByteBuffer.wrap(packed, 1, 4).int
        if (length !in 0..(packed.size - header)) return false
        val end = header + length
        val trailer = packed.size - end
        if (trailer != 0 && trailer != 2) return false
        if (trailer == 2) {
            val version = ByteBuffer.wrap(packed, end, 2).short.toInt() and 0xFFFF
            if (version != (group.version and 0xFFFF)) return false
        }
        return CRC32().apply { update(packed, 0, end) }.value.toInt() == group.crc
    }

    companion object {

        @JvmStatic
        fun unpackCacheContainer(packedData: ByteArray): ByteArray? {
            if (packedData.size < 5) return null
            val buffer = ByteBuffer.wrap(packedData)
            val compression = buffer.get().toInt() and 0xFF
            val size = buffer.int
            if (compression !in 0..2 || size !in 0..5000000) return null
            val header = if (compression == 0) 5 else 9
            val trailer = packedData.size.toLong() - header - size
            if (trailer != 0L && trailer != 2L) return null
            if (compression == 0) return ByteArray(size).also { buffer.get(it) }
            val unpackedSize = buffer.int
            if (unpackedSize !in 0..20000000) return null
            return ByteArray(unpackedSize).also {
                val success = if (compression == 1) BZip2Decompressor.decompressChecked(it, packedData, size, 9)
                else GZipDecompressor.decompress(it, packedData, 9, 9 + size)
                if (!success) return null
            }
        }
    }
}
