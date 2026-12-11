package core.net.event

import core.cache.crypto.ISAACCipher
import core.net.packet.ClientProt
import java.nio.ByteBuffer
import java.util.function.BiConsumer

/**
 * Incremental client-to-server framing. Each session owns one reader.
 */
class GamePacketDecoder {
    private var opcode = -1
    private var payload: ByteBuffer? = null

    fun read(input: ByteBuffer, cipher: ISAACCipher, consumer: BiConsumer<Int, ByteBuffer>) {
        while (input.hasRemaining()) {
            if (opcode == -1) {
                opcode = (input.get() - cipher.nextValue) and 255
                require(opcode < ClientProt.COUNT) { "Unknown client opcode $opcode" }
            }
            val frame = payload ?: run {
                var length = ClientProt.length(opcode)
                if (length == -1) {
                    if (!input.hasRemaining()) return
                    length = input.get().toInt() and 255
                }
                ByteBuffer.allocate(length).also { payload = it }
            }
            val limit = input.limit()
            input.limit(input.position() + minOf(input.remaining(), frame.remaining()))
            frame.put(input)
            input.limit(limit)
            if (frame.hasRemaining()) return
            val id = opcode
            frame.flip()
            opcode = -1
            payload = null
            consumer.accept(id, frame)
        }
    }
}
