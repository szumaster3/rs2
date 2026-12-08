package content.global.skill.summoning.familiar

import core.api.sendInputDialogue
import core.game.component.Component
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import shared.consts.Components

/**
 * @author Emperor (original BurdenInterfacePlugin)
 */
class BurdenBeastInterface : InterfaceListener {

    override fun defineInterfaceListeners() {
        onNative(Components.LORE_BANK_SIDE_665, 0) { player, component, operation, _, slot, itemId ->
            transfer(player, component, operation, slot, itemId, withdraw = false)
            true
        }
        onNative(Components.LORE_BANK_671, 27) { player, component, operation, _, slot, itemId ->
            transfer(player, component, operation, slot, itemId, withdraw = true)
            true
        }
        onNative(Components.LORE_BANK_671, 29) { player, _, operation, _, slot, _ ->
            if (operation == InterfaceOperation.OP1 && slot == -1) {
                (player.familiarManager.familiar as? BurdenBeast)?.withdrawAll()
            }
            true
        }
    }

    private fun transfer(player: Player, component: Component, operation: Int, slot: Int, itemId: Int, withdraw: Boolean) {
        val main = player.interfaceManager.getComponent(Components.LORE_BANK_671) ?: return
        if (main.isHidden) return
        val beast = player.familiarManager.familiar as? BurdenBeast ?: return
        val container = if (withdraw) beast.container else player.inventory
        val item = container[slot] ?: return
        if (item.id != itemId) return

        // Script 150 creates one item child per slot, with the supplied menu in OP1–OP5.
        when (operation) {
            InterfaceOperation.OP1 -> beast.transfer(item, 1, withdraw)
            InterfaceOperation.OP2 -> beast.transfer(item, 5, withdraw)
            InterfaceOperation.OP3 -> beast.transfer(item, 10, withdraw)
            InterfaceOperation.OP4 -> beast.transfer(item, container.getAmount(item), withdraw)
            InterfaceOperation.OP5 -> {
                val session = player.session
                sendInputDialogue(player, true, "Enter the amount:") { value ->
                    val amount = value as? Int ?: return@sendInputDialogue
                    if (amount <= 0 || player.session !== session || player.familiarManager.familiar !== beast ||
                        main.isHidden || player.interfaceManager.getComponent(main.id) !== main ||
                        component.isHidden || player.interfaceManager.getComponent(component.id) !== component ||
                        container[slot] !== item || item.id != itemId) return@sendInputDialogue
                    beast.transfer(item, amount, withdraw)
                }
            }
            InterfaceOperation.OP10 -> player.packetDispatch.sendMessage(item.definition.examine)
        }
    }
}
