package content.global.plugins.iface

import core.api.*
import core.game.component.Component
import core.game.container.Container
import core.game.container.ContainerEvent
import core.game.container.access.InterfaceContainer
import core.game.dialogue.InputType
import core.game.ge.GrandExchange
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation.*
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.ContainerContext
import shared.consts.Vars

class PriceCheckerInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onNative(SIDE, 0) { player, _, operation, _, slot, itemId ->
            val session = view(player) ?: return@onNative false
            val item = player.inventory.get(slot)?.takeIf { it.id == itemId } ?: return@onNative false
            if (operation == OP10) {
                sendMessage(player, item.definition.examine)
                return@onNative true
            }
            if (!item.definition.isTradeable) {
                sendMessage(player, "This item cannot be traded.")
                return@onNative true
            }
            changeQuantity(player, operation) { amount ->
                if (view(player) === session) session.add(slot, itemId, amount)
            }
        }

        onNative(MAIN, ITEMS) { player, _, operation, _, child, itemId ->
            val session = view(player) ?: return@onNative false
            // trade_pricechecker_setup creates an icon at slot * 2 and a price label at slot * 2 + 1.
            if (child !in 0 until SIZE * 2 || child % 2 != 0) return@onNative false
            val slot = child / 2
            val item = session.selection.getOrNull(slot)?.takeIf { it.id == itemId } ?: return@onNative false
            if (operation == OP10) {
                sendMessage(player, item.definition.examine)
                return@onNative true
            }
            changeQuantity(player, operation) { amount ->
                if (view(player) === session) session.remove(slot, itemId, amount)
            }
        }

        onClose(MAIN) { player, _ ->
            view(player)?.let { player.inventory.listeners.remove(it) }
            removeAttribute(player, STATE)
            if (player.interfaceManager.singleTab?.id == SIDE) closeTabInterface(player)
            true
        }
    }

    private fun changeQuantity(player: Player, operation: Int, change: (Int) -> Unit): Boolean {
        val amount = when (operation) {
            OP1 -> 1
            OP2 -> 5
            OP3 -> 10
            OP4 -> Int.MAX_VALUE
            OP5 -> {
                sendInputDialogue(player, InputType.AMOUNT, "Enter the amount:") { input ->
                    if (input is Int && input > 0) change(input)
                }
                return true
            }
            else -> return false
        }
        change(amount)
        return true
    }

    private class View(private val player: Player) : ContainerListener {
        val selection = mutableListOf<Item>()
        private val guidePrices = mutableMapOf<Int, Int>()

        fun add(slot: Int, id: Int, amount: Int) {
            val item = player.inventory.get(slot) ?: return
            if (item.id != id || !item.definition.isTradeable) return
            val index = selection.indexOfFirst { it.id == id }
            val selected = selection.getOrNull(index)?.amount ?: 0
            val next = (selected.toLong() + amount).coerceAtMost(player.inventory.getAmount(id).toLong()).toInt()
            if (next <= selected) return
            if (index < 0) selection.add(Item(id, next)) else selection[index] = Item(id, next)
            render()
        }

        fun remove(slot: Int, id: Int, amount: Int) {
            val item = selection.getOrNull(slot)?.takeIf { it.id == id } ?: return
            if (amount >= item.amount) selection.removeAt(slot) else selection[slot] = Item(id, item.amount - amount)
            render()
        }

        override fun update(container: Container?, event: ContainerEvent?) = refresh(container)

        override fun refresh(container: Container?) {
            var changed = false
            for (slot in selection.indices.reversed()) {
                val item = selection[slot]
                val available = player.inventory.getAmount(item.id)
                if (available >= item.amount) continue
                if (available == 0) selection.removeAt(slot) else selection[slot] = Item(item.id, available)
                changed = true
            }
            if (changed) render()
        }

        fun render() {
            var total = 0L
            val items = Array(SIZE) { slot ->
                val item = selection.getOrNull(slot) ?: Item()
                val price = if (slot >= selection.size) 0 else {
                    val definition = item.definition
                    val baseId = if (!definition.isUnnoted && definition.noteId >= 0) definition.noteId else item.id
                    guidePrices.getOrPut(baseId) { GrandExchange.getRecommendedPrice(baseId).coerceAtLeast(0) }
                }
                // script2185 uses varcs 700..727. The client multiplies price and quantity as ints.
                val displayPrice = if (item.amount > 0) price.coerceAtMost(Int.MAX_VALUE / item.amount) else 0
                setVarc(player, 700 + slot, displayPrice)
                total = (total + price.toLong() * item.amount).coerceAtMost(Int.MAX_VALUE.toLong())
                item
            }
            setVarc(player, Vars.VARC_PRICE_CHECKER_TOTAL_VALUE_728, total.toInt())
            PacketRepository.send(Encoders578.CONTAINER_PACKET, ContainerContext(player, MAIN, ITEMS, 90, items, SIZE, false))
        }
    }

    companion object {
        private const val MAIN = 206
        private const val ITEMS = 18
        private const val SIDE = 207
        private const val SIZE = 28
        private const val STATE = "price-checker"
        private val REMOVE_OPTIONS = IfaceSettingsBuilder().enableOptions(0..4).enableOption(9).build()

        private fun view(player: Player): View? = player.getAttribute<View?>(STATE)

        fun open(player: Player) {
            if (player.interfaceManager.open(Component(MAIN)) == null) return
            player.interfaceManager.openSingleTab(Component(SIDE))
            val view = View(player)
            player.setAttribute(STATE, view)
            player.inventory.register(view)
            InterfaceContainer.generateItems(
                player, player.inventory.toArray().toList(),
                listOf("Add-X", "Add-All", "Add-10", "Add-5", "Add-1"),
                SIDE, 0, 4, 7, 93,
            )
            for (child in 0 until SIZE * 2 step 2) {
                sendIfaceSettings(player, REMOVE_OPTIONS, ITEMS, MAIN, child, child)
            }
            // This server permits trades up to the maximum representable coin value.
            setVarc(player, Vars.VARC_PRICE_CHECKER_MAXIMUM_VALUE_729, Int.MAX_VALUE)
            view.render()
        }
    }
}
