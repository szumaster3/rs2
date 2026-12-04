package content.global.plugins.iface.bank

import core.api.sendInputDialogue
import core.game.component.Component
import core.game.dialogue.InputType
import core.game.node.entity.player.Player
import shared.consts.Components

object BankUtils {
    fun transferX(player: Player, widget: Component, slot: Int, withdraw: Boolean, after: (() -> Unit)? = null) {
        val container = if (withdraw) player.bank else player.inventory
        if (slot !in 0 until container.capacity()) return
        val item = container.get(slot) ?: return
        val itemId = item.id
        val session = player.session
        val requiresOpenBank = widget.id != Components.BANK_DEPOSIT_BOX_11
        if (player.interfaceManager.getComponent(widget.id) !== widget || widget.isHidden ||
            (requiresOpenBank && !player.bank.isOpen)) return
        sendInputDialogue(player, InputType.AMOUNT, "Enter the amount:") { value ->
            val number = value.toString().toIntOrNull() ?: return@sendInputDialogue
            if (number <= 0 || player.session !== session ||
                player.interfaceManager.getComponent(widget.id) !== widget || widget.isHidden ||
                container.get(slot) !== item || item.id != itemId ||
                (requiresOpenBank && !player.bank.isOpen)) return@sendInputDialogue

            if (withdraw) {
                player.bank.takeItem(slot, number)
            } else {
                player.bank.addItem(slot, number)
            }

            player.bank.updateLastAmountX(number)
            after?.let { it() }
        }
    }
}
