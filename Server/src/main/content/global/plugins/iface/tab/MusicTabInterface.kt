package content.global.plugins.iface.tab

import core.api.getVarbit
import core.api.sendMessage
import core.cache.def.impl.DataMap
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.link.music.MusicEntry
import shared.consts.Components

/**
 * Handles the interface tab buttons.
 * @author Emperor
 */
class MusicTabInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onNative(Components.MUSIC_V3_187, 11) { player, _, operation, _, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            if (getVarbit(player, 4393) == 1 || getVarbit(player, 542) == 1) return@onNative true
            player.musicPlayer.toggleLooping()
            true
        }

        onNative(Components.MUSIC_V3_187, 1) { player, _, operation, _, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot !in 0..767) return@onNative false

            val trackId = DataMap.get(1351).dataStore[slot] as? Int ?: return@onNative false
            if (trackId == 147 || DataMap.get(1350).getInt(slot) == 1) return@onNative false
            val entry = MusicEntry.forId(trackId) ?: return@onNative false
            if (entry.index != slot) return@onNative false

            if (player.musicPlayer.hasUnlockedIndex(slot)) {
                player.musicPlayer.play(entry)
            } else if (player.isAdmin) {
                player.musicPlayer.unlock(trackId)
            } else {
                sendMessage(player, "You have not unlocked this piece of music yet!")
            }
            true
        }
    }
}
