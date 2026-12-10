package core.net.packet.out

import core.net.packet.IoBuffer
import core.net.packet.PacketHeader
import core.net.packet.ServerProt

/**
 * Encodes friend entries and splits initial lists at the client payload limit.
 */
internal object FriendListUpdate {
    data class Entry(val name: String, val world: Int, val rank: Int)

    private const val MAX_FRIENDS = 200

    fun encode(entries: Iterable<Entry>): List<IoBuffer> {
        val frames = ArrayList<IoBuffer>()
        var payload = newFrame()
        var count = 0
        for (entry in entries) {
            if (count == MAX_FRIENDS) break
            if (!valid(entry)) continue
            val worldName = if (entry.world > 0) "World ${entry.world}" else null
            val size = entrySize(entry, worldName)
            if (payload.position + size > ServerProt.MAX_PAYLOAD_SIZE) {
                frames.add(payload)
                payload = newFrame()
            }
            writeEntry(payload, entry, worldName)
            count++
        }
        // An empty frame completes loading when the list is empty.
        frames.add(payload)
        return frames
    }

    fun encodeEntry(entry: Entry): IoBuffer? {
        if (!valid(entry)) return null
        val worldName = if (entry.world > 0) "World ${entry.world}" else null
        return writeEntry(IoBuffer(ServerProt.UPDATE_FRIENDLIST, PacketHeader.SHORT, entrySize(entry, worldName)), entry, worldName)
    }

    private fun newFrame() = IoBuffer(ServerProt.UPDATE_FRIENDLIST, PacketHeader.SHORT, ServerProt.MAX_PAYLOAD_SIZE)

    private fun valid(entry: Entry): Boolean = entry.name.length in 1..12 && '\u0000' !in entry.name &&
        entry.world in 0..65535 && entry.rank in -1..255

    private fun entrySize(entry: Entry, worldName: String?): Int =
        2 * entry.name.length + 6 + (worldName?.let { it.length + 2 } ?: 0)

    private fun writeEntry(payload: IoBuffer, entry: Entry, worldName: String?): IoBuffer {
        payload.put(0).putString(entry.name).putString(entry.name).putShort(entry.world).put(entry.rank)
        if (worldName != null) payload.putString(worldName).put(1)
        return payload
    }
}
