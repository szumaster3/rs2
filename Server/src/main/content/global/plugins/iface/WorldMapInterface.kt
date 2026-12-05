package content.global.plugins.iface

import core.api.getVarbit
import core.api.setVarbit
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import shared.consts.Components
import shared.consts.Vars

/**
 * Handles the world map interface.
 * @author Emperor
 */
class WorldMapInterface : InterfaceListener {

    companion object {
        private const val KEY_SORT_VARBIT = Vars.VARBIT_INTERFACE_WORLD_MAP_KEY_SORT_5367
        private const val CLOSE_BUTTON = 47
        private const val KEY_SORT_BUTTON = 57
        private const val EXPANDED_KEY_SORT_BUTTON = 67
    }

    override fun defineInterfaceListeners() {
        onNative(Components.WORLDMAP_755) { player, _, operation, button, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            // closebutton_click closes the map through the client CLOSE_MODAL packet.
            if (button == CLOSE_BUTTON) return@onNative true
            if (button != KEY_SORT_BUTTON && button != EXPANDED_KEY_SORT_BUTTON) return@onNative false
            val keySort = when (getVarbit(player, KEY_SORT_VARBIT)) {
                0 -> 1
                1 -> 2
                else -> 0
            }
            setVarbit(player, KEY_SORT_VARBIT, keySort)
            true
        }
    }
}
