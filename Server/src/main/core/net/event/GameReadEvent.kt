package core.net.event

import core.game.node.entity.player.Player
import core.net.IoReadEvent
import core.net.IoSession
import core.net.packet.ClientProt
import core.net.packet.IoBuffer
import core.net.packet.PacketHeader
import core.net.packet.PacketProcessor
import core.net.packet.`in`.Decoders578
import core.net.packet.`in`.Packet
import java.nio.ByteBuffer

/**
 * @author Emperor
 */
class GameReadEvent(session: IoSession, buffer: ByteBuffer) : IoReadEvent(session, buffer) {
    override fun read(session: IoSession, buffer: ByteBuffer) {
        val player = session.player
        val pair = session.getIsaacPair()
        if (player == null || pair == null) return session.disconnect()
        if (player.session !== session || !session.isActive) return
        session.gameInput.read(buffer, pair.input) packet@{ opcode, payload ->
            if (player.session !== session || !session.isActive) return@packet
            session.lastPing = System.currentTimeMillis()
            if (opcode != ClientProt.TRANSMITVAR_VERIFYID) {
                val limit = if (opcode == ClientProt.PHOTO_UPLOAD) 100 else 10
                if (player.opCounts[opcode] >= limit) {
                    if (opcode == ClientProt.PHOTO_UPLOAD)
                    return@packet
                }
                player.opCounts[opcode]++
            }
            val packet = try {
                decode(player, opcode, payload)
            } catch (e: java.nio.BufferUnderflowException) {
                return@packet
            } catch (e: IllegalArgumentException) {
                return@packet
            }
            if (packet is Packet.TransmitVerifyAck) {
                if (session.isActive && player.session === session) session.recordTransmitVerifyId(packet.id)
                return@packet
            }
            if (player.getAttribute("logging_in", false) && packet !is Packet.CloseIface &&
                packet !is Packet.TrackingDisplayUpdate) return@packet
            if (packet != null) PacketProcessor.enqueue(player, session, packet)
        }
    }

    companion object {
        @JvmStatic
        fun decode(player: Player, opcode: Int, payload: ByteBuffer): Packet? {
            val header = when (ClientProt.length(opcode)) {
                -1 -> PacketHeader.BYTE
                -2 -> PacketHeader.SHORT
                else -> PacketHeader.NORMAL
            }
            return Decoders578.decode(player, opcode, IoBuffer(opcode, header, payload))
        }
    }
}
