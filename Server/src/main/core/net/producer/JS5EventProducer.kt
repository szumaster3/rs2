package core.net.producer

import core.net.EventProducer
import core.net.IoReadEvent
import core.net.IoSession
import core.net.IoWriteEvent
import core.net.event.JS5ReadEvent
import core.net.event.JS5WriteEvent
import java.nio.ByteBuffer

/**
 * Produces JS-5 I/O events.
 *
 * @author Tyler
 * @author Emperor
 */
class JS5EventProducer : EventProducer {
    override fun produceReader(session: IoSession, buffer: ByteBuffer): IoReadEvent =
        JS5ReadEvent(session, buffer)

    override fun produceWriter(session: IoSession, context: Any): IoWriteEvent =
        JS5WriteEvent(session, context)
}
