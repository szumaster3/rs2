package core.net.event

import core.net.EventProducer
import core.net.IoReadEvent
import core.net.IoSession
import core.net.producer.RegistryEventProducer
import java.nio.ByteBuffer

/**
 * Handles the management server handshake read events.
 *
 * @author Emperor
 */
class MSHSReadEvent(session: IoSession, buffer: ByteBuffer) : IoReadEvent(session, buffer) {
    override fun read(session: IoSession, buffer: ByteBuffer) {
        if ((buffer.get().toInt() and 0xFF) == 14) {
            session.producer = REGISTRY_PRODUCER
            session.write(true)
        }
    }

    companion object {
        private val REGISTRY_PRODUCER: EventProducer = RegistryEventProducer()
    }
}
