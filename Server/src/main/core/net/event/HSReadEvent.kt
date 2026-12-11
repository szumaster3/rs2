package core.net.event

import core.ServerConstants
import core.api.log
import core.net.IoReadEvent
import core.net.IoSession
import core.net.lobby.WorldList
import core.net.packet.`in`.Login
import core.net.registry.AccountRegister
import core.tools.Log
import core.tools.RandomFunction
import java.nio.ByteBuffer

/**
 * Handles handshake read events.
 *
 * @author Emperor
 */
class HSReadEvent(session: IoSession, buffer: ByteBuffer) : IoReadEvent(session, buffer) {
    override fun read(session: IoSession, buffer: ByteBuffer) {
        if (!buffer.hasRemaining()) return
        val opcode = buffer.get().toInt() and 0xFF
        when (opcode) {
            14 -> { // LOGIN
                if (!buffer.hasRemaining()) return queueBuffer(opcode)
                session.nameHash = buffer.get().toInt() and 0xFF
                session.serverKey = RandomFunction.RANDOM.nextLong()
                session.write(true)
            }
            15 -> { // JS5
                if (buffer.remaining() < Int.SIZE_BYTES) return queueBuffer(opcode)
                if (buffer.int != ServerConstants.REVISION) {
                    session.queue(ByteBuffer.wrap(byteArrayOf(6)))
                    return session.disconnect()
                }
                session.write(false)
            }
            20, 21, 22 -> {
                val required = when (opcode) {
                    20 -> 6 // REGISTER_STEP1
                    21 -> 8 // VALIDATE_USERNAME
                    else -> { // REGISTER_STEP2
                        if (buffer.remaining() < 2) return queueBuffer(opcode)
                        (buffer.getShort(buffer.position()).toInt() and 0xFFFF) + 2
                    }
                }
                if (buffer.remaining() < required) return queueBuffer(opcode)
                AccountRegister.read(session, opcode, buffer)
            }
            23 -> { // GET_WORLDLIST
                if (buffer.remaining() < Int.SIZE_BYTES) return queueBuffer(opcode)
                WorldList.sendUpdate(session, buffer.int)
            }
            24 -> { // AUTO_WORLD_SELECT
                if (!buffer.hasRemaining()) return queueBuffer(opcode)
                val length = buffer.get(buffer.position()).toInt() and 0xFF
                if (buffer.remaining() < length + 1) return queueBuffer(opcode)
                buffer.get()
                Login.readAutoWorld(session, buffer.slice().limit(length))
            }
            else -> {
                log(javaClass, Log.FINE, "Unknown handshake opcode: $opcode")
                session.disconnect()
            }
        }
    }
}
