package content.global.plugins.iface.bank

import content.global.dialogue.BankHelpDialogue
import core.api.*
import core.game.component.Component
import core.game.container.Container
import core.game.container.impl.BankContainer
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import shared.consts.Components
import shared.consts.Items
import shared.consts.Vars

/**
 * Handles the bank interface interactions.
 * @author vddCore
 * @refactor steven
 * @date 15.09.2025
 */
class BankInterface : InterfaceListener {

    companion object {
        private const val BANK_V2_HELP_BUTTON_CLOSE = 10
        private const val BANK_V2_MAIN_BUTTON_INSERT_MODE = 15
        private const val BANK_V2_MAIN_BUTTON_NOTE_MODE = 19
        private const val BANK_V2_MAIN_BUTTON_INVENTORY_DEPOSIT = 27
        private const val BANK_V2_MAIN_BUTTON_EQUIPMENT_DEPOSIT = 29
        private const val BANK_V2_MAIN_BUTTON_BOB_DEPOSIT = 31
        private const val BANK_V2_MAIN_BUTTON_SEARCH_BANK = 17
        private const val BANK_V2_MAIN_BUTTON_HELP = 38
        private const val BANK_V2_MENU_ELEMENT = 87

        private const val THRESHOLD_EXACT_QUANTITY = 100_000

    }

    /**
     * Opcodes for bank item interactions.
     */
    private enum class BankItemAction(val opcode: Int) {
        WITHDRAW_ONE(InterfaceOperation.OP1),
        WITHDRAW_FIVE(InterfaceOperation.OP2),
        WITHDRAW_TEN(InterfaceOperation.OP3),
        WITHDRAW_LAST_X(InterfaceOperation.OP4),
        WITHDRAW_X(InterfaceOperation.OP5),
        WITHDRAW_ALL(InterfaceOperation.OP6),
        WITHDRAW_ALL_BUT_ONE(InterfaceOperation.OP7),
        EXAMINE(InterfaceOperation.OP10);

        companion object {
            private val lookup = values().associateBy(BankItemAction::opcode)
            fun fromOpcode(opcode: Int): BankItemAction? = lookup[opcode]
        }
    }

    /**
     * Handles tab interactions in the bank.
     */
    private fun handleTabInteraction(player: Player, opcode: Int, clickedTabIndex: Int): Boolean {
        resetSearch(player)

        when (opcode) {
            InterfaceOperation.OP1 -> if (player.bank.getTabIndex() != (if (clickedTabIndex == 0) 10 else clickedTabIndex)) player.bank.setTabIndex(clickedTabIndex)
            InterfaceOperation.OP2 -> if (clickedTabIndex in 1..8) player.bank.collapseTab(clickedTabIndex)
        }

        return true
    }

    /**
     * Handles menu interactions (withdraw/deposit/examine).
     */
    private fun handleContainerMenu(
        player: Player,
        component: Component,
        opcode: Int,
        slot: Int,
        from: Container,
        isWithdraw: Boolean
    ): Boolean {
        val item = from.get(slot) ?: return true
        resetSearch(player)
        if (getVarbit(player, 4895) == 2 && getVarp(player, 281) < 1000 && getVarbit(player, 4931) < 30) {
            return false
        }
        when (BankItemAction.fromOpcode(opcode)) {
            BankItemAction.WITHDRAW_ONE -> transfer(player, slot, 1, isWithdraw)
            BankItemAction.WITHDRAW_FIVE -> transfer(player, slot, 5, isWithdraw)
            BankItemAction.WITHDRAW_TEN -> transfer(player, slot, 10, isWithdraw)
            BankItemAction.WITHDRAW_LAST_X -> transfer(player, slot, player.bank.lastAmountX, isWithdraw)
            BankItemAction.WITHDRAW_X -> BankUtils.transferX(player, component, slot, isWithdraw)
            BankItemAction.WITHDRAW_ALL -> transfer(player, slot, from.getAmount(item), isWithdraw)
            BankItemAction.WITHDRAW_ALL_BUT_ONE -> if (isWithdraw) transfer(player, slot, from.getAmount(item) - 1, true)
            BankItemAction.EXAMINE -> sendExamine(player, item.id, item.definition.name, item.definition.examine, from)
            null -> player.debug("Unknown container menu opcode $opcode")
        }

        return true
    }

    /**
     * Transfers an amount between bank and inventory.
     */
    private fun transfer(player: Player, slot: Int, amount: Int, isWithdraw: Boolean) {
        if (isWithdraw) player.bank.takeItem(slot, amount) else player.bank.addItem(slot, amount)
    }

    /**
     * Sends examine message for an item, shows coins if large stack.
     */
    private fun sendExamine(player: Player, id: Int, name: String, examine: String, container: Container) {
        val text = if (id == Items.COINS_995 && container.getAmount(id) >= THRESHOLD_EXACT_QUANTITY)
            "${container.getAmount(id)} x $name."
        else examine
        sendMessage(player, text)
    }

    /**
     * Resets search state and last tab.
     */
    private fun resetSearch(player: Player) {
        val lastTab = getAttribute(player, "bank:lasttab", 0)
        player.bank.setTabIndex(lastTab)
        setVarc(player, Vars.VARC_BANK_SEARCH_RESET_190, 1)
    }

    override fun defineInterfaceListeners() {

        /*
         * Handles opening main bank interface
         */

        onOpen(Components.BANK_V2_MAIN_762) { player, _ ->
            resetSearch(player)
            true
        }

        /*
         * Handles button interactions in main bank
         */

        onNative(Components.BANK_V2_MAIN_762) { player, component, opcode, buttonID, slot, itemID ->
            if (getVarbit(player, 4895) == 2 && getVarp(player, 281) < 1000 && getVarbit(player, 4931) < 30) {
                return@onNative false
            }
            if (!player.bank.isOpen) return@onNative true
            val tab = BankContainer.tabIndexForButton(buttonID)
            if (buttonID != BANK_V2_MENU_ELEMENT && tab == -1 && opcode != InterfaceOperation.OP1)
                return@onNative true
            when (buttonID) {
                BANK_V2_MAIN_BUTTON_HELP -> openDialogue(player, BankHelpDialogue())
                BANK_V2_MAIN_BUTTON_INVENTORY_DEPOSIT -> if (slot == -1) {
                    if (player.inventory.isEmpty) {
                        sendMessage(player, "You have nothing in your inventory that you can deposit.")
                    } else {
                        dumpContainer(player, player.inventory)
                    }
                }
                BANK_V2_MAIN_BUTTON_EQUIPMENT_DEPOSIT -> if (slot == -1) {
                    if (player.equipment.isEmpty) {
                        sendMessage(player, "You have no equipment that you can deposit.")
                    } else {
                        dumpContainer(player, player.equipment)
                    }
                }
                BANK_V2_MAIN_BUTTON_BOB_DEPOSIT -> if (slot == -1) dumpBeastOfBurden(player)
                BANK_V2_MAIN_BUTTON_INSERT_MODE -> player.bank.isInsertItems = !player.bank.isInsertItems
                BANK_V2_MAIN_BUTTON_NOTE_MODE -> player.bank.isNoteItems = !player.bank.isNoteItems
                BANK_V2_MAIN_BUTTON_SEARCH_BANK -> setAttribute(player, "search", true)
                BANK_V2_MENU_ELEMENT -> if (slot in 0 until player.bank.capacity() && player.bank.get(slot)?.id == itemID) {
                    handleContainerMenu(player, component, opcode, slot, player.bank, true)
                }
                else -> if (tab >= 0) handleTabInteraction(player, opcode, tab)
            }
            return@onNative true
        }

        /*
         * Handles bank help interface (close button)
         */

        onNative(Components.BANK_V2_HELP_767) { player, _, operation, buttonID, slot, _ ->
            if (buttonID == BANK_V2_HELP_BUTTON_CLOSE && operation == InterfaceOperation.OP1 && slot == -1) openBankAccount(player)
            return@onNative true
        }

        /*
         * Handles depositing items from side inventory panel
         */

        onNative(Components.BANK_V2_SIDE_763) { player, component, opcode, child, slot, itemID ->
            if (player.bank.isOpen && child == 0 && slot in 0 until player.inventory.capacity() && player.inventory.get(slot)?.id == itemID) {
                handleContainerMenu(player, component, opcode, slot, player.inventory, false)
            }
            return@onNative true
        }
    }
}
