package core.net.packet

import core.api.log
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext
import core.tools.Log

/**
 * @author Emperor
 */
object PacketRepository {
    @JvmStatic
    fun send(encoder: Encoders578, context: PacketContext) {
        val player = context.player
        if (player.session?.isActive != true || player.isArtificial) {
            return
        }

        try {
            if (context is PacketContext.InterfaceContext &&
                (encoder == Encoders578.IF_OPENSUB || encoder == Encoders578.IF_CLOSESUB)) {
                if (encoder == Encoders578.IF_OPENSUB)
                    player.interfaceManager.addSubInterface(context.windowId, context.componentId, context.interfaceId, context.isWalkable)
                else
                    player.interfaceManager.removeSubInterface(context.windowId, context.componentId)
            }
            if (encoder == Encoders578.IF_MOVESUB && context is PacketContext.MoveInterfaceContext) {
                if (context.source == context.destination) return
                player.interfaceManager.moveSubInterface(context.source, context.destination)
            }
            if (context is PacketContext.AccessMaskContext &&
                (encoder == Encoders578.SET_INTERFACE_SETTINGS || encoder == Encoders578.WIDGETSTRUCT_SETTING)) {
                val isParam = encoder == Encoders578.WIDGETSTRUCT_SETTING
                // Preserve queue order with IF_OPENSUB / IF_CLOSESUB / IF_MOVESUB.
                // WIDGETSTRUCT_SETTING reads an unsigned param (no 65535 -> -1 conversion).
                player.interfaceManager.setActiveProperties(
                    (context.interfaceId shl 16) or context.childId, context.offset, context.length, context.id, isParam)
            }
            PacketWriteQueue.handle(encoder, context)
        } catch (e: Exception) {
            log(PacketRepository::class.java, Log.ERR, "Error writing packet ${encoder.name}: ${e.stackTraceToString()}")
        }
    }
}
