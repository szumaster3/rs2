package core.game.node.entity.player.link.warning

import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import shared.consts.Components

class WarningListener : InterfaceListener {
    override fun defineInterfaceListeners() {
        onNative(Components.WILDERNESS_WARNING_382) { player, _, operation, buttonId, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            WarningManager.handleWildernessButton(player, buttonId)
        }
        onClose(Components.WILDERNESS_WARNING_382) { player, _ ->
            WarningManager.cancelWildernessWarning(player)
            true
        }
        WarningType.values.forEach { warning ->
            if (warning.component != -1 && warning != WarningType.WILDERNESS_DITCH) {
                on(warning.component) { player, _, _, buttonId, _, _ ->
                    WarningManager.handleButton(player, warning, buttonId)
                    return@on true
                }
            }
        }
    }
}