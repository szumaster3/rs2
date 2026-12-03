package content.global.random.event.sandwich_lady

import content.data.GameAttributes
import core.api.setAttribute
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.system.timer.impl.AntiMacro
import shared.consts.Components
import shared.consts.Items

/**
 * Represents the Sandwich lady interface.
 * @author Ceikry
 */
class SandwichLadyInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onNative(Components.MACRO_SANDWICH_TRAY_297) { player, _, operation, buttonID, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            val item = refreshments[buttonID] ?: return@onNative false
            val event = AntiMacro.getEventNpc(player)
            if (event == null) {
                player.interfaceManager.close()
                return@onNative true
            }

            setAttribute(player, GameAttributes.S_LADY_ITEM_VALUE, item)
            player.interfaceManager.close()
            player.dialogueInterpreter.open(SandwichLadyDialogue(true), event)
            true
        }
    }

    companion object {
        // interface_297 and script2105 associate each button with its display model.
        private val refreshments = mapOf(
            10 to Items.BAGUETTE_6961,
            12 to Items.TRIANGLE_SANDWICH_6962,
            14 to Items.SQUARE_SANDWICH_6965,
            16 to Items.ROLL_6963,
            18 to Items.MEAT_PIE_2327,
            20 to Items.DOUGHNUT_14665,
            22 to Items.CHOCOLATE_BAR_1973,
        )

        fun randomRefreshment(): Int = refreshments.values.random()
    }
}
