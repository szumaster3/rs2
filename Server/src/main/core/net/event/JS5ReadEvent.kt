package core.net.event

import core.cache.misc.buffer.ByteBufferUtils
import core.net.IoReadEvent
import core.net.IoSession
import java.nio.ByteBuffer

/**
 * Handles JS-5 reading events.
 *
 * @author Emperor
 */
class JS5ReadEvent(session: IoSession, buffer: ByteBuffer) : IoReadEvent(session, buffer) {

    override fun read(session: IoSession, buffer: ByteBuffer) {
        while (buffer.hasRemaining()) {
            val opcode = buffer.get().toInt() and 0xFF
            if (buffer.remaining() < 3) {
                queueBuffer(opcode)
                return
            }

            val payload = ByteBufferUtils.getMedium(buffer)
            when (opcode) {
                0, 1 -> session.js5Queue.queue(payload ushr 16, payload and 0xFFFF, opcode == 1)
                2, 3 -> if (payload != 0) {
                    session.disconnect()
                    return
                }
                4 -> {
                    if (payload and 0xFFFF != 0) {
                        session.disconnect()
                        return
                    }
                    session.js5Encryption = payload ushr 16
                }
                6 -> if (payload != 3) {
                    session.disconnect()
                    return
                }
                7 -> {
                    session.disconnect()
                    return
                }
                else -> {
                    session.disconnect()
                    return
                }
            }
        }
    }
}
