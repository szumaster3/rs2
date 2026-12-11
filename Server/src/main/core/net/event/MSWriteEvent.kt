package core.net.event

import core.net.IoSession
import core.net.IoWriteEvent
import core.net.packet.IoBuffer
import core.net.packet.PacketHeader
import java.nio.ByteBuffer

/**
 * Handles management server write events.
 *
 * @author Emperor
 */
class MSWriteEvent(session: IoSession, context: Any) : IoWriteEvent(session, context) {
    override fun write(session: IoSession, context: Any) {
        val packet = context as IoBuffer
        val payload = packet.toByteBuffer()
        val size = payload.position()
        val buffer = ByteBuffer.allocate(1 + size + packet.header.ordinal)
        buffer.put(packet.opcode().toByte())
        when (packet.header) {
            PacketHeader.NORMAL -> Unit
            PacketHeader.BYTE -> buffer.put(size.toByte())
            PacketHeader.SHORT -> buffer.putShort(size.toShort())
        }
        buffer.put(payload.flip())
        session.queue(buffer.flip())
    }
}
