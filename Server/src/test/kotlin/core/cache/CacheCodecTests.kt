package core.cache

import core.cache.crypto.ISAACCipher
import core.cache.crypto.XTEACryption
import core.cache.def.impl.AnimationDefinition
import core.cache.misc.ContainersInformation
import core.cache.misc.buffer.BufferInputStream
import core.cache.misc.buffer.ByteBufferUtils
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.io.ByteArrayOutputStream
import java.io.RandomAccessFile
import java.nio.file.Path
import org.junit.jupiter.api.io.TempDir
import java.nio.ByteBuffer
import java.util.zip.GZIPOutputStream
import java.util.zip.CRC32
import java.util.Base64

/**
 * Regression tests for revision 578 cache and protocol codecs.
 */
class CacheCodecTests {
    @Test
    fun keepsBothWordsOfSequenceFrameIds() {
        val encoded = ByteBuffer.allocate(32)
        encoded.put(1).putShort(1).putShort(4).putShort(0x4567).putShort(0x1234)
        encoded.put(12).put(1).putShort(0x7654).putShort(0x4321).put(0).flip()
        val sequence = AnimationDefinition()
        sequence.readValueLoop(encoded)
        assertArrayEquals(intArrayOf(0x12344567), sequence.frameIds)
        assertArrayEquals(intArrayOf(0x43217654), sequence.interfaceFrameIds)
    }

    @Test
    fun leavesDiskRevisionOutsideEncryptedContainer(@TempDir directory: Path) {
        val keys = intArrayOf(1, 2, 3, 4)
        val payload = ByteArray(14) { (it + 1).toByte() }
        val packed = ByteBuffer.allocate(5 + payload.size + 2)
        packed.put(0).putInt(payload.size).put(payload).putShort(0x5678)
        XTEACryption.encrypt(keys, packed, 5, 5 + payload.size)
        RandomAccessFile(directory.resolve("index").toFile(), "rw").use { index ->
            RandomAccessFile(directory.resolve("data").toFile(), "rw").use { data ->
                val encrypted = packed.array()
                writeGroup(index, data, encrypted)
                val info = reference(encrypted.copyOf(encrypted.size - 2))
                val cache = CacheFile(5, index, data, 1024, ByteArray(520), info)
                assertArrayEquals(encrypted, cache.getContainerData(7))
                assertArrayEquals(payload, cache.getContainerUnpackedData(7, keys))
                assertNull(cache.getContainerUnpackedData(7, intArrayOf(1, 2, 3)))
                writeGroup(index, data, encrypted.copyOf().apply { this[lastIndex] = 0 })
                assertNull(cache.getContainerUnpackedData(7, keys))
            }
        }
    }

    @Test
    fun readsUnsignedStreamBytesAndReportsEndOfInput() {
        val input = BufferInputStream(ByteBuffer.wrap(byteArrayOf(0, 127, 128.toByte(), 255.toByte())))
        assertEquals(listOf(0, 127, 128, 255, -1), List(5) { input.read() })
    }

    @Test
    fun readsSmartValuesAtEncodingBoundaries() {
        val buffer = ByteBuffer.wrap(byteArrayOf(0, 127, 128.toByte(), 128.toByte(), 255.toByte(), 255.toByte()))
        assertEquals(listOf(0, 127, 128, 32767), List(4) { ByteBufferUtils.getSmart(buffer) })
    }

    @Test
    fun encryptsOnlyCompleteXteaBlocksWithoutMovingTheBuffer() {
        val original = ByteArray(30) { it.toByte() }
        val buffer = ByteBuffer.wrap(original.copyOf()).apply { position(3) }
        val keys = intArrayOf(Int.MIN_VALUE, -1, 0, Int.MAX_VALUE)
        XTEACryption.encrypt(keys, buffer, 5, 26)
        assertEquals(3, buffer.position())
        assertArrayEquals(original.copyOfRange(0, 5), buffer.array().copyOfRange(0, 5))
        assertArrayEquals(original.copyOfRange(21, 30), buffer.array().copyOfRange(21, 30))
        XTEACryption.decrypt(keys, buffer, 5, 26)
        assertArrayEquals(original, buffer.array())
        assertEquals(3, buffer.position())
    }

    @Test
    fun unpacksGzipContainersWithTrailingRevisionBytes() {
        val data = ByteArray(2048) { (it * 37).toByte() }
        val compressed = ByteArrayOutputStream().also { output ->
            GZIPOutputStream(output).use { it.write(data) }
        }.toByteArray()
        val container = ByteBuffer.allocate(11 + compressed.size)
            .put(2).putInt(compressed.size).putInt(data.size).put(compressed).putShort(578)
        assertArrayEquals(data, ContainersInformation.unpackCacheContainer(container.array()))
        assertNull(ContainersInformation.unpackCacheContainer(byteArrayOf(0, -1, -1, -1, -1)))
    }

    @Test
    fun matchesRt5OpcodeCipherAcrossStateRollovers() {
        val cipher = ISAACCipher(intArrayOf(Int.MIN_VALUE, -1, 0, Int.MAX_VALUE))
        val expected = mapOf(0 to -865494573, 255 to -295081351, 256 to -1023850231,
            511 to 2074757517, 512 to 803662694, 1023 to 700053924, 1024 to 123248058)
        repeat(1025) { offset ->
            val word = cipher.nextValue
            expected[offset]?.let { assertEquals(it, word, "ISAAC word $offset") }
        }
    }

    @Test
    fun rejectsInvalidGzipLengthAndChecksum() {
        val data = ByteArray(1024) { it.toByte() }
        val compressed = ByteArrayOutputStream().also { output ->
            GZIPOutputStream(output).use { it.write(data) }
        }.toByteArray()
        val packed = ByteBuffer.allocate(9 + compressed.size)
            .put(2).putInt(compressed.size).putInt(data.size).put(compressed).array()
        assertArrayEquals(data, ContainersInformation.unpackCacheContainer(packed))
        for (size in listOf(data.size - 1, data.size + 1)) {
            val invalid = packed.copyOf().also { ByteBuffer.wrap(it).putInt(5, size) }
            assertNull(ContainersInformation.unpackCacheContainer(invalid))
        }
        val invalidCrc = packed.copyOf().apply { this[size - 8] = (this[size - 8].toInt() xor 1).toByte() }
        assertNull(ContainersInformation.unpackCacheContainer(invalidCrc))
        assertNull(ContainersInformation.unpackCacheContainer(packed.copyOf(packed.size - 1)))
    }

    @Test
    fun unpacksNativeHeaderlessBzip2() {
        val data = "RuneScape 578 cache codec\n".repeat(32).toByteArray(Charsets.US_ASCII)
        // Independent BZIP2 level-1 fixture with the BZh1 header removed.
        val compressed = Base64.getDecoder().decode("MUFZJlNZcoYDqwAAf9uAABBAAALAGAAuQcIAIACQKYACaBVU9RmpkNpMA8BIIBYFwSCQWBIEAuDAMg5BoFA0CgUDINggGAbB+LuSKcKEg5QwHVg=")
        val packed = ByteBuffer.allocate(9 + compressed.size)
            .put(1).putInt(compressed.size).putInt(data.size).put(compressed).array()
        assertArrayEquals(data, ContainersInformation.unpackCacheContainer(packed))
        val invalid = packed.copyOf().apply { this[15] = (this[15].toInt() xor 1).toByte() }
        assertNull(ContainersInformation.unpackCacheContainer(invalid))
    }

    @Test
    fun validatesReferenceTableFormatsAndGroupIntegrity() {
        val empty = pack(byteArrayOf(5, 0, 0, 0))
        val table = ContainersInformation(empty)
        assertEquals(0, table.revision)
        assertEquals(0, table.containersIndexes.size)
        assertEquals(609698396, table.informationContainer.crc)
        assertThrows(IllegalArgumentException::class.java) {
            ContainersInformation(pack(byteArrayOf(7, 0, 0, 0)))
        }
        val packed = pack(byteArrayOf(1, 2, 3))
        val info = reference(packed)
        assertEquals(123, info.revision)
        assertArrayEquals(intArrayOf(7), info.containersIndexes)
        assertTrue(info.matchesGroup(7, packed))
        assertTrue(info.matchesGroup(7, packed + byteArrayOf(0x56, 0x78)))
        assertFalse(info.matchesGroup(7, packed + byteArrayOf(0x56, 0x79)))
        assertFalse(info.matchesGroup(7, packed + byteArrayOf(1)))
        assertFalse(info.matchesGroup(6, packed))
        assertFalse(info.matchesGroup(7, packed.copyOf().apply { this[5] = 9 }))
    }

    @Test
    fun readsSparseFilesAndRejectsMalformedChunkTables(@TempDir directory: Path) {
        val group = ByteBuffer.allocate(25)
            .put(byteArrayOf(1, 2, 9, 10, 11, 3, 4, 12))
            .putInt(2).putInt(1).putInt(2).putInt(-1).put(2).array()
        RandomAccessFile(directory.resolve("index").toFile(), "rw").use { index ->
            RandomAccessFile(directory.resolve("data").toFile(), "rw").use { data ->
                fun manager(payload: ByteArray): CacheFileManager {
                    val packed = pack(payload)
                    writeGroup(index, data, packed)
                    val info = reference(packed)
                    return CacheFileManager(CacheFile(5, index, data, 4096, ByteArray(520), info), info)
                }
                val valid = manager(group)
                assertArrayEquals(intArrayOf(2, 5), valid.getFileIds(7))
                assertEquals(6, valid.getFilesSize(7))
                assertFalse(valid.validFile(7, 3))
                assertNull(valid.getFileData(7, 3))
                assertArrayEquals(byteArrayOf(1, 2, 3, 4), valid.getFileData(7, 2))
                assertArrayEquals(byteArrayOf(9, 10, 11, 12), valid.getFileData(7, 5))
                val malformed = group.copyOf().also { ByteBuffer.wrap(it).putInt(20, 100) }
                assertNull(manager(malformed).getFileData(7, 2))
                assertNull(manager(group.copyOf().apply { this[lastIndex] = 0 }).getFileData(7, 2))
            }
        }
    }

    @Test
    fun rejectsInvalidSectorChainsAndGroupCrc(@TempDir directory: Path) {
        val packed = pack(ByteArray(1100) { it.toByte() })
        RandomAccessFile(directory.resolve("index").toFile(), "rw").use { index ->
            RandomAccessFile(directory.resolve("data").toFile(), "rw").use { data ->
                val cache = CacheFile(5, index, data, 4096, ByteArray(520), reference(packed))
                writeGroup(index, data, packed)
                assertArrayEquals(packed, cache.getContainerData(7))
                data.seek(520L + 7)
                data.writeByte(4)
                assertNull(cache.getContainerData(7))
                writeGroup(index, data, packed)
                data.seek(1040L + 2)
                data.writeShort(0)
                assertNull(cache.getContainerData(7))
                writeGroup(index, data, packed.copyOf().apply { this[10] = (this[10].toInt() xor 1).toByte() })
                assertNull(cache.getContainerData(7))
                writeGroup(index, data, packed)
                data.setLength(data.length() - 1)
                assertNull(cache.getContainerData(7))
            }
        }
    }

    @Test
    fun encodesJs5BlockMarkersPriorityAndXorWithoutRevisionTrailer() {
        for (size in listOf(0, 503, 504, 505, 1015, 1016)) {
            val payload = ByteArray(size) { it.toByte() }
            val packed = pack(payload) + byteArrayOf(0x56, 0x78)
            for (priority in listOf(true, false)) {
                val xor = 0xA5
                val encoded = requireNotNull(Cache.encodeJs5Group(5, 7, priority, xor, packed))
                val bytes = ByteArray(encoded.remaining()) { (encoded.get().toInt() xor xor).toByte() }
                val wire = ByteBuffer.wrap(bytes)
                assertEquals(5, wire.get().toInt() and 255)
                assertEquals(7, wire.short.toInt() and 65535)
                assertEquals(if (priority) 0 else 128, wire.get().toInt() and 255)
                assertEquals(size, wire.int)
                val decoded = ByteArray(size) {
                    if (wire.position() % 512 == 0) assertEquals(255, wire.get().toInt() and 255)
                    wire.get()
                }
                assertArrayEquals(payload, decoded)
                assertFalse(wire.hasRemaining())
            }
        }
    }

    private fun pack(data: ByteArray): ByteArray =
        ByteBuffer.allocate(5 + data.size).put(0).putInt(data.size).put(data).array()

    private fun reference(packed: ByteArray): ContainersInformation {
        val crc = CRC32().apply { update(packed) }.value.toInt()
        val metadata = ByteBuffer.allocate(24).put(6).putInt(123).put(0).putShort(1)
            .putShort(7).putInt(crc).putInt(0x12345678).putShort(2).putShort(2).putShort(3).array()
        return ContainersInformation(pack(metadata))
    }

    private fun writeGroup(index: RandomAccessFile, data: RandomAccessFile, packed: ByteArray) {
        fun medium(file: RandomAccessFile, value: Int) {
            file.writeByte(value ushr 16)
            file.writeByte(value ushr 8)
            file.writeByte(value)
        }
        index.seek(7 * 6L)
        medium(index, packed.size)
        medium(index, 1)
        data.setLength(0)
        var offset = 0
        var part = 0
        while (offset < packed.size) {
            val length = minOf(512, packed.size - offset)
            data.seek(520L * (part + 1))
            data.writeShort(7)
            data.writeShort(part)
            medium(data, if (offset + length == packed.size) 0 else part + 2)
            data.writeByte(5)
            data.write(packed, offset, length)
            offset += length
            part++
        }
    }
}
