package core.game.container.impl

import core.ServerConstants
import core.api.*
import core.cache.def.impl.DataMap
import core.game.component.CloseEvent
import core.game.component.Component
import core.game.container.Container
import core.game.container.ContainerEvent
import core.game.container.ContainerType
import core.game.container.SortType
import core.game.container.access.InterfaceContainer.generateItems
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.system.config.ItemConfigParser
import core.game.world.GameWorld
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.ContainerContext
import shared.consts.Components
import shared.consts.Items
import shared.consts.Vars

/**
 * Represents the bank container.
 * @author Emperor
 */
class BankContainer(private val player: Player) : Container(SIZE, ContainerType.ALWAYS_STACK, SortType.HASH) {

    private val listener = BankListener(player)

    var isOpen = false
        private set
    private var retainSidePanel = false
    var lastAmountX = 50
        private set
    var tabIndex = 10
        set(value) {
            field = if (value == 0) 10 else value
            setVarbit(player, Vars.VARBIT_BANK_SELECTED_TAB_4893, value + 1)
            setAttribute(player, "bank:lasttab", value)
        }
    val tabStartSlot = IntArray(TAB_SIZE)

    init {
        register(listener)
    }

    fun openDepositBox() {
        val component = player.interfaceManager.open(Component(DEPOSIT_BOX)) ?: return
        component.closeEvent = CloseEvent { viewer, _ ->
            viewer.interfaceManager.restoreTabs()
            true
        }
        player.interfaceManager.removeAllTabs()
        refreshDepositBoxInterface()
    }

    fun refreshDepositBoxInterface() {
        player.generateItems(DEPOSIT_BOX, 17, listOf("Deposit-X", "Deposit-All", "Deposit-10", "Deposit-5", "Deposit-1"), 7, 4, SIDE_CONTAINER_TYPE)
    }

    fun open() = openFor(player, true)

    fun open(player: Player) = openFor(player, false)

    private fun openFor(viewer: Player, ownerOpening: Boolean) {
        if (isOpen) return
        if (!viewer.bankPinManager.isUnlocked && !GameWorld.settings!!.isDevMode) {
            viewer.bankPinManager.openType(1)
            return
        }
        val component = openBankComponent(viewer) ?: return
        component.closeEvent = CloseEvent { _, _ ->
            close()
            true
        }
        if (!hasBankSidePanel(viewer)) viewer.interfaceManager.openSingleTab(Component(BANK_V2_MAIN_SIDE))
        if (ownerOpening) refresh() else refresh(listener)
        viewer.inventory.refresh()
        viewer.inventory.listeners.add(if (ownerOpening) listener else viewer.bank.listener)
        setVarp(viewer, Vars.VARP_BANK_LAST_X_AMOUNT_1249, lastAmountX)
        initializeNativeBankWidgets(viewer)
        isOpen = true
    }

    fun openHelp(): Component? {
        if (!isOpen || !player.interfaceManager.hasMainComponent(BANK_V2_MAIN)) return null
        retainSidePanel = hasBankSidePanel(player)
        try {
            val help = player.interfaceManager.openComponent(Components.BANK_V2_HELP_767)
            if (help?.id == Components.BANK_V2_HELP_767) {
                if (retainSidePanel) player.packetDispatch.sendIfaceSettings(0, 0, BANK_V2_MAIN_SIDE, 0, SIDE_DEFAULT_CAPACITY - 1)
                help.closeEvent = CloseEvent { viewer, _ ->
                    if (!retainSidePanel && hasBankSidePanel(viewer)) viewer.interfaceManager.closeSingleTab()
                    true
                }
            }
            return help
        } finally {
            retainSidePanel = false
        }
    }

    private fun openBankComponent(viewer: Player): Component? {
        retainSidePanel = viewer.interfaceManager.hasMainComponent(Components.BANK_V2_HELP_767) && hasBankSidePanel(viewer)
        try {
            return viewer.interfaceManager.openComponent(BANK_V2_MAIN)
        } finally {
            retainSidePanel = false
        }
    }

    private fun hasBankSidePanel(viewer: Player): Boolean = viewer.interfaceManager.singleTab?.id == BANK_V2_MAIN_SIDE

    private fun initializeNativeBankWidgets(viewer: Player) {
        val bankSettings = IfaceSettingsBuilder().enableOptions(0..6).enableOption(9)
            .enableSlotSwitch().setInterfaceEventsDepth(2).build()
        viewer.packetDispatch.sendIfaceSettings(bankSettings, 87, BANK_V2_MAIN, 0, SIZE - 1)
        val sideSettings = IfaceSettingsBuilder().enableOptions(0..5).enableOption(9)
            .enableSlotSwitch().setInterfaceEventsDepth(1).build()
        viewer.packetDispatch.sendIfaceSettings(sideSettings, 0, BANK_V2_MAIN_SIDE, 0, 27)
        viewer.packetDispatch.sendRunScript(1451, "")
    }

    fun close() {
        isOpen = false
        player.inventory.listeners.remove(listener)
        if (!retainSidePanel) player.interfaceManager.closeSingleTab()
        player.removeAttribute("search")
    }

    fun addItem(slot: Int, amount: Int) {
        val inventory = player.inventory
        if (slot < 0 || slot > inventory.capacity() || amount < 1) return
        val original = inventory.get(slot) ?: return
        if (!canAdd(original)) {
            sendMessage(player, "A magical force prevents you from banking this item.")
            return
        }
        // Each spicy stew has its own seasoning stored in the item charge.
        if (original.id == Items.SPICY_STEW_7479 && amount > 1) {
            var remaining = amount
            addItem(slot, 1)
            if (inventory.get(slot) === original) return
            remaining--
            for (index in 0 until inventory.capacity()) {
                if (remaining <= 0) break
                val stew = inventory.get(index) ?: continue
                if (stew.id != Items.SPICY_STEW_7479) continue
                addItem(index, 1)
                if (inventory.get(index) === stew) break
                remaining--
            }
            return
        }
        val quantity = minOf(amount, inventory.getAmount(original))
        val item = Item(original.id, quantity, original.charge)
        var deposited = if (!item.definition.isUnnoted) Item(item.definition.noteId, quantity, item.charge) else item
        if (!item.definition.isUnnoted && !deposited.definition.isUnnoted) deposited = item
        val maximum = getMaximumAdd(deposited)
        if (quantity > maximum) {
            deposited.amount = maximum
            item.amount = maximum
            if (maximum < 1) {
                sendMessage(player, "There is not enough space left in your bank.")
                return
            }
        }
        if (inventory.remove(item, slot, false)) {
            var preferredSlot = -1
            if (tabIndex != 0 && tabIndex != 10 && !contains(deposited.id, 1)) {
                preferredSlot = tabStartSlot[tabIndex] + getItemsInTab(tabIndex)
                insert(freeSlot(), preferredSlot, false)
                increaseTabStartSlots(tabIndex)
            }
            add(deposited, true, preferredSlot)
            inventory.update()
        }
    }

    fun takeItem(slot: Int, amount: Int) {
        if (slot < 0 || slot > capacity() || amount <= 0) return
        val stored = get(slot) ?: return
        val quantity = minOf(amount, stored.amount)
        val item = Item(stored.id, quantity, stored.charge)
        val noteId = item.definition.noteId
        var withdrawn = if (isNoteItems && noteId > 0) Item(noteId, quantity, item.charge) else item
        val inventory = player.inventory
        val maximum = inventory.getMaximumAdd(withdrawn)
        if (quantity > maximum) {
            item.amount = maximum
            withdrawn.amount = maximum
            if (maximum < 1) {
                sendMessage(player, "Not enough space in your inventory.")
                return
            }
        }
        if (isNoteItems && noteId < 0) {
            sendMessage(player, "This item can't be withdrawn as a note.")
            withdrawn = item
        }
        if (remove(item, slot, false)) inventory.add(withdrawn, false)
        if (get(slot) == null) {
            decreaseTabStartSlots(getTabByItemSlot(slot))
            shift()
        } else update()
        inventory.update()
    }

    fun updateLastAmountX(amount: Int) {
        lastAmountX = amount
        setVarp(player, Vars.VARP_BANK_LAST_X_AMOUNT_1249, amount)
    }

    fun getTabByItemSlot(itemSlot: Int): Int {
        var tabId = 0
        for (index in tabStartSlot.indices) if (itemSlot >= tabStartSlot[index]) tabId = index
        return tabId
    }

    fun increaseTabStartSlots(startId: Int) {
        for (index in startId + 1 until tabStartSlot.size) tabStartSlot[index]++
    }

    fun decreaseTabStartSlots(startId: Int) {
        if (startId == 10) return
        for (index in startId + 1 until tabStartSlot.size) tabStartSlot[index]--
        if (getItemsInTab(startId) == 0) collapseTab(startId)
    }

    fun sendBankSpace() = setVarc(player, Vars.VARC_BANK_USED_SLOTS_192, capacity() - freeSlots())

    fun collapseTab(tabId: Int) {
        val size = getItemsInTab(tabId)
        val moved = Array(size) { offset ->
            val slot = tabStartSlot[tabId] + offset
            get(slot).also { replace(null, slot, false) }
        }
        shift()
        for (index in tabId until tabStartSlot.lastIndex) tabStartSlot[index] = tabStartSlot[index + 1] - size
        tabStartSlot[10] -= size
        for (item in moved) replace(item, freeSlot(), false)
        refresh()
    }

    fun moveToTab(fromSlot: Int, destinationTab: Int, destinationSlot: Int) {
        if (!isOpen || fromSlot !in 0 until capacity() || get(fromSlot) == null) return
        if (destinationTab !in 1..8 && destinationTab != 10) return
        val sourceTab = getTabByItemSlot(fromSlot)
        if (sourceTab !in 1..8 && sourceTab != 10 || sourceTab == destinationTab) return
        var last = capacity() - 1
        while (last >= 0 && get(last) == null) last--
        for (index in 0..last) if (get(index) == null) return
        for (index in 1 until tabStartSlot.size) {
            if (tabStartSlot[index] < tabStartSlot[index - 1] || tabStartSlot[index] > last + 1) return
        }
        val start = tabStartSlot[destinationTab]
        val end = if (destinationTab == 10) last + 1 else tabStartSlot[destinationTab + 1]
        val boundary = if (destinationSlot < 0) end else destinationSlot
        if (boundary !in start..end) return
        val target = if (boundary > fromSlot) boundary - 1 else boundary
        if (target !in 0..last) return
        insert(fromSlot, target, false)
        increaseTabStartSlots(destinationTab)
        decreaseTabStartSlots(sourceTab)
        setTabConfigurations()
        refresh()
    }

    fun setTabConfigurations() {
        for (index in 0 until 8) setVarbit(player, 4885 + index, getItemsInTab(index + 1))
    }

    fun getItemsInTab(tabId: Int): Int = tabStartSlot[tabId + 1] - tabStartSlot[tabId]

    fun canAdd(item: Item): Boolean = item.definition.getConfiguration(ItemConfigParser.BANKABLE, true)

    var isNoteItems: Boolean
        get() = getVarp(player, Vars.VARP_IFACE_BANK_NOTE_MODE_115) == 1
        set(value) = setVarp(player, Vars.VARP_IFACE_BANK_NOTE_MODE_115, if (value) 1 else 0, true)

    var isInsertItems: Boolean
        get() = getVarp(player, Vars.VARP_IFACE_BANK_INSERT_MODE_304) == 1
        set(value) = setVarp(player, Vars.VARP_IFACE_BANK_INSERT_MODE_304, if (value) 1 else 0, true)

    private class BankListener(private val player: Player) : ContainerListener {

        override fun update(container: Container?, event: ContainerEvent?) {
            val change = requireNotNull(event)
            if (change.isClear) {
                refresh(container)
                return
            }
            val bank = container is BankContainer
            PacketRepository.send(Encoders578.CONTAINER_PACKET, ContainerContext(
                player, if (bank) BANK_V2_MAIN else BANK_V2_MAIN_SIDE, BANK_CHILD_ID,
                if (bank) MAIN_CONTAINER_TYPE else SIDE_CONTAINER_TYPE, change.items, false, *change.slots
            ))
            if (bank) updateBankState()
        }

        override fun refresh(container: Container?) {
            val c = requireNotNull(container)
            val bank = c is BankContainer
            PacketRepository.send(Encoders578.CONTAINER_PACKET, ContainerContext(
                player, if (bank) BANK_V2_MAIN else BANK_V2_MAIN_SIDE, BANK_CHILD_ID,
                if (bank) MAIN_CONTAINER_TYPE else SIDE_CONTAINER_TYPE, c.toArray(),
                if (bank) c.capacity() else SIDE_DEFAULT_CAPACITY, false
            ))
            if (bank) updateBankState()
        }

        private fun updateBankState() {
            player.bank.setTabConfigurations()
            player.bank.sendBankSpace()
        }
    }

    companion object {
        const val DEPOSIT_BOX       = Components.BANK_DEPOSIT_BOX_11
        const val BANK_V2_MAIN      = Components.BANK_V2_MAIN_762
        const val BANK_V2_MAIN_SIDE = Components.BANK_V2_SIDE_763

        val SIZE                                = ServerConstants.BANK_SIZE
        const val TAB_SIZE                      = 11
        private const val TAB_HEADER_ENUM       = 1613
        private const val BANK_CHILD_ID         = 64000
        private const val MAIN_CONTAINER_TYPE   = 95
        private const val SIDE_CONTAINER_TYPE   = 93
        private const val SIDE_DEFAULT_CAPACITY = 28

        @JvmStatic
        fun tabIndexForButton(button: Int): Int {
            if (button !in 0..0xFFFF) return -1
            val tab = DataMap.get(TAB_HEADER_ENUM).getInt((BANK_V2_MAIN shl 16) or button)
            return if (tab in 1..TAB_SIZE - 2) tab - 1 else -1
        }

        @JvmStatic
        fun getArrayIndex(tabId: Int): Int {
            if (tabId == 41 || tabId == 74) return 10
            for (index in 1 until 10) if (tabId == 41 - index * 2) return index
            return -1
        }
    }
}
