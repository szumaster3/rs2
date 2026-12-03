package content.global.plugins.iface.bank

import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import shared.consts.Components

/**
 * Handles the bank pin interfaces.
 *
 * @author Vexia
 */
class BankPinInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onNative(Components.BANKPIN_SETTINGS_14) { player, _, operation, buttonID, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            val manager = player.bankPinManager
            when (buttonID) {
                60, 62 -> if (!manager.hasPin()) {
                    manager.toggleConfirmInterface(buttonID == 60)
                } else {
                    manager.setChangingState(1)
                    manager.openPin()
                }

                63 -> manager.toggleConfirmInterface(true)
                65 -> manager.cancelPin("The PIN has been cancelled", "and will NOT be set.", "", "You still do not have a Bank", "PIN.")

                89, 91 -> manager.handleConfirmInterface(buttonID)
                61, 64 -> manager.switchRecovery()
                else -> return@onNative false
            }
            true
        }

        onNative(Components.BANKPIN_MAIN_13) { player, _, operation, buttonID, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1 || buttonID !in 1..10) return@onNative false
            player.bankPinManager.updateTempPin(buttonID - 1)
            true
        }
    }
}
