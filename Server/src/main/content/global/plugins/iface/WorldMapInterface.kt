package content.global.plugins.iface

import core.api.getVarbit
import core.api.getVarp
import core.api.sendIfaceSettings
import core.api.setVarbit
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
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
        private const val KEY_LIST = 62
        private const val KEY_OPTIONS_VARP = Vars.VARP_WORLDMAP_KEY_OP_463
        private const val HIDE_POSITION_VARBIT = Vars.VARBIT_WORLDMAP_HIDE_POSITION_6174
        private const val HIDE_LINKS_VARBIT = Vars.VARBIT_WORLDMAP_HIDE_LINKS_VARBIT
        private const val HIDE_LABELS_VARBIT = Vars.VARBIT_WORLDMAP_HIDE_LABELS_VARBIT
        private const val HIDE_TOOLTIPS_VARBIT = Vars.VARBIT_WORLDMAP_HIDE_TOOLTIPS_VARBIT

        // script285 creates an icon and text operation for each key option.
        private val keyOptions = mapOf(
            0  to HIDE_POSITION_VARBIT,  1 to HIDE_POSITION_VARBIT,
            3  to HIDE_LINKS_VARBIT,     4 to HIDE_LINKS_VARBIT,
            11 to HIDE_LABELS_VARBIT,   12 to HIDE_LABELS_VARBIT,
            14 to HIDE_TOOLTIPS_VARBIT, 16 to HIDE_TOOLTIPS_VARBIT,
        )

        fun enableKeyOptions(player: Player) {
            for (slot in keyOptions.keys) {
                sendIfaceSettings(player, 2, KEY_LIST, Components.WORLDMAP_755, slot, slot)
            }
            // Reapply worldmap_vartransmit_effects after opening the map.
            player.packetDispatch.sendVarp(KEY_OPTIONS_VARP, getVarp(player, KEY_OPTIONS_VARP))
        }
    }

    override fun defineInterfaceListeners() {
        onNative(Components.WORLDMAP_755) { player, _, operation, button, slot, _ ->
            if (operation != InterfaceOperation.OP1) return@onNative false
            if (button == KEY_LIST) {
                val varbit = keyOptions[slot] ?: return@onNative false
                setVarbit(player, varbit, if (getVarbit(player, varbit) == 0) 1 else 0, true)
                return@onNative true
            }
            if (slot != -1) return@onNative false
            // closebutton_click closes the map through the client CLOSE_MODAL packet.
            if (button == CLOSE_BUTTON) return@onNative true
            if (button != KEY_SORT_BUTTON && button != EXPANDED_KEY_SORT_BUTTON) return@onNative false
            val keySort = when (getVarbit(player, KEY_SORT_VARBIT)) {
                0 -> 1
                1 -> 2
                else -> 0
            }
            setVarbit(player, KEY_SORT_VARBIT, keySort, true)
            true
        }
    }
}
