package core.net.packet

import core.cache.misc.buffer.ByteBufferUtils
import core.tools.CP1252
import java.nio.BufferUnderflowException
import java.nio.ByteBuffer
import java.util.zip.CRC32

/**
 * Reads and writes packet payloads with protocol byte transformations.
 *
 * @author Emperor
 */
class IoBuffer(private val opcode: Int, val header: PacketHeader, private val buf: ByteBuffer) {
    constructor() : this(-1)
    constructor(opcode: Int) : this(opcode, PacketHeader.NORMAL, ByteBuffer.allocate(2048))
    constructor(opcode: Int, header: PacketHeader) : this(opcode, header, (1 shl 16) + 1)
    constructor(opcode: Int, header: PacketHeader, capacity: Int) : this(opcode, header, ByteBuffer.allocate(capacity))

    /**
     * Current byte cursor.
     */
    val position: Int get() = buf.position()

    /**
     * Current bit cursor.
     */
    var bitPosition: Int = 0
        private set

    /**
     * Resets the byte and bit cursors for reuse.
     */
    fun clear(): IoBuffer = apply {
        buf.clear()
        bitPosition = 0
    }

    // Protocol writes

    /**
     * Writes the low eight bits of [value].
     */
    fun p1(value: Int): IoBuffer = apply { buf.put(value.toByte()) }

    /**
     * Writes a byte with an additive transformation.
     */
    fun p1add(value: Int): IoBuffer = p1(value + 128)

    /**
     * Writes a byte with a subtractive transformation.
     */
    fun p1sub(value: Int): IoBuffer = p1(128 - value)

    /**
     * Writes a negated byte.
     */
    fun p1neg(value: Int): IoBuffer = p1(-value)

    /**
     * Writes a big-endian 16-bit value.
     */
    fun p2(value: Int): IoBuffer = p1(value shr 8).p1(value)

    /**
     * Writes a big-endian short with an additive low byte.
     */
    fun p2add(value: Int): IoBuffer = p1(value shr 8).p1add(value)

    /**
     * Writes a little-endian 16-bit value.
     */
    fun ip2(value: Int): IoBuffer = p1(value).p1(value shr 8)

    /**
     * Writes a little-endian short with an additive low byte.
     */
    fun ip2add(value: Int): IoBuffer = p1add(value).p1(value shr 8)

    /**
     * Writes a big-endian 32-bit value.
     */
    fun p4(value: Int): IoBuffer = p1(value shr 24).p1(value shr 16).p1(value shr 8).p1(value)

    /**
     * Writes a little-endian 32-bit value.
     */
    fun ip4(value: Int): IoBuffer = p1(value).p1(value shr 8).p1(value shr 16).p1(value shr 24)

    /**
     * Writes an unsigned smart in the range 0..32767.
     */
    fun psmarts(value: Int): IoBuffer {
        require(value in 0..32767) { "smart out of range: $value" }
        return if (value < 128) p1(value) else p2(value + 32768)
    }

    // Protocol reads

    /**
     * Reads an unsigned byte.
     */
    fun g1(): Int = buf.get().toInt() and 0xFF

    /**
     * Reads a signed byte.
     */
    fun g1b(): Int = buf.get().toInt()

    /**
     * Reads an unsigned big-endian short.
     */
    fun g2(): Int = (g1() shl 8) or g1()

    /**
     * Reads a signed big-endian short.
     */
    fun g2b(): Int = g2().toShort().toInt()

    /**
     * Reads an unsigned big-endian 24-bit value.
     */
    fun g3(): Int = (g1() shl 16) or (g1() shl 8) or g1()

    /**
     * Reads a big-endian 32-bit value.
     */
    fun g4(): Int = (g1() shl 24) or (g1() shl 16) or (g1() shl 8) or g1()

    // Packet writer API

    /**
     * Writes a byte.
     */
    fun put(value: Int): IoBuffer = p1(value)
    /**
     * Writes an additive byte.
     */
    fun putA(value: Int): IoBuffer = p1add(value)
    /**
     * Writes a negated byte.
     */
    fun putC(value: Int): IoBuffer = p1neg(value)
    /**
     * Writes a subtractive byte.
     */
    fun putS(value: Int): IoBuffer = p1sub(value)

    /**
     * Writes bytes from [offset] up to the exclusive end index [len].
     */
    fun putBytes(data: ByteArray, offset: Int, len: Int): IoBuffer = apply {
        for (i in offset until len) put(data[i].toInt())
    }

    /**
     * Writes a big-endian 24-bit value.
     */
    fun putTri(value: Int): IoBuffer = p1(value shr 16).p1(value shr 8).p1(value)

    /**
     * Writes a short in the backing buffer's byte order.
     */
    fun putShort(value: Int): IoBuffer = apply { buf.putShort(value.toShort()) }

    /**
     * Writes a little-endian short.
     */
    fun putLEShort(value: Int): IoBuffer = ip2(value)
    /**
     * Writes a big-endian short with an additive low byte.
     */
    fun putShortA(value: Int): IoBuffer = p2add(value)
    /**
     * Writes a little-endian short with an additive low byte.
     */
    fun putLEShortA(value: Int): IoBuffer = ip2add(value)

    /**
     * Writes an int in the backing buffer's byte order.
     */
    fun putInt(value: Int): IoBuffer = apply { buf.putInt(value) }

    /**
     * Writes a little-endian int.
     */
    fun putLEInt(value: Int): IoBuffer = ip4(value)

    /**
     * Writes an int in byte order 1, 0, 3, 2 (least significant byte is 0).
     */
    fun putIntA(value: Int): IoBuffer = p1(value shr 8).p1(value).p1(value shr 24).p1(value shr 16)

    /**
     * Writes an int in byte order 2, 3, 0, 1 (least significant byte is 0).
     */
    fun putIntB(value: Int): IoBuffer = p1(value shr 16).p1(value shr 24).p1(value).p1(value shr 8)

    /**
     * Writes a long in the backing buffer's byte order.
     */
    fun putLong(value: Long): IoBuffer = apply { buf.putLong(value) }

    /**
     * Writes a one- or two-byte smart using the backing buffer's byte order.
     */
    fun putSmart(value: Int): IoBuffer = if (value > Byte.MAX_VALUE) putShort(value + 32768) else p1(value)

    /**
     * Writes a NUL-terminated CP1252 string.
     */
    fun putString(value: String): IoBuffer = apply {
        require('\u0000' !in value) { "NUL in protocol string" }
        for (character in value) buf.put(CP1252.getByte(character))
        buf.put(0.toByte())
    }

    /**
     * Appends all bytes in [value].
     */
    fun put(value: ByteArray): IoBuffer = apply { buf.put(value) }

    /**
     * Writes bytes in reverse order with an additive transformation.
     * [offset] is the last index relative to [start].
     */
    fun putReverseA(data: ByteArray, start: Int, offset: Int) {
        for (i in start + offset downTo start) putA(data[i].toInt())
    }

    /**
     * Writes bytes in reverse order through the inclusive relative [offset].
     */
    fun putReverse(data: ByteArray, start: Int, offset: Int) {
        for (i in start + offset downTo start) put(data[i].toInt())
    }

    /**
     * Appends the written bytes of [buffer], flipping and consuming it.
     */
    fun put(buffer: IoBuffer): IoBuffer = apply {
        buffer.buf.flip()
        buf.put(buffer.buf)
    }

    /**
     * Appends the remaining bytes of [buffer].
     */
    fun put(buffer: ByteBuffer): IoBuffer = apply { buf.put(buffer) }

    // Bit access

    /**
     * Starts bit access at the current byte position.
     */
    fun setBitAccess(): IoBuffer = apply { bitPosition = buf.position() * 8 }

    /**
     * Writes the low [numBits] of [value], most significant bit first.
     */
    fun putBits(numBits: Int, value: Int): IoBuffer = apply {
        var bytePos = bitPosition shr 3
        var bitOffset = 8 - (bitPosition and 7)
        var remaining = numBits
        bitPosition += numBits
        while (remaining > bitOffset) {
            val mask = BIT_MASK[bitOffset]
            val current = buf.get(bytePos).toInt() and mask.inv()
            buf.put(bytePos++, (current or ((value shr (remaining - bitOffset)) and mask)).toByte())
            remaining -= bitOffset
            bitOffset = 8
        }
        val shift = bitOffset - remaining
        val mask = BIT_MASK[remaining] shl shift
        val current = buf.get(bytePos).toInt() and mask.inv()
        buf.put(bytePos, (current or ((value and BIT_MASK[remaining]) shl shift)).toByte())
    }

    /**
     * Aligns the byte cursor to the end of the written bits.
     */
    fun setByteAccess(): IoBuffer = apply { buf.position((bitPosition + 7) / 8) }

    // Packet reader API

    /**
     * Reads a signed byte.
     */
    fun get(): Int = g1b()

    /**
     * Reads an additive byte with the original signed result.
     */
    val a: Int get() = g1() - 128

    /**
     * Reads a negated signed byte.
     */
    val c: Int get() = -g1b()

    /**
     * Reads a subtractive byte with the original signed result.
     */
    val s: Int get() = 128 - g1()

    /**
     * Reads a signed short in the backing buffer's byte order.
     */
    val short: Int get() = buf.getShort().toInt()

    /**
     * Reads an unsigned little-endian short.
     */
    @get:JvmName("getLEShort")
    val leShort: Int get() = g1() or (g1() shl 8)

    /**
     * Reads an unsigned big-endian short with an additive low byte.
     */
    val shortA: Int get() = (g1() shl 8) or (a and 0xFF)

    /**
     * Reads an unsigned little-endian short with an additive low byte.
     */
    @get:JvmName("getLEShortA")
    val leShortA: Int get() = (a and 0xFF) or (g1() shl 8)

    /**
     * Reads an int in the backing buffer's byte order.
     */
    val int: Int get() = buf.getInt()

    /**
     * Reads a little-endian int.
     */
    @get:JvmName("getLEInt")
    val leInt: Int get() = g1() or (g1() shl 8) or (g1() shl 16) or (g1() shl 24)

    /**
     * Reads an int in byte order 1, 0, 3, 2.
     */
    val intA: Int get() = (g1() shl 8) or g1() or (g1() shl 24) or (g1() shl 16)

    /**
     * Reads an int in byte order 2, 3, 0, 1.
     */
    val intB: Int get() = (g1() shl 16) or (g1() shl 24) or g1() or (g1() shl 8)

    /**
     * Reads a long in the backing buffer's byte order.
     */
    val long: Long get() = buf.getLong()

    /**
     * Reads an unsigned one- or two-byte smart.
     */
    val smart: Int
        get() {
            val first = g1()
            return if (first < 128) first else ((first shl 8) or g1()) - 32768
        }

    /**
     * Reads a NUL-terminated protocol string.
     */
    val string: String get() = ByteBufferUtils.getString(buf)

    /**
     * Reads a string from the interface definition stream.
     */
    fun getJagString(): String = string

    // Buffer access

    /**
     * Returns the number of unread bytes.
     */
    fun remaining(): Int = buf.remaining()
    /**
     * Checks whether unread bytes remain.
     */
    fun hasRemaining(): Boolean = buf.hasRemaining()

    /**
     * Advances the byte cursor by [length] bytes.
     */
    fun skip(length: Int) {
        require(length >= 0) { "Negative skip length" }
        if (length > buf.remaining()) throw BufferUnderflowException()
        buf.position(buf.position() + length)
    }

    /**
     * Consumes and returns all unread bytes.
     */
    fun readRemainingBytes(): ByteArray = ByteArray(buf.remaining()).also { buf.get(it) }

    /**
     * Verifies the trailing CRC32 without moving the byte cursor.
     */
    fun hasValidTrailingCrc32(): Boolean {
        if (buf.remaining() < Int.SIZE_BYTES) return false
        val end = buf.limit() - Int.SIZE_BYTES
        val data = buf.duplicate()
        data.limit(end)
        val crc = CRC32()
        crc.update(data)
        return crc.value.toInt() == buf.getInt(end)
    }

    /**
     * Returns the backing buffer without copying.
     */
    fun toByteBuffer(): ByteBuffer = buf

    /**
     * Returns the packet opcode.
     */
    fun opcode(): Int = opcode

    /**
     * Returns the backing array without copying.
     */
    fun array(): ByteArray = buf.array()

    companion object {
        private val BIT_MASK = IntArray(32) { (1 shl it) - 1 }
    }
}
