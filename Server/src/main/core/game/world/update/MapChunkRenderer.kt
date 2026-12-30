package core.game.world.update

import core.game.node.entity.player.Player
import core.game.world.map.RegionChunk
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.ClearChunkContext

/**
 * Synchronizes newly visible 8x8 chunks and sends pending zone updates for
 * chunks already in the players scene.
 *
 * @author Emperor
 */
object MapChunkRenderer {
    /**
     * Sends the map chunk rendering packet.
     *
     * @param player The player.
     */
    @JvmStatic
    fun render(player: Player) {
        val v = player.viewport
        if (player.playerFlags.isUpdateSceneGraph) v.updateViewport(player)
        else v.updateViewportIfNeeded(player)
        val last = player.playerFlags.lastViewport
        val updated: MutableList<RegionChunk> = ArrayList()
        val current = v.chunks
        if (!player.playerFlags.isUpdateSceneGraph) {
            for (column in last) {
                for (previous in column.filterNotNull()) {
                    if (!containsChunk(current, previous)) {
                        PacketRepository.send(Encoders578.UPDATE_ZONE_FULL_FOLLOWS, ClearChunkContext(player, previous))
                    } else {
                        updated.add(previous)
                    }
                }
            }
        }
        for (x in current.indices) {
            val sizeY: Int = current[x].size
            for (y in 0 until sizeY) {
                val chunk = current[x][y]
                if (!updated.contains(chunk)) {
                    chunk?.synchronize(player)
                } else {
                    chunk?.update(player)
                }
                last[x][y] = current[x][y]
            }
        }
    }

    /**
     * Checks if the chunks list contains the specified region chunk.
     *
     * @param list The list to search.
     * @param c The region chunk.
     * @return `True` if so.
     */
    private fun containsChunk(list: Array<Array<RegionChunk?>>, c: RegionChunk): Boolean {
        val sizeList = list.size
        for (x in 0 until sizeList) {
            val chunkSize: Int = list[x].size
            for (y in 0 until chunkSize) {
                if (list[x][y] === c) {
                    return true
                }
            }
        }
        return false
    }
}
