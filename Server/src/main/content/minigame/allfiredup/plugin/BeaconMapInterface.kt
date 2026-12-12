package content.minigame.allfiredup.plugin

import core.game.interaction.InterfaceListener
import shared.consts.Components

class BeaconMapInterface : InterfaceListener {
    companion object {
        const val BEACON_MAP_575 = Components.FIREDUP_BEACON_MAP_575
        const val BEACON_MAP_LOCATION_VARBIT = 5145
        const val BEACON_MAP_VARP = 1283
    }

    override fun defineInterfaceListeners() {
        on(BEACON_MAP_575) { _, _, _, _, _, _ ->
            return@on true
        }
    }
}
