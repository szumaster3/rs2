package core.net

import core.auth.AuthResponse
import core.cache.crypto.ISAACPair
import core.game.node.entity.player.Player
import core.game.node.entity.player.info.ClientInfo
import core.game.system.communication.ProfanityFilter
import core.game.world.map.Location
import core.game.world.repository.Repository
import core.net.event.GamePacketDecoder
import core.net.packet.ServerProt
import core.net.producer.GameEventProducer
import core.net.producer.HSEventProducer
import core.net.producer.LoginEventProducer
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.channels.SelectionKey
import java.nio.channels.SocketChannel
import java.util.concurrent.ExecutorService
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.locks.Lock
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/**
 * Represents a connected I/O session.
 *
 * @author Emperor
 */
open class IoSession(
    open val key: SelectionKey?,
    private val service: ExecutorService?
) {
    companion object {
        private val HANDSHAKE_PRODUCER: EventProducer = HSEventProducer()
    }

    @JvmField val gameInput = GamePacketDecoder()
    @JvmField var reconnecting = false
    @JvmField @Volatile var chatPasswordGuard: ProfanityFilter.PasswordGuard? = null
    @JvmField var initialScene: Location? = null
    @JvmField @Volatile var playerInfo: core.game.world.update.PlayerInfo? = null
    @JvmField val loginSubmitted = AtomicBoolean()
    @JvmField var associatedUsername: String? = null

    open var producer: EventProducer = HANDSHAKE_PRODUCER
    private val writingQueue = java.util.ArrayDeque<ByteBuffer>(20)
    @get:Synchronized @set:Synchronized
    open var readingQueue: ByteBuffer? = null
    open val writingLock: Lock = ReentrantLock()
    private var isaacPair: ISAACPair? = null
    open var nameHash = 0
    open var serverKey = 0L
    open var js5Encryption = 0
    private var attached: Any? = null
    @Volatile private var active = true
    open val isActive: Boolean get() = active
    @Volatile var lastTransmitVerifyId = -1
        private set
    open var lastPing = 0L
    open var clientInfo: ClientInfo? = null
    open val address = getRemoteAddress().replace("/", "").substringBefore(':')
    open val js5Queue = JS5Queue(this)

    open fun recordTransmitVerifyId(id: Int) {
        lastTransmitVerifyId = id
    }

    open fun write(context: Any?) = write(context, false)

    open fun write(context: Any?, instant: Boolean) {
        checkNotNull(context) { "Invalid writing context!" }
        if (context !is AuthResponse && producer is LoginEventProducer) return
        if (instant || producer is GameEventProducer) {
            producer.produceWriter(this, context).run()
        } else {
            service!!.execute(producer.produceWriter(this, context))
        }
    }

    open fun queue(buffer: ByteBuffer?) = enqueue(buffer!!, -1)

    open fun queueGameFrame(buffer: ByteBuffer, opcode: Int) = enqueue(buffer, opcode)

    private fun enqueue(buffer: ByteBuffer, opcode: Int) {
        writingLock.withLock {
            if (!active) return
            if (opcode >= 0) {
                if (producer !is GameEventProducer) return
                val output = isaacPair?.output ?: return
                // Validate the entire frame before consuming any ISAAC values.
                val start = buffer.position()
                if (buffer.isReadOnly || !buffer.hasRemaining()) return
                if (opcode == ServerProt.OPEN_URL && (buffer.remaining() !in 3..257 ||
                        (buffer.get(start + 1).toInt() and 0xFF) != buffer.remaining() - 2)) return

                buffer.put(start, (opcode + output.nextValue).toByte())
                // OPEN_URL also encrypts its payload, leaving the BYTE length plain.
                // Keep the frame and all its cipher values under the same lock.
                if (opcode == ServerProt.OPEN_URL) {
                    for (i in start + 2 until buffer.limit()) {
                        buffer.put(i, (buffer.get(i) + output.nextValue).toByte())
                    }
                }
            }
            writingQueue.addLast(buffer)
        }
        write()
    }

    open fun write() {
        val key = key!!
        if (!key.isValid) return disconnect()
        writingLock.withLock {
            val channel = key.channel() as SocketChannel
            try {
                while (writingQueue.isNotEmpty()) {
                    val buffer = writingQueue.first
                    channel.write(buffer)
                    if (buffer.hasRemaining()) {
                        key.interestOps(key.interestOps() or SelectionKey.OP_WRITE)
                        break
                    }
                    writingQueue.removeFirst()
                }
            } catch (e: IOException) {
                disconnect()
            }
        }
    }

    open fun disconnect() {
        try {
            if (!active) return
            active = false
            chatPasswordGuard = null
            val key = key!!
            key.cancel()
            (key.channel() as SocketChannel).socket().close()
            player?.let {
                try {
                    it.clear()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            attached = null
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    open fun getRemoteAddress(): String = try {
        (key!!.channel() as SocketChannel).remoteAddress.toString()
    } catch (e: IOException) {
        throw IllegalStateException(e)
    }

    open val player: Player?
        get() {
            if (attached == null) attached = Repository.getPlayerByName(associatedUsername)
            return attached as? Player
        }

    open fun getObject(): Any? = attached

    open fun setObject(value: Any?) {
        attached = value
    }

    open fun getIsaacPair(): ISAACPair? = isaacPair

    open fun setIsaacPair(pair: ISAACPair?) {
        isaacPair = pair
    }
}
