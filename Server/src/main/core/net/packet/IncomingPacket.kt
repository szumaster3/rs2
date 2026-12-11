package core.net.packet

import core.game.node.entity.player.Player

/**
 * Represents an incoming packet.
 *
 * @author Emperor
 */
fun interface IncomingPacket {
    fun decode(player: Player, opcode: Int, buffer: IoBuffer)
}
