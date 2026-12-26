package core.game.shops

import core.ServerConstants
import core.api.*
import core.cache.def.impl.DataMap
import core.game.component.Component
import core.game.container.Container
import core.game.container.ContainerEvent
import core.game.container.ContainerType
import core.game.event.ItemShopPurchaseEvent
import core.game.event.ItemShopSellEvent
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.shops.Shops.Companion.logShop
import core.game.system.config.ItemConfigParser
import core.game.world.GameWorld
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.ContainerContext
import core.tools.colorize
import shared.consts.Components
import shared.consts.Items
import shared.consts.Vars
import java.lang.Integer.max
import java.lang.Integer.min
import core.tools.tick
import kotlin.math.roundToInt

/**
 * Represents a single item in a shop.
 */
data class ShopItem(var itemId: Int, var amount: Int, val restockRate: Int = 100)

internal data class ShopSelection(val main: Boolean, val slot: Int, val itemId: Int, val sample: Boolean = false)

/**
 * A listener for shop container updates, used to send interface updates to the player.
 */
internal class ShopListener(
    private val player: Player,
    private val shop: Shop,
    private val mainStock: Container,
    private val component: Component,
) : ContainerListener {
    private val session = player.session
    private val restrictedStockSlots = mutableSetOf<Int>()
    private var sampleAmounts: List<Int>? = null

    private fun isActive(): Boolean = player.session === session &&
        getAttribute<ShopListener?>(player, "shop-listener", null) === this &&
        player.interfaceManager.getComponent(Components.SHOP_TEMPLATE_620) === component

    fun refreshSamples() {
        if (!isActive()) {
            detach()
            return
        }
        val amounts = shop.sampleAmounts(player)
        if (sampleAmounts == amounts) return
        sampleAmounts = amounts
        shop.sendSamples(player, amounts)
    }

    override fun update(c: Container?, event: ContainerEvent?) {
        refresh(c)
    }

    override fun refresh(c: Container?) {
        if (!isActive()) return
        shop.refreshStock(player, mainStock, this)
    }

    fun updateStockMasks(items: Array<Item?>) {
        for ((slot, item) in items.withIndex()) {
            val restricted = item != null && !Shop.allowsBulkStockPurchase(item)
            val changed = if (restricted) restrictedStockSlots.add(slot) else restrictedStockSlots.remove(slot)
            if (!changed) continue
            val child = slot * Shop.CHILDREN_PER_TILE
            player.packetDispatch.sendIfaceSettings(
                if (restricted) Shop.SINGLE_PURCHASE_MASK else Shop.STOCK_PURCHASE_MASK,
                Shop.STOCK_LAYER, Components.SHOP_TEMPLATE_620, child, child,
            )
        }
    }

    fun detach() {
        Shops.sampleListeners.remove(this)
        mainStock.listeners.remove(this)
        if (shop.general) shop.playerStock.listeners.remove(this)
    }
}

/**
 * Represents a player-accessible shop with configurable stock, currency, and settings.
 */
class Shop(val title: String, val stock: Array<ShopItem>, val general: Boolean = false, val currency: Int = Items.COINS_995, val highAlch: Boolean = false, val forceShared: Boolean = false,
           private val samples: Array<ShopItem> = emptyArray(), private val shopId: Int = -1) {

    /**
     * Map of player UID or global key to stock containers.
     */
    val stockInstances = HashMap<Int, Container>()

    /**
     * Container for general (player-sellable) stock.
     */
    val playerStock = if (general) generalPlayerStock else Container(BASE_STOCK_CAPACITY, ContainerType.SHOP)

    /**
     * Map of players or global key to a flag indicating whether the shop should be restocked.
     */
    val needsUpdate = HashMap<Int, Boolean>()

    /**
     * Map of item ids to their restocking rates.
     */
    val restockRates = HashMap<Int, Int>()

    init {
        if (!getServerConfig().getBoolean(Shops.personalizedShops, false) || forceShared) {
            stockInstances[ServerConstants.SERVER_NAME.hashCode()] = generateStockContainer()
        }
    }

    /**
     * Opens the shop interface for the given player.
     */
    fun openFor(player: Player) {
        val component = player.interfaceManager.open(Component(Components.SHOP_TEMPLATE_620)) ?: return
        val mainStock = getContainer(player)
        val listener = ShopListener(player, this, mainStock, component)
        sendString(player, title, Components.SHOP_TEMPLATE_620, 20)
        sendInterfaceConfig(player, Components.SHOP_TEMPLATE_620, 19, !general)
        setAttribute(player, "shop", this)
        setAttribute(player, "shop-cont", mainStock)
        setAttribute(player, "shop-listener", listener)
        mainStock.listeners.add(listener)
        if (general) playerStock.listeners.add(listener)

        openInventoryPanel(player)
        if (displayStockSlots > 0) {
            player.packetDispatch.sendIfaceSettings(STOCK_PURCHASE_MASK, STOCK_LAYER, Components.SHOP_TEMPLATE_620, 0,
                (displayStockSlots - 1) * CHILDREN_PER_TILE)
        }
        setVarp(player, SHOP_CURRENCY_VARP, currency)
        if (samples.isNotEmpty()) {
            Shops.sampleListeners.add(listener)
            listener.refreshSamples()
            player.packetDispatch.sendIfaceSettings(SAMPLE_MASK, SAMPLE_LAYER, Components.SHOP_TEMPLATE_620, 0,
                (samples.size - 1) * SAMPLE_CHILDREN_PER_TILE)
        }
        setVarp(player, SAMPLE_STOCK_VARP, if (samples.isEmpty()) -1 else SAMPLE_STOCK_VIEW_INV)
        refreshStock(player, mainStock, listener, initialize = true)
        // IF3 620:25 runs CS2 2716 when varp 118 is applied by the client.
        setVarp(player, MAIN_STOCK_VARP, stockViewInv)
        logShop("Opening shop [Title: $title, Player: ${player.username}]")
    }

    /**
     * Free samples replenish independently of paid stock
     * and are saved per character and shop.
     */
    private fun sampleKey(item: ShopItem): String = "shop-sample:$shopId:${item.itemId}"

    private fun sampleAmount(player: Player, item: ShopItem, now: Long): Int {
        val interval = item.restockRate.toLong() * tick
        val fullAt = getAttribute(player, sampleKey(item), 0L)
        val remaining = (fullAt - now).coerceIn(0L, interval * item.amount)
        val missing = (remaining + interval - 1) / interval
        return item.amount - missing.toInt()
    }

    internal fun sampleAmounts(player: Player): List<Int> {
        val now = System.currentTimeMillis()
        return samples.map { sampleAmount(player, it, now) }
    }

    internal fun sendSamples(player: Player, amounts: List<Int>) {
        val items = Array(samples.size) { slot -> Item(samples[slot].itemId, amounts[slot]) }
        PacketRepository.send(Encoders578.CONTAINER_PACKET,
            ContainerContext(player, -1, -1, SAMPLE_STOCK_VIEW_INV, items, false))
        if (getAttribute<ShopSelection?>(player, "shop-selection", null)?.sample == true &&
            player.interfaceManager.getComponent(ITEM_INFO_INTERFACE) != null) refreshItemInfo(player)
    }

    internal fun sampleSelection(childSlot: Int): ShopSelection? {
        if (childSlot < 0 || childSlot % SAMPLE_CHILDREN_PER_TILE != 0) return null
        val slot = childSlot / SAMPLE_CHILDREN_PER_TILE
        val sample = samples.getOrNull(slot) ?: return null
        return ShopSelection(true, slot, sample.itemId, sample = true)
    }

    internal fun takeSample(player: Player, selection: ShopSelection, amount: Int) {
        if (!selection.sample || amount !in 1..50 || getAttribute<Shop?>(player, "shop", null) !== this ||
            player.interfaceManager.getComponent(Components.SHOP_TEMPLATE_620) == null) return
        val sample = samples.getOrNull(selection.slot)?.takeIf { it.itemId == selection.itemId } ?: return
        val now = System.currentTimeMillis()
        val available = sampleAmount(player, sample, now)
        if (available == 0) {
            sendMessage(player, "There is no stock of that item at the moment.")
            return
        }
        val item = Item(sample.itemId, minOf(amount, available))
        item.amount = minOf(item.amount, player.inventory.getMaximumAdd(item))
        if (item.amount <= 0) {
            sendMessage(player, "You don't have enough inventory space.")
            return
        }
        if (!player.inventory.add(item)) return
        val interval = sample.restockRate.toLong() * tick
        val key = sampleKey(sample)
        val fullAt = getAttribute(player, key, 0L).coerceIn(now, now + interval * sample.amount)
        setAttribute(player, "/save:$key", fullAt + interval * item.amount)
        getAttribute<ShopListener?>(player, "shop-listener", null)?.refreshSamples()
    }

    internal fun refreshStock(player: Player, mainStock: Container, listener: ShopListener, initialize: Boolean = false) {
        val items = arrayOfNulls<Item>(displayStockSlots)
        for (slot in 0 until mainStockSlots) items[slot] = mainStock[slot]
        if (general) {
            for (slot in 0 until playerStock.capacity()) items[mainStockSlots + slot] = playerStock[slot]
        }
        if (initialize) {
            // CS2 2721 reads baseline stock counts from these 40 client variables.
            for (slot in 0 until BASE_STOCK_CAPACITY) {
                setVarc(player, FIRST_BASE_STOCK_VARC + slot, stock.getOrNull(slot)?.amount?.coerceAtLeast(0) ?: 0)
            }
        }
        for (slot in items.indices) {
            val item = items[slot] ?: continue
            if (item.amount < 0) items[slot] = Item(item.id, 0)
        }
        listener.updateStockMasks(items)
        PacketRepository.send(Encoders578.CONTAINER_PACKET, ContainerContext(player, -1, -1, stockViewInv, items, false))
        if (player.interfaceManager.getComponent(ITEM_INFO_INTERFACE) != null) refreshItemInfo(player)
    }

    private fun openInventoryPanel(player: Player) {
        val group = Components.SHOP_TEMPLATE_SIDE_621
        player.interfaceManager.openSingleTab(Component(group))
        val settings = IfaceSettingsBuilder().enableOptions(InterfaceOperation.OP1..InterfaceOperation.OP5)
            .enableOption(InterfaceOperation.OP10).build()
        player.packetDispatch.sendIfaceSettings(settings, 0, group, 0, player.inventory.capacity() - 1)
        player.inventory.refresh()
        player.packetDispatch.sendRunScript(
            150, "IviiiIsssssssss",
            "", "", "", "", "Sell X", "Sell 10", "Sell 5", "Sell 1", "Value",
            -1, 0, 7, 4, 93, group shl 16,
        )
    }

    internal fun showItemInfo(player: Player, selection: ShopSelection) {
        setAttribute(player, "shop-selection", selection)
        if (player.interfaceManager.getComponent(ITEM_INFO_INTERFACE) == null) {
            player.interfaceManager.closeSingleTab()
            player.interfaceManager.openSingleTab(Component(ITEM_INFO_INTERFACE))
        }
        refreshItemInfo(player, announcePrice = true)
    }

    internal fun closeItemInfo(player: Player) {
        removeAttribute(player, "shop-selection")
        player.interfaceManager.closeSingleTab()
        openInventoryPanel(player)
    }

    private fun refreshItemInfo(player: Player, announcePrice: Boolean = false) {
        val selection = getAttribute<ShopSelection?>(player, "shop-selection", null) ?: return
        val item = getSelectedItem(player, selection)
        if (item == null) {
            closeItemInfo(player)
            return
        }
        val price = if (selection.sample) Item(currency, 0) else getBuyPrice(player, selection.slot, selection.main)
        // objreq_draw 916 uses these varcs for the item, currency and server price.
        setVarc(player, Vars.VARC_SHOP_INFO_ITEM_741, item.id)
        setVarc(player, Vars.VARC_SHOP_INFO_CURRENCY_ITEM_743, if (price.amount >= 0) price.id else -1)
        // objreq_buy_pane uses -1 for a free sample and 0 for no available stock.
        val displayPrice = when {
            item.amount <= 0 && price.amount >= 0 -> 0
            selection.sample -> -1
            else -> price.amount
        }
        setVarc(player, Vars.VARC_SHOP_INFO_PRICE_744, displayPrice)
        sendItemInfoText(player, item)
        if (announcePrice && !selection.sample && price.amount >= 0) {
            val stockLabel = if (selection.main) "main stock" else "player stock"
            // https://youtu.be/NTTKgeBTek0?si=z3xNQxnj6KZXmPkz&t=232
            sendMessage(player, "${item.name}: Best price ($stockLabel) is ${price.amount} ${price.name.lowercase()}.")
        }
        player.packetDispatch.sendRunScript(916, "")
    }

    private fun sendItemInfoText(player: Player, item: Item) {
        val definition = item.definition
        val slot = equipSlot(item.id)
        val requirements = buildString {
            if (slot == null) return@buildString
            val levels = Skills.SKILL_NAME.indices.filter { definition.getRequirement(it) > 0 }
            val slotText = DataMap.get(if (levels.isEmpty()) WORN_SLOT_ENUM else REQUIRED_WORN_SLOT_ENUM)
                .getString(slot.ordinal)
            if (slotText.isNullOrEmpty() || slotText == "null") return@buildString
            append("<br>", slotText)
            for (skill in levels) {
                val level = definition.getRequirement(skill)
                val colour = if (hasLevelStat(player, skill, level)) "00ff00" else "ff0000"
                append("<br><col=", colour, ">", Skills.SKILL_NAME[skill], " ", level, "</col>")
            }
        }

        val bonuses = definition.getConfiguration<IntArray>(ItemConfigParser.BONUS)
        fun yellow(text: String): String = colorize(text, "ffff00")
        fun bonus(index: Int, suffix: String = ""): String {
            val value = bonuses?.getOrNull(index) ?: 0
            val sign = if (value > 0) "+" else ""
            return yellow("$sign$value$suffix")
        }

        // objreq_info_draw reads + script 923 aligns bonus columns.
        val equipment = slot != null
        val left = if (equipment) {
            "<br>Attack<br>" + (0..4).joinToString("<br>") { bonus(it) } +
                    //https://imgur.com/a/2r2rUBA
                "<br>${yellow("---")}<br>Strength<br>Ranged Strength<br>Prayer<br>Magic Damage"
        } else ""
        val centre = if (equipment) "<br><br>Stab<br>Slash<br>Crush<br>Magic<br>Ranged<br>Summoning" else ""
        val right = if (equipment) {
            "<br>Defence<br>" + (5..10).joinToString("<br>") { bonus(it) } +
                "<br>${bonus(11)}<br>${bonus(14)}<br>${bonus(12)}<br>${bonus(13, "%")}"
        } else ""

        sendVarcString(player, 25, definition.examine)
        sendVarcString(player, 26, requirements)
        sendVarcString(player, 34, "") // Additional item info.
        sendVarcString(player, 35, left)
        sendVarcString(player, 36, centre)
        sendVarcString(player, 52, right)
    }

    private val mainStockSlots: Int get() = minOf(stock.size, BASE_STOCK_CAPACITY)
    private val displayStockSlots: Int get() = mainStockSlots + if (general) playerStock.capacity() else 0
    private val stockViewInv: Int get() = if (general) GENERAL_STOCK_VIEW_INV else MAIN_STOCK_VIEW_INV

    internal fun stockSelection(player: Player, childSlot: Int): ShopSelection? {
        // CS2 2723 creates six children per stock slot. Its operation tile has no objId.
        if (childSlot < 0 || childSlot % CHILDREN_PER_TILE != 0) return null
        val displaySlot = childSlot / CHILDREN_PER_TILE
        val main = displaySlot < mainStockSlots
        if (!main && !general) return null
        val slot = if (main) displaySlot else displaySlot - mainStockSlots
        val item = getStockContainer(player, main)?.get(slot) ?: return null
        return ShopSelection(main, slot, item.id)
    }

    internal fun getSelectedItem(player: Player, selection: ShopSelection): Item? =
        if (selection.sample) {
            samples.getOrNull(selection.slot)?.takeIf { it.itemId == selection.itemId }?.let {
                Item(it.itemId, sampleAmount(player, it, System.currentTimeMillis()))
            }
        } else getStockContainer(player, selection.main)?.get(selection.slot)?.takeIf { it.id == selection.itemId }

    private fun getStockContainer(player: Player, main: Boolean): Container? =
        if (main) getAttribute<Container?>(player, "shop-cont", null) else playerStock

    /**
     * Gets the shop container.
     */
    fun getContainer(player: Player): Container {
        return stockInstances.getOrPut(stockKey(player)) { generateStockContainer() }
    }

    private fun stockKey(player: Player): Int =
        if (getServerConfig().getBoolean(Shops.personalizedShops, false) && !forceShared) player.details.uid
        else ServerConstants.SERVER_NAME.hashCode()

    /**
     * Generates a new container based on the initial stock defined in the shop.
     * @return A newly populated stock container.
     */
    private fun generateStockContainer(): Container {
        val container = Container(BASE_STOCK_CAPACITY, ContainerType.SHOP)
        for (item in stock) {
            container.add(Item(item.itemId, item.amount))
            restockRates[item.itemId] = item.restockRate
        }

        return container
    }

    /**
     * Restocks all shop containers that have been flagged for update.
     * Adjusts item amount to match initial stock over time.
     */
    fun restock() {
        stockInstances.filter { needsUpdate[it.key] == true }.forEach { (player, cont) ->
            for (i in 0 until cont.capacity()) {
                val item = cont[i] ?: continue
                if (stock.size < i + 1) break
                if (stock[i].restockRate == 0) continue
                if (GameWorld.ticks % stock[i].restockRate != 0) continue

                if (item.amount < stock[i].amount) {
                    item.amount++
                    cont.event.flag(i, item)
                } else if (item.amount > stock[i].amount) {
                    item.amount--
                    cont.event.flag(i, item)
                }
                if (item.amount != stock[i].amount) needsUpdate[player] = true
            }
            cont.update()
        }
    }

    /**
     * Gets the cost in currency for a player to buy an item from the shop.
     */
    fun getBuyPrice(player: Player, slot: Int, isMainStock: Boolean = getAttribute(player, "shop-main", true)): Item {
        val cont = getStockContainer(player, isMainStock) ?: return Item(-1, -1)
        val item = cont[slot]

        if (item == null || (isMainStock && stock.getOrNull(slot)?.itemId != item.id)) {
            sendMessage(player, "That item doesn't appear to be there anymore. Please try again.")
            return Item(-1, -1)
        }

        val price = when (currency) {
            Items.TOKKUL_6529 -> item.definition.getConfiguration(ItemConfigParser.TOKKUL_PRICE, 1)
            Items.ARCHERY_TICKET_1464 -> item.definition.getConfiguration(ItemConfigParser.ARCHERY_TICKET_PRICE, 1)
            Items.CASTLE_WARS_TICKET_4067 -> item.definition.getConfiguration(
                ItemConfigParser.CASTLE_WARS_TICKET_PRICE,
                1,
            )

            else -> {
                val fixedPrice = fixedPriceItems[item.id]
                fixedPrice ?: getGPCost(Item(item.id, 1),
                    if (isMainStock) stock[slot].amount else item.amount,
                    item.amount)
            }
        }

        return Item(currency, price)
    }

    /**
     * Gets the shop payment and target container when a player sells an item.
     */
    fun getSellPrice(player: Player, slot: Int): Pair<Container?, Item> {
        val shopCont = getAttribute<Container?>(player, "shop-cont", null) ?: return Pair(null, Item(-1, -1))
        val item = player.inventory[slot]

        if (item == null) {
            player.debug("Inventory slot $slot does not contain an item!")
            sendMessage(player, "That item doesn't seem to be there anymore. Please try again.")
            return Pair(null, Item(-1, -1))
        }

        val shopItemId = if (item.definition.isUnnoted) {
            item.id
        } else {
            item.noteChange
        }
        var (isPlayerStock, shopSlot) = getStockSlot(shopItemId)

        val stockAmt = if (isPlayerStock) {
            0
        } else {
            if (shopSlot != -1) {
                stock[shopSlot].amount
            } else {
                0
            }
        }
        val currentAmt = if (isPlayerStock) {
            playerStock.getAmount(shopItemId)
        } else {
            if (shopSlot != -1) {
                shopCont[shopSlot]?.amount ?: return Pair(null, Item(-1, -1))
            } else {
                isPlayerStock = true
                0
            }
        }

        val price = when (currency) {
            // selling items authentically return 10x less tokkul (floored/truncated) than the item's shop price
            Items.TOKKUL_6529 -> (item.definition.getConfiguration(ItemConfigParser.TOKKUL_PRICE, 1) / 10.0).toInt()
            Items.ARCHERY_TICKET_1464 -> item.definition.getConfiguration(ItemConfigParser.ARCHERY_TICKET_PRICE, 1)
            Items.CASTLE_WARS_TICKET_4067 -> item.definition.getConfiguration(ItemConfigParser.CASTLE_WARS_TICKET_PRICE, 1)
            else -> {
                val fixedPrice = fixedPriceItems[shopItemId]
                fixedPrice ?: getGPSell(Item(shopItemId, 1), stockAmt, currentAmt)
            }
        }

        if (!general && stockAmt == 0 && shopSlot == -1) {
            return Pair(null, Item(-1, -1))
        }

        return Pair(if (isPlayerStock) playerStock else shopCont, Item(currency, price))
    }

    /**
     * Calculates the adjusted buy price of an item based on stock levels.
     */
    private fun getGPCost(item: Item, stockAmount: Int, currentAmt: Int): Int {
        var mod: Int
        mod = if (stockAmount == 0) {
            100
        } else if (currentAmt == 0) {
            130
        } else if (currentAmt >= stockAmount) {
            100
        } else {
            130 - (30L * currentAmt / stockAmount).toInt()
        }
        if (mod < 1) mod = 1
        mod = max(100, min(130, mod))

        val price = (item.definition.cost.toLong() * mod / 100).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

        return max(price, 1)
    }

    /**
     * Sum the existing per-unit formula by its 30 percentage bands,
     * rather than iterating a potentially huge quantity.
     */
    private fun bulkGpBuyCost(item: Item, baseline: Int, current: Int, amount: Int): Long {
        if (baseline <= 0) return getGPCost(item, baseline, current).toLong() * amount
        val low = current.toLong() - amount + 1
        val high = current.toLong()
        var total = 0L
        fun addBand(from: Long, to: Long) {
            val start = maxOf(low, from)
            val end = minOf(high, to)
            if (start <= end) total += getGPCost(item, baseline, start.toInt()).toLong() * (end - start + 1)
        }
        for (band in 0..29) {
            val from = (band.toLong() * baseline + 29) / 30
            val to = ((band + 1L) * baseline + 29) / 30 - 1
            addBand(from, to)
        }
        addBand(baseline.toLong(), high)
        return total
    }

    /**
     * Calculates the GP received when selling an item to the shop.
     */
    private fun getGPSell(item: Item, stockAmount: Int, currentAmt: Int): Int {
        val base = item.definition.getAlchemyValue(highAlch)
        val overstock = (currentAmt.toLong() - stockAmount).coerceAtMost(10L)
        if (overstock < 0) {
            return base
        }
        val price = (base - (item.definition.cost * 0.03 * overstock)).roundToInt()
        if (price < 1) {
            return 1
        }
        return price
    }

    fun buy(player: Player, slot: Int, amount: Int, isMainStock: Boolean = getAttribute(player, "shop-main", true)): TransactionStatus {
        if (amount !in 1..Integer.MAX_VALUE) return TransactionStatus.Failure("Invalid amount: $amount")
        val cont = getStockContainer(player, isMainStock) ?: return TransactionStatus.Failure("Invalid shop-cont attr")
        val inStock = cont[slot] ?: return TransactionStatus.Failure("Empty shop slot: $slot")
        if (isMainStock && stock.getOrNull(slot)?.itemId != inStock.id)
            return TransactionStatus.Failure("Shop stock slot no longer matches its configuration")
        if (inStock.amount <= 0) {
            sendMessage(player, "There is no stock of that item at the moment.")
            return TransactionStatus.Failure("Shop item out of stock.")
        }
        val item = Item(inStock.id, minOf(amount, inStock.amount))
        // Paying with the last coins may free an inventory slot. Price that one item before attempting payment.
        item.amount = minOf(item.amount, player.inventory.getMaximumAdd(item).coerceAtLeast(1))
        val cost = getBuyPrice(player, slot, isMainStock)
        if (cost.id == 65535 || cost.amount < 0) {
            sendMessage(player, "This shop cannot sell that item.")
            return TransactionStatus.Failure("Shop cannot sell this item")
        }
        val fixedPrice = fixedPriceItems[item.id]
        val total = if (currency == Items.COINS_995 && fixedPrice == null) {
            val baseline = if (isMainStock) stock[slot].amount else inStock.amount
            bulkGpBuyCost(item, baseline, inStock.amount, item.amount)
        } else cost.amount.toLong() * item.amount
        if (total !in 0L..Int.MAX_VALUE.toLong()) {
            sendMessage(player, "You don't have enough money.")
            return TransactionStatus.Failure("Shop purchase cost exceeds valid amount")
        }
        cost.amount = total.toInt()
        if (inInventory(player, cost.id, cost.amount)) {
            if (removeItem(player, cost)) {
                if (!hasSpaceFor(player, item)) {
                    addItem(player, cost.id, cost.amount)
                    sendMessage(player, "You don't have enough inventory space to buy that many.")
                    return TransactionStatus.Failure("Not enough inventory space")
                }
                val remainingStock = cont[slot]
                if (remainingStock == null || remainingStock.id != inStock.id || remainingStock.amount < item.amount) {
                    addItem(player, cost.id, cost.amount)
                    return TransactionStatus.Failure("Shop stock changed during purchase")
                }
                if (!isMainStock && remainingStock.amount - item.amount == 0) {
                    cont.remove(remainingStock, false)
                    cont.refresh()
                } else {
                    remainingStock.amount -= item.amount
                    cont.event.flag(slot, remainingStock)
                    cont.update()
                }
                addItem(player, item.id, item.amount)
                if (isMainStock) needsUpdate[stockKey(player)] = true
            } else return TransactionStatus.Failure("Unable to remove purchase currency")
        } else {
            when (currency) {
                Items.TOKKUL_6529 -> sendMessage(player, "You don't have enough tokkul to purchase that.")
                Items.ARCHERY_TICKET_1464 -> sendMessage(player, "You only had enough money to buy some of the items you requested.")
                Items.CASTLE_WARS_TICKET_4067 -> sendMessage(player, "You don't have enough castle wars tickets to purchase that.")
                else -> sendMessage(player, "You don't have enough money.")
            }
            return TransactionStatus.Failure("Not enough money in inventory")
        }
        player.dispatch(ItemShopPurchaseEvent(item.id, item.amount, cost))
        return TransactionStatus.Success()
    }

    fun sell(player: Player, slot: Int, amount: Int): TransactionStatus {
        if (amount !in 1..Integer.MAX_VALUE) return TransactionStatus.Failure("Invalid amount: $amount")
        val playerInventory = player.inventory[slot] ?: return TransactionStatus.Failure("Empty inventory slot: $slot")
        if (playerInventory.id in intArrayOf(Items.COINS_995, Items.TOKKUL_6529, Items.ARCHERY_TICKET_1464)) {
            sendMessage(player, "You can't sell currency to a shop.")
            return TransactionStatus.Failure("Tried to sell currency - ${playerInventory.id}")
        }
        val item = Item(playerInventory.id, amount)
        val def = itemDefinition(item.id)

        if (def.hasDestroyAction()) {
            sendMessage(player, "You can't sell this item.")
            return TransactionStatus.Failure("Attempt to sell a destroyable - ${playerInventory.id}.")
        }

        if (!def.isTradeable) {
            sendMessage(player, "You can't sell this item.")
            return TransactionStatus.Failure("Attempt to sell an untradeable - ${playerInventory.id}.")
        }

        val (container, profit) = getSellPrice(player, slot)
        if (container == null || profit.amount < 0 || profit.id == 65535) {
            sendMessage(player, "This item can't be sold to this shop.").also {
                return TransactionStatus.Failure("Can't sell this item to this shop - ${playerInventory.id}, general: $general, price: $profit")
            }
        }
        if (amount > player.inventory.getAmount(item.id)) {
            item.amount = player.inventory.getAmount(item.id)
        }

        val id = if (!item.definition.isUnnoted) item.noteChange else item.id
        val (isPlayerStock, shopSlot) = getStockSlot(id)

        if (isPlayerStock && shopSlot == -1 && generalPlayerStock.freeSlots() == 0) {
            sendMessage(player, "The shop is too full to buy any more items")
            return TransactionStatus.Failure("Attempt to sell to full shop.")
        }

        val sold = Item(id, item.amount)
        if (item.amount <= 0 || container!!.getMaximumAdd(sold) < item.amount)
            return TransactionStatus.Failure("Shop cannot accept that quantity")
        val fixedPrice = fixedPriceItems[id]
        var total = if (fixedPrice != null) fixedPrice.toLong() * item.amount else profit.amount.toLong() * item.amount
        if (fixedPrice == null && currency == Items.COINS_995 && item.amount > 1) {
            val baseline = if (isPlayerStock) 0 else stock[shopSlot].amount
            val current = container.get(shopSlot)?.amount ?: playerStock.getAmount(id)
            val first = current.toLong() + 1
            val last = current.toLong() + item.amount - 1
            total = profit.amount.toLong()
            // The legacy GP sell formula has a flat rate below baseline and after 10 overstock units.
            fun addBand(from: Long, to: Long, sample: Int) {
                val count = minOf(last, to) - maxOf(first, from) + 1
                if (count > 0) total += getGPSell(Item(item.id, 1), baseline, sample).toLong() * count
            }
            if (baseline > Int.MIN_VALUE) addBand(first, baseline.toLong() - 1, baseline - 1)
            addBand(baseline.toLong(), baseline.toLong(), baseline)
            for (overstock in 1..9) {
                val level = baseline.toLong() + overstock
                if (level <= Int.MAX_VALUE) addBand(level, level, level.toInt())
            }
            val cap = baseline.toLong() + 10
            if (cap <= Int.MAX_VALUE) addBand(cap, last, cap.toInt())
        }
        if (total !in 0L..Int.MAX_VALUE.toLong())
            return TransactionStatus.Failure("Shop sale value exceeds valid amount")
        profit.amount = total.toInt()

        if (removeItem(player, item)) {
            if (!hasSpaceFor(player, profit)) {
                sendMessage(player, "You don't have enough space to do that.")
                addItem(player, item.id, item.amount)
                return TransactionStatus.Failure("Did not have enough inventory space")
            }
            addItem(player, profit.id, profit.amount)
            if (!item.definition.isUnnoted) {
                item.id = item.noteChange
            }
            container.add(item)
            if (!isPlayerStock) needsUpdate[stockKey(player)] = true
        } else return TransactionStatus.Failure("Unable to remove sold items")

        player.dispatch(ItemShopSellEvent(item.id, item.amount, profit))
        return TransactionStatus.Success()
    }

    /**
     * Finds the stock source and slot index for a given item id.
     */
    fun getStockSlot(itemId: Int): Pair<Boolean, Int> {
        var shopSlot: Int = -1
        var isPlayerStock = false
        val notechange = itemDefinition(itemId).noteId
        for ((stockSlot, shopItem) in stock.withIndex()) {
            if (shopItem.itemId == itemId || shopItem.itemId == notechange) {
                shopSlot = stockSlot
            }
        }
        if (shopSlot == -1) {
            for ((stockSlot, playerStockItem) in playerStock.toArray().withIndex()) {
                if (playerStockItem == null) continue
                if (playerStockItem.id == itemId || playerStockItem.id == notechange) {
                    shopSlot = stockSlot
                    isPlayerStock = true
                }
            }
        }

        if (shopSlot == -1) isPlayerStock = true
        return Pair(isPlayerStock, shopSlot)
    }

    companion object {
        internal const val STOCK_LAYER = 25
        internal const val SAMPLE_LAYER = 26
        private const val SAMPLE_CHILDREN_PER_TILE = 4
        internal const val SAMPLE_CAPACITY = 8
        // A spare nine-slot cache InvType; the native sample script accepts the key via varp 1496.
        private const val SAMPLE_STOCK_VIEW_INV = 460
        private val SAMPLE_MASK = IfaceSettingsBuilder()
            .enableOptions(InterfaceOperation.OP1..InterfaceOperation.OP5)
            .enableOption(InterfaceOperation.OP10).build()
        internal const val ITEM_INFO_INTERFACE = Components.OBJ_INFO_449
        private const val WORN_SLOT_ENUM = 1434
        private const val REQUIRED_WORN_SLOT_ENUM = 1435
        // Cache InvTypes with 40 and 100 slots for regular and combined stock views.
        private const val MAIN_STOCK_VIEW_INV = 228
        private const val GENERAL_STOCK_VIEW_INV = 510
        internal const val CHILDREN_PER_TILE = 6
        private const val SINGLE_PURCHASE_PARAM = 258
        private const val SINGLE_PURCHASE_VARIANT_PARAM = 259
        internal val STOCK_PURCHASE_MASK = IfaceSettingsBuilder()
            .enableOptions(InterfaceOperation.OP1..InterfaceOperation.OP6)
            .enableOption(InterfaceOperation.OP10).build()
        internal val SINGLE_PURCHASE_MASK = IfaceSettingsBuilder()
            .enableOptions(InterfaceOperation.OP1..InterfaceOperation.OP2)
            .enableOption(InterfaceOperation.OP10).build()

        // CS2 2723 omits Buy 5/10/50/500 from the stock tile for either parameter.
        internal fun allowsBulkStockPurchase(item: Item): Boolean =
            item.definition.getParam(SINGLE_PURCHASE_PARAM, 0) != 1 &&
                item.definition.getParam(SINGLE_PURCHASE_VARIANT_PARAM, 0) != 1
        private const val BASE_STOCK_CAPACITY = 40
        private const val FIRST_BASE_STOCK_VARC = 946
        private const val MAIN_STOCK_VARP = 118
        private const val SAMPLE_STOCK_VARP = 1496
        private const val SHOP_CURRENCY_VARP = 532

        /**
         * Shared container for player-sold items in general stores.
         */
        val generalPlayerStock = Container(BASE_STOCK_CAPACITY, ContainerType.SHOP)

        /**
         * Items with fixed prices that don't fluctuate based on stock (both buy & sell price).
         */
        val fixedPriceItems = mapOf(
            Items.SPIRIT_SHARDS_12183 to 25,
            Items.POUCH_12155 to 1
        )
    }

    /**
     * Represents the outcome of a shop transaction.
     */
    sealed class TransactionStatus {

        /**
         * Transaction completed successfully.
         */
        class Success : TransactionStatus()

        /**
         * Transaction failed with a reason.
         */
        class Failure(val reason: String) : TransactionStatus()
    }
}
