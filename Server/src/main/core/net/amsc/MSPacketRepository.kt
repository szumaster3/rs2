package core.net.amsc

import core.game.node.entity.player.Player
import core.game.system.communication.ClanRank
import core.net.packet.IoBuffer
import core.net.packet.PacketHeader

/**
 * The Management server packet repository.
 *
 * @author Emperor
 */
object MSPacketRepository {
    @JvmStatic
    fun sendContactUpdate(username: String, contact: String, remove: Boolean, block: Boolean, rank: ClanRank?) {
        val buffer = IoBuffer(if (block) 5 else 4, PacketHeader.BYTE)
        buffer.putString(username).putString(contact)
        if (rank != null) buffer.put(2).put(rank.ordinal) else buffer.put(if (remove) 1 else 0)
        WorldCommunicator.getSession()!!.write(buffer)
    }

    @JvmStatic
    fun sendClanRename(player: Player, clanName: String) {
        val buffer = IoBuffer(7, PacketHeader.BYTE)
        buffer.putString(player.name).putString(clanName)
        WorldCommunicator.getSession()!!.write(buffer)
    }

    @JvmStatic
    fun setClanSetting(player: Player, type: Int, rank: ClanRank?) {
        if (!WorldCommunicator.isEnabled()) return
        val buffer = IoBuffer(8, PacketHeader.BYTE)
        buffer.putString(player.name).put(type)
        if (rank != null) buffer.put(rank.ordinal)
        WorldCommunicator.getSession()!!.write(buffer)
    }

    @JvmStatic
    fun sendClanKick(username: String, name: String) {
        val buffer = IoBuffer(9, PacketHeader.BYTE)
        buffer.putString(username).putString(name)
        WorldCommunicator.getSession()!!.write(buffer)
    }

    @JvmStatic
    fun sendChatSetting(player: Player, publicSetting: Int, privateSetting: Int, tradeSetting: Int) {
        val buffer = IoBuffer(13, PacketHeader.BYTE)
        buffer.putString(player.name).put(publicSetting).put(privateSetting).put(tradeSetting)
        WorldCommunicator.getSession()?.write(buffer)
            ?: player.sendMessage("Privacy settings unavailable at the moment. Please try again later.")
    }
}
