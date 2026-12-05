package content.global.skill.crafting

import core.api.sendInputDialogue
import core.game.dialogue.InputType
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import shared.consts.Components

class TanningPlugin : InterfaceListener {

    override fun defineInterfaceListeners() {
        onNative(Components.TANNER_324) { player, component, operation, button, slot, _ ->
            if (slot != -1) return@onNative false
            val type = CraftingDefinition.Tan.forId(button) ?: return@onNative false

            if (operation == InterfaceOperation.OP4) {
                val session = player.session
                sendInputDialogue(player, InputType.AMOUNT, "Enter the amount:") { value ->
                    val amount = value as? Int ?: return@sendInputDialogue
                    if (amount <= 0 || player.session !== session || component.isHidden ||
                        player.interfaceManager.getComponent(Components.TANNER_324) !== component) return@sendInputDialogue
                    CraftingDefinition.Tan.tan(player, amount, type)
                }
                return@onNative true
            }

            val amount = when (operation) {
                InterfaceOperation.OP1 -> 1
                InterfaceOperation.OP2 -> 5
                InterfaceOperation.OP3 -> 10
                InterfaceOperation.OP5 -> player.inventory.getAmount(type.item)
                else -> return@onNative false
            }
            if (amount > 0) CraftingDefinition.Tan.tan(player, amount, type)
            true
        }
    }
}
