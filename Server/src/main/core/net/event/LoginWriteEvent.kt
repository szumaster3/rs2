package core.net.event

import core.api.log
import core.auth.AuthResponse
import core.cache.crypto.ISAACCipher
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.net.EventProducer
import core.net.IoSession
import core.net.IoWriteEvent
import core.net.packet.IoBuffer
import core.net.packet.PacketHeader
import core.net.packet.ServerProt
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.SceneGraphContext
import core.net.producer.GameEventProducer
import core.tools.Log
import java.nio.ByteBuffer

/**
 * Handles login writing events.
 *
 * @author Emperor.
 */
class LoginWriteEvent(
    session: IoSession,
    context: Any
) : IoWriteEvent(session, context) {

    override fun write(session: IoSession, context: Any) {
        val response = context as AuthResponse
        if (response == AuthResponse.Success) {
            val player = session.player!!
            val location = Location.create(player.location)
            val firstWorld = try {
                encodeResponse(player, location, session.reconnecting, session.getIsaacPair()!!.output)
            } catch (e: IllegalArgumentException) {
                // Reject an invalid initial scene before publishing login success or consuming ISAAC.
                log(this.javaClass, Log.ERR,"Invalid initial scene: ${e.message}")
                session.disconnect()
                return
            }
            if (!session.reconnecting) session.initialScene = location
            session.queue(firstWorld)
            session.producer = GAME_PRODUCER
            // LoginManager.lswpRenderLoginDecoder starts with only the local slot active.
            val info = player.renderInfo
            info.localPlayerIndices.clear()
            info.firstAppearance = true
            info.playerPositions = IntArray(2048)
            info.playerPositions[player.index] = (location.z shl 28) or (location.x shl 14) or location.y
            info.playerPass = ByteArray(2048) { 3 }.also { it[player.index] = 0 }
            return
        }
        val buffer = ByteBuffer.allocate(500)

        buffer.put(response.id.toByte())
        if (response == AuthResponse.MovingWorld) {
            buffer.put(0)
        }

        buffer.flip()
        session.queue(buffer)
    }

    /**
     * Encodes successful login and reconnect responses.
     */
    private fun encodeResponse(player: Player, location: Location, reconnect: Boolean, cipher: ISAACCipher): ByteBuffer {
        val index = player.index
        val rights = player.details.rights.ordinal
        require(index in 1..2047)
        require(location.x in 0..16383 && location.y in 0..16383 && location.z in 0..3) {
            "Invalid scene location: $location"
        }
        val payload = if (reconnect) {
            IoBuffer(-1, PacketHeader.SHORT, ServerProt.MAX_PAYLOAD_SIZE)
        } else {
            IoBuffer(ServerProt.REBUILD_NORMAL, PacketHeader.SHORT, ServerProt.MAX_PAYLOAD_SIZE)
        }
        payload.setBitAccess()
        payload.putBits(30, (location.z shl 28) or ((location.x and 0x3fff) shl 14) or (location.y and 0x3fff))
        for (slot in 1..2047) if (slot != index) payload.putBits(18, 0)
        payload.setByteAccess()
        if (!reconnect) Encoders578.UPDATE_SCENE_GRAPH.write(SceneGraphContext(player, true, location, payload))
        val length = payload.position
        require(length in 0..ServerProt.MAX_PAYLOAD_SIZE) {
            "Scene payload requires $length bytes; client capacity is ${ServerProt.MAX_PAYLOAD_SIZE}"
        }
        val frame = IoBuffer(-1, PacketHeader.NORMAL, length + if (reconnect) 3 else 14)
        if (reconnect) {
            frame.put(AuthResponse.ReconnectSuccess.id)
        } else {
            frame.put(AuthResponse.Success.id).put(rights).put(0)
            frame.put(0).put(0).put(1).put(0)
            frame.putShort(index).put(1).put(1)
            val isaac = cipher.nextValue
            val encryptedOpcode = (payload.opcode() + isaac) and 0xFF
            frame.put(encryptedOpcode)
        }
        return frame.putShort(length).put(payload).toByteBuffer().flip()
    }

    companion object {
        private val GAME_PRODUCER: EventProducer = GameEventProducer()

    }
}
