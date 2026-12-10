package core.cache.gzip

import java.io.ByteArrayInputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.util.zip.GZIPInputStream

object GZipDecompressor {
    @JvmStatic
    fun decompress(buffer: ByteBuffer, data: ByteArray) {
        val packed = ByteArray(buffer.remaining())
        buffer.duplicate().get(packed)
        decompress(data, packed, 0, packed.size)
    }

    @JvmStatic
    fun decompress(compressed: ByteArray, data: ByteArray, offset: Int, length: Int): Boolean {
        if (offset < 0 || length > data.size || length < offset || length - offset < 18) return false
        return try {
            GZIPInputStream(ByteArrayInputStream(data, offset, length - offset)).use { input ->
                var position = 0
                while (position < compressed.size) {
                    val count = input.read(compressed, position, compressed.size - position)
                    if (count < 0) return false
                    position += count
                }
                // Reading to EOF also verifies the GZIP CRC and ISIZE trailer.
                input.read() == -1
            }
        } catch (_: IOException) {
            false
        }
    }
}
