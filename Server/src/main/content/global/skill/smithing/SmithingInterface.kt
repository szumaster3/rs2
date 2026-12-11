package content.global.skill.smithing

import content.global.skill.smithing.bar.BarType
import content.global.skill.smithing.bar.BarItemProduct
import core.api.*
import core.game.interaction.InterfaceListener
import core.game.node.item.Item
import shared.consts.Components

/**
 * @author 'Vexia
 */
class SmithingInterface : InterfaceListener {

    override fun defineInterfaceListeners() {
        onNative(Components.SMITHING_NEW_300) { player, component, operation, buttonID, slot, _ ->
            if (operation != 0 || slot != -1 || player.interfaceManager.opened !== component) return@onNative false
            val barType = getAttribute<BarType?>(player, "smith-type", null) ?: return@onNative false

            val item = BarItemProduct.getItemId(buttonID, barType)
            val bar = BarItemProduct.forId(item) ?: return@onNative true

            val amount = SmithingType.forButton(player, bar, buttonID, bar.barType.barType)

            setAttribute(player, "smith-bar", bar)
            setAttribute(player, "smith-item", bar)

            if (amount == -1) {
                sendInputDialogue(player, true, "Enter the amount:") { value: Any ->
                    SmithingTask(player, Item(item, value as Int), bar, value).start()
                }
                return@onNative true
            }

            SmithingTask(player, Item(item, amount), bar, amount).start()
            return@onNative true
        }
    }

}