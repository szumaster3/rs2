package content.global.plugins.iface

import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import shared.consts.Components

/**
 * Handles the welcome screen.
 */
class LoginInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onNative(Components.WELCOME_SCREEN_378, PLAY_BUTTON) { _, _, operation, _, slot, _ ->
            // The client executes if_close (CS2 1187); the close packet owns the transition.
            operation == InterfaceOperation.OP1 && slot == -1
        }
    }

    private companion object {
        const val PLAY_BUTTON = 18
    }
}
