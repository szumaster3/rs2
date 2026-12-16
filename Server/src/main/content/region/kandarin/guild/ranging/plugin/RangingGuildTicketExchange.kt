package content.region.kandarin.guild.ranging.plugin

import core.api.hasSpaceFor
import core.api.itemDefinition
import core.api.removeItem
import core.api.sendMessage
import core.game.container.access.InterfaceContainer.generateItems
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.item.Item
import shared.consts.Components
import shared.consts.Items

/**
 * Represents the ranging guild ticket exchange.
 */
class RangingGuildTicketExchange : InterfaceListener {
    override fun defineInterfaceListeners() {
        onOpen(Components.RANGINGGUILD_TRADE_278) { player, _ ->
            val items = RangingGuildStock.values().map { it.item }
            player.generateItems(items, Components.RANGINGGUILD_TRADE_278, 16, listOf("Buy", "Value"), 3, 6)
            return@onOpen true
        }

        onNative(Components.RANGINGGUILD_TRADE_278, 16) { player, _, operation, _, slot, itemId ->
            val exchange = RangingGuildStock.itemsMap[slot]
            if (exchange == null || exchange.item.id != itemId) return@onNative true

            // Script 150 receives the menu strings in reverse wire order: Value, Buy, then Examine on OP10.
            when (operation) {
                InterfaceOperation.OP10 -> {
                    // Examine item.
                    sendMessage(player, itemDefinition(exchange.item.id).examine)
                }
                InterfaceOperation.OP1 -> {
                    // Show value.
                    sendMessage(player, exchange.value)
                }
                InterfaceOperation.OP2 -> {
                    // Exchange tickets for item.
                    val requiredTickets = exchange.tickets
                    if (!hasSpaceFor(player, exchange.item)) {
                        sendMessage(player, "You don't have enough inventory space.")
                    } else if (!removeItem(player, Item(Items.ARCHERY_TICKET_1464, requiredTickets))) {
                        sendMessage(player, "You don't have enough Archery Tickets.")
                    } else if (player.inventory.add(exchange.item)) {
                        sendMessage(player, "You have received ${exchange.item.amount} x ${itemDefinition(exchange.item.id).name}.")
                    } else {
                        player.inventory.add(Item(Items.ARCHERY_TICKET_1464, requiredTickets))
                    }
                }
            }
            true
        }
    }
}


/**
 * Ticket exchange.
 *
 * @param item      The item to be exchanged.
 * @param tickets   The number of tickets required for the exchange.
 * @param slot      The slot number of the exchange.
 * @param value     The value of the exchange.
 */
private enum class RangingGuildStock(
    val item: Item,
    val tickets: Int,
    val slot: Int,
    val value: String,
) {
    BARB_BOLT_TIPS(Item(Items.BARB_BOLTTIPS_47, 30), 140, 0, "The 30 Barb Boltips cost 140 Archery Tickets."),
    STUDDED_BODY(Item(Items.STUDDED_BODY_1133, 1), 150, 1, "The Studded Body costs 150 Archery Tickets."),
    RUNE_ARROW(Item(Items.RUNE_ARROW_892, 50), 2000, 2, "The 50 Rune Arrows cost 2,000 Archery Tickets."),
    COIF(Item(Items.COIF_1169, 1), 100, 3, "The Coif costs 100 Archery Tickets."),
    GREEN_D_HIDE(Item(Items.GREEN_DHIDE_BODY_1135, 1), 2400, 4, "The Dragonhide body costs 2,400 Archery Tickets."),
    ADAMANT_JAVELIN(Item(Items.ADAMANT_JAVELIN_829, 20), 2000, 5, "The 20 Adamant Javelins cost 2,000 Archery Tickets."),
    ;

    companion object {
        val itemsMap = HashMap<Int, RangingGuildStock>()

        init {
            for (exchange in values()) {
                itemsMap[exchange.slot] = exchange
            }
        }
    }
}
