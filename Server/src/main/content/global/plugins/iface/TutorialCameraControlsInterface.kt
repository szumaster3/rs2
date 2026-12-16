package content.global.plugins.iface

import core.api.closeInterface
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import shared.consts.Components

/**
 * Handles the tutorial camera controls interface.
 */
class TutorialCameraControlsInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onNative(Components.TUTORIAL3_CAMERACONTROLS_897, 0) { player, component, operation, _, slot, _ ->
            if (slot != -1 || operation !in InterfaceOperation.OP1..InterfaceOperation.OP4) return@onNative false
            if (!player.interfaceManager.hasMainComponent(component.id)) return@onNative false
            closeInterface(player)
            return@onNative true
        }
    }
}
