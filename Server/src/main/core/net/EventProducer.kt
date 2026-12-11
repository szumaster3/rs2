package core.net

import java.nio.ByteBuffer

/**
 * Used for producing I/O events.
 *
 * @author Emperor
 */
interface EventProducer {
    fun produceReader(session: IoSession, buffer: ByteBuffer): IoReadEvent

    fun produceWriter(session: IoSession, context: Any): IoWriteEvent
}
