package core.cache

import core.cache.crypto.XTEACryption
import core.cache.misc.ContainersInformation
import java.io.IOException
import java.io.RandomAccessFile
import java.nio.ByteBuffer

/**
 * @author Dragonkk
 */
class CacheFile @JvmOverloads constructor(
    private val indexFileId: Int,
    private val indexFile: RandomAccessFile,
    private val dataFile: RandomAccessFile,
    private val maxContainerSize: Int,
    private val cacheFileBuffer: ByteArray,
    private val information: ContainersInformation? = null,
) {
    @JvmOverloads
    fun getContainerUnpackedData(containerId: Int, xteaKeys: IntArray? = null): ByteArray? {
        var packed = getContainerData(containerId) ?: return null
        if (xteaKeys != null && xteaKeys.size != 4) return null
        if (xteaKeys != null && xteaKeys.any { it != 0 }) {
            if (packed.size < 5) return null
            val buffer = ByteBuffer.wrap(packed)
            val compression = packed[0].toInt() and 0xFF
            if (compression !in 0..2) return null
            val header = if (compression == 0) 5 else 9
            val length = buffer.getInt(1)
            if (length !in 0..(packed.size - header)) return null
            packed = XTEACryption.decrypt(xteaKeys, buffer, 5, header + length).array()
        }
        return ContainersInformation.unpackCacheContainer(packed)
    }

    fun getContainerData(containerId: Int): ByteArray? {
        val data = readContainer(containerId) ?: return null
        if (information != null && !information.matchesGroup(containerId, data)) return null
        return data
    }

    private fun readContainer(containerId: Int): ByteArray? = synchronized(dataFile) {
        try {
            if (containerId !in 0..0xFFFF || indexFile.length() < 6L * (containerId + 1)) return@synchronized null
            indexFile.seek(6L * containerId)
            indexFile.readFully(cacheFileBuffer, 0, 6)
            val size = medium(0)
            var sector = medium(3)
            if (size !in 1..maxContainerSize || sector <= 0 || sector > dataFile.length() / 520) return@synchronized null
            val data = ByteArray(size)
            var position = 0
            var part = 0
            while (position < size) {
                if (sector <= 0 || sector > dataFile.length() / 520) return@synchronized null
                dataFile.seek(520L * sector)
                val count = minOf(size - position, 512)
                if (dataFile.filePointer + 8 + count > dataFile.length()) return@synchronized null
                dataFile.readFully(cacheFileBuffer, 0, 8 + count)
                val storedId = ((cacheFileBuffer[0].toInt() and 0xFF) shl 8) or (cacheFileBuffer[1].toInt() and 0xFF)
                val storedPart = ((cacheFileBuffer[2].toInt() and 0xFF) shl 8) or (cacheFileBuffer[3].toInt() and 0xFF)
                val nextSector = medium(4)
                if (storedId != containerId || storedPart != part || cacheFileBuffer[7].toInt() and 0xFF != indexFileId ||
                    nextSector > dataFile.length() / 520) return@synchronized null
                cacheFileBuffer.copyInto(data, position, 8, 8 + count)
                position += count
                if ((position == size) != (nextSector == 0)) return@synchronized null
                part++
                sector = nextSector
            }
            data
        } catch (_: IOException) {
            null
        }
    }
    private fun medium(offset: Int): Int =
        ((cacheFileBuffer[offset].toInt() and 0xFF) shl 16) or
            ((cacheFileBuffer[offset + 1].toInt() and 0xFF) shl 8) or
            (cacheFileBuffer[offset + 2].toInt() and 0xFF)
}
