package content.region.misthalin.varrock.museum.plugin

import core.api.getVarp
import core.game.interaction.InterfaceListener
import shared.consts.Components

class KudosInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        /*
         * Handles updates of kudos at Varrock museum.
         */

        onOpen(Components.VM_KUDOS_532) { player, _ ->
            player.packetDispatch.sendVarp(KUDOS_VARP, getVarp(player, KUDOS_VARP))
            return@onOpen true
        }
    }

    private companion object {
        const val KUDOS_VARP = 1010
    }
}
