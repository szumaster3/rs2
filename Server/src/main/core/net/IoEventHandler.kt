package core.net

import core.net.event.GameReadEvent
import core.net.event.HSReadEvent
import core.net.event.JS5ReadEvent
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.channels.ClosedChannelException
import java.nio.channels.ReadableByteChannel
import java.nio.channels.SelectionKey
import java.nio.channels.Selector
import java.nio.channels.ServerSocketChannel
import java.util.concurrent.ExecutorService

/**
 * I/O event handling.
 *
 * @author Emperor
 */
open class IoEventHandler(@JvmField protected val service: ExecutorService) {

    /**
     * Called when making a new connection.
     */
    @Throws(IOException::class)
    open fun connect(key: SelectionKey) {
        // Empty.
    }

    /**
     * Used for accepting a new connection.
     */
    @Throws(IOException::class)
    open fun accept(key: SelectionKey, selector: Selector) {
        val channel = (key.channel() as ServerSocketChannel).accept() ?: return
        channel.configureBlocking(false)
        channel.socket().tcpNoDelay = true
        channel.register(selector, SelectionKey.OP_READ)
    }

    /**
     * Reads the incoming packet data.
     */
    @Throws(IOException::class)
    open fun read(key: SelectionKey) {
        if (!key.isValid) return

        val channel = key.channel() as ReadableByteChannel
        val buffer = ByteBuffer.allocate(100_000)
        var session = key.attachment() as IoSession?

        val bytesRead = try {
            channel.read(buffer)
        } catch (e: IOException) {
            System.err.println("[Network] Read failed: $e")
            disconnect(key, e)
            return
        }

        if (bytesRead == -1) {
            println("[Network] Remote EOF: $session")
            disconnect(key, null)
            return
        }
        if (bytesRead == 0) return

        buffer.flip()
        if (session == null) {
            session = IoSession(key, service)
            key.attach(session)
        }

        val reader = session.producer.produceReader(session, buffer)
        val js5Handshake = reader is HSReadEvent &&
            (session.readingQueue?.get(0) ?: buffer.get(buffer.position())).toInt() and 0xFF == 15
        if (reader is GameReadEvent || reader is JS5ReadEvent || js5Handshake) {
            // Preserve selector read order for stateful and fragmented packets.
            reader.run()
        } else {
            service.execute(reader)
        }
    }

    /**
     * Writes the outgoing packet data.
     */
    open fun write(key: SelectionKey) {
        if (!key.isValid) return

        val session = key.attachment() as IoSession?
        key.interestOps(key.interestOps() and SelectionKey.OP_WRITE.inv())
        session?.write()
    }

    /**
     * Disconnects a connection.
     */
    open fun disconnect(key: SelectionKey, t: Throwable?) {
        try {
            val session = key.attachment() as IoSession?
            if (t != null) {
                val cause = t.toString()
                if (t !is ClosedChannelException &&
                    !cause.contains("De externe host") &&
                    !cause.contains("De software op uw") &&
                    !cause.contains("An established connection was aborted") &&
                    !cause.contains("An existing connection") &&
                    !cause.contains("AsynchronousClose") &&
                    !cause.contains("reset by peer")
                ) {
                    t.printStackTrace()
                }
            }
            session?.disconnect()
        } catch (e: Throwable) {
            e.printStackTrace()
        } finally {
            key.cancel()
            try {
                if (key.channel().isOpen) key.channel().close()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }
}
