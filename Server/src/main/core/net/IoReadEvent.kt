package core.net

import java.nio.ByteBuffer

/**
 * Handles a reading event.
 *
 * @author Emperor
 */
abstract class IoReadEvent(
    private val session: IoSession,
    private var buffer: ByteBuffer
) : Runnable {
    @JvmField
    protected var usedQueuedBuffer = false

    override fun run() {
        try {
            session.readingQueue?.let { queued ->
                buffer = queued.put(buffer)
                buffer.flip()
                session.readingQueue = null
                usedQueuedBuffer = true
            }
            read(session, buffer)
        } catch (t: Throwable) {
            t.printStackTrace()
            session.disconnect()
        }
    }

    /** Queues the buffer until more data has been received. */
    open fun queueBuffer(vararg data: Int) {
        val queue = ByteBuffer.allocate(data.size + buffer.remaining() + 100_000)
        for (value in data) queue.put(value.toByte())
        session.readingQueue = queue.put(buffer)
    }

    abstract fun read(session: IoSession, buffer: ByteBuffer)
}
