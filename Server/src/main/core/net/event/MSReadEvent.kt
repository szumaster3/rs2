package core.net.event

import core.net.IoReadEvent
import core.net.IoSession
import java.nio.ByteBuffer

/**
 * Handles reading Management server packets.
 *
 * @author Emperor
 */
class MSReadEvent(session: IoSession, buffer: ByteBuffer) : IoReadEvent(session, buffer) {
    override fun read(session: IoSession, buffer: ByteBuffer) {
        while (buffer.hasRemaining()) {
            val opcode = buffer.get().toInt() and 0xFF
            if (opcode !in PACKET_SIZE.indices) break
            val header = PACKET_SIZE[opcode]
            if (buffer.remaining() < -header) return queueBuffer(opcode)
            val size = when (header) {
                -1 -> buffer.get().toInt() and 0xFF
                -2 -> buffer.short.toInt() and 0xFFFF
                else -> header
            }
            if (buffer.remaining() < size) {
                when (header) {
                    -2 -> queueBuffer(opcode, size shr 8, size)
                    -1 -> queueBuffer(opcode, size)
                    else -> queueBuffer(opcode)
                }
                return
            }
            buffer.position(buffer.position() + size)
        }
    }

    companion object {
        private val PACKET_SIZE = intArrayOf(-1, -1, -1, -2, -1, -1, -2, -1, -2, -1, 4, -1, -1, -1, -1, -1, -1, -1, -1, -1)
    }
}
