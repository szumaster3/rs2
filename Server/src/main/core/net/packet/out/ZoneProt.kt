package core.net.packet.out

import core.net.packet.IoBuffer
import core.net.packet.PacketHeader
import core.net.packet.ServerProt
import java.nio.ByteBuffer

enum class ZoneProt(private val enclosedId: Int, private val opcode: Int) {
    LOC_ADD_CHANGE(0, ServerProt.LOC_ADD_CHANGE),
    MAP_PROJANIM(1, ServerProt.MAP_PROJANIM),
    OBJ_ADD(2, ServerProt.OBJ_ADD),
    TEXT_COORD(3, ServerProt.TEXT_COORD),
    LOC_PREFETCH(4, ServerProt.LOC_PREFETCH),
    LOC_DEL(5, ServerProt.LOC_DEL),
    MAP_PROJANIM_HALFSQ(6, ServerProt.MAP_PROJANIM_HALFSQ),
    LOC_ANIM(7, ServerProt.LOC_ANIM),
    MAP_ANIM(8, ServerProt.MAP_ANIM),
    MAP_PROJANIM_SPECIFIC(9, ServerProt.MAP_PROJANIM_SPECIFIC),
    SOUND_AREA(10, ServerProt.SOUND_AREA),
    OBJ_DEL(11, ServerProt.OBJ_DEL),
    OBJ_COUNT(12, ServerProt.OBJ_COUNT),
    OBJ_REVEAL(13, ServerProt.OBJ_REVEAL),
    LOC_MERGE(14, ServerProt.LOC_MERGE);

    fun start(enclosed: IoBuffer?): IoBuffer =
        enclosed?.put(enclosedId) ?: IoBuffer(opcode, if (this == TEXT_COORD) PacketHeader.BYTE else PacketHeader.NORMAL)

    companion object {
        @JvmStatic
        fun enclosed(x: Int, z: Int, plane: Int): IoBuffer =
            IoBuffer(ServerProt.UPDATE_ZONE_PARTIAL_ENCLOSED, PacketHeader.SHORT,
                ByteBuffer.allocate(ServerProt.MAX_PAYLOAD_SIZE)).putS(x).put(plane).putC(z)

        @JvmStatic
        fun reveal(enclosed: IoBuffer?, item: Int, count: Int, tile: Int, receiver: Int): IoBuffer =
            OBJ_REVEAL.start(enclosed).putLEShort(groundItemCount(count)).putLEShortA(receiver).putS(tile).putLEShortA(item)

        @JvmStatic
        fun groundItemCount(count: Int): Int = count.coerceIn(0, 0xFFFF)
    }
}
