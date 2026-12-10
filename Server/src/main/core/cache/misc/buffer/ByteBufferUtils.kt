package core.cache.misc.buffer

import core.tools.CP1252
import java.nio.ByteBuffer

object ByteBufferUtils {

    @JvmStatic
    fun getString(buffer: ByteBuffer): String = buildString {
        while (true) {
            val value = buffer.get()
            if (value == 0.toByte()) break
            append(CP1252.getFromByte(value))
        }
    }

    @JvmStatic
    fun putString(value: String, buffer: ByteBuffer) {
        buffer.put(value.toByteArray(Charsets.UTF_8)).put(0)
    }

    @JvmStatic
    fun getMedium(buffer: ByteBuffer): Int =
        ((buffer.get().toInt() and 0xFF) shl 16) or
            ((buffer.get().toInt() and 0xFF) shl 8) or (buffer.get().toInt() and 0xFF)

    @JvmStatic
    fun getSmart(buffer: ByteBuffer): Int {
        val first = buffer.get().toInt() and 0xFF
        return if (first <= 127) first else ((first shl 8) or (buffer.get().toInt() and 0xFF)) - 32768
    }

    @JvmStatic
    fun getBigSmart(buffer: ByteBuffer): Int {
        var value = 0
        while (true) {
            val part = getSmart(buffer)
            value += part
            if (part != 32767) return value
        }
    }
}
