package core.net.event

import core.api.log
import core.net.IoSession
import core.net.IoWriteEvent
import core.net.packet.IoBuffer
import core.net.packet.PacketHeader
import core.net.packet.ServerProt
import core.tools.Log
import java.nio.ByteBuffer

/**
 * Handles game packet writing events.
 *
 * @author Emperor
 */
class GameWriteEvent(session: IoSession, context: Any) : IoWriteEvent(session, context) {
    override fun write(session: IoSession, context: Any) {
        if (context !is IoBuffer) {
            log(javaClass, Log.ERR, "Rejected unframed gameplay write")
            return
        }
        val opcode = context.opcode()
        if (opcode < 0) {
            log(javaClass, Log.ERR, "Rejected gameplay buffer without an opcode")
            return
        }
        val buf = context.toByteBuffer().flip()
        val size = buf.remaining()
        if (size > ServerProt.MAX_PAYLOAD_SIZE) {
            log(javaClass, Log.ERR, "Oversized gameplay payload ${ServerProt.name(opcode)}: $size bytes; closing session")
            return session.disconnect()
        }
        if (!ServerProt.validate(opcode, context.header, size)) {
            log(javaClass, Log.ERR, "Rejected outgoing opcode $opcode: expected ${ServerProt.expected(opcode)}, actual ${context.header}/$size")
            return
        }
        val response = ByteBuffer.allocate(size + 4)
        response.put(0) // Fill the opcode when committing to the queue.
        when (context.header) {
            PacketHeader.BYTE -> response.put(size.toByte())
            PacketHeader.SHORT -> response.putShort(size.toShort())
            PacketHeader.NORMAL -> Unit
        }
        response.put(buf).flip()
        session.queueGameFrame(response, opcode)
    }
}
