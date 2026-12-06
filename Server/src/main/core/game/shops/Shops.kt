package core.game.shops

import content.data.Quests

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import content.global.skill.crafting.CraftingDefinition
import core.ServerConstants
import core.api.*
import core.game.dialogue.FaceAnim
import core.game.dialogue.InputType
import core.game.ge.GrandExchange
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.system.command.Privilege
import core.game.world.GameWorld
import core.tools.Log
import core.tools.secondsToTicks
import shared.consts.Components
import shared.consts.Items
import shared.consts.NPCs
import java.io.FileReader

/**
 * A class that handles shop-related logic.
 */
class Shops : StartupListener, TickListener, InteractionListener, InterfaceListener, Commands {
    companion object {
        /**
         * The key used to store personalized shop settings in the server configuration.
         */
        @JvmStatic
        val personalizedShops = "world.personalized_shops"

        /**
         * A map of shops indexed by their unique id.
         */
        @JvmStatic
        val shopsById = HashMap<Int, Shop>()

        /**
         * A map of shops indexed by the NPC ID associated with the shop.
         */
        @JvmStatic
        val shopsByNpc = HashMap<Int, Shop>()

        private var lastPlayerStockClear = 0
        internal val sampleListeners = mutableSetOf<ShopListener>()

        /**
         * Opens the shop for the given player by the shop id.
         *
         * @param player The player opening the shop.
         * @param id The unique identifier of the shop to open.
         */
        @JvmStatic
        fun openId(
            player: Player,
            id: Int,
        ) {
            shopsById[id]?.openFor(player)
        }

        /**
         * Logs a message specific to the shop system.
         *
         * @param msg The message to log.
         */
        fun logShop(msg: String) {
            log(this::class.java, Log.FINE, "[SHOPS] $msg")
        }

        /**
         * Parses the stock data from a string and converts it into a list of `ShopItem` objects.
         *
         * @param stock The raw stock string to parse.
         * @param id The shop id to log any potential issues with the stock.
         * @return A list of `ShopItem` objects representing the parsed stock.
         */
        fun parseStock(
            stock: String,
            id: Int,
        ): ArrayList<ShopItem> {
            val items = ArrayList<ShopItem>()
            val idsInStock = HashMap<Int, Boolean>()
            if (stock.isEmpty()) {
                return items
            }
            stock.split('-').map {
                try {
                    val tokens = it.replace("{", "").replace("}", "").split(",".toRegex()).toTypedArray()
                    var amount = tokens[1].trim()
                    if (amount == "inf") {
                        amount = "-1"
                    }
                    val item = tokens[0].toInt()
                    if (idsInStock[item] != null) {
                        log(this::class.java, Log.WARN, "[SHOPS] MALFORMED STOCK IN SHOP ID [$id] FOR ITEM $item")
                        items.forEach {
                            if (it.itemId == item) {
                                it.amount += amount.toInt()
                                return@map
                            }
                        }
                    } else {
                        val restockRate = tokens.getOrNull(2)?.toIntOrNull() ?: 100
                        items.add(ShopItem(item, amount.toInt(), restockRate))
                        idsInStock[item] = true
                    }
                } catch (e: Exception) {
                    log(this::class.java, Log.WARN, "[SHOPS] MALFORMED STOCK IN SHOP ID [$id] FOR ITEM $it")
                    throw e
                }
            }
            return items
        }
    }

    /**
     * Initializes the shops by loading their data from a JSON configuration file.
     */
    override fun startup() {
        val path = ServerConstants.CONFIG_PATH + "shops.json"
        logShop("Using JSON path: $path")

        FileReader(path).use { reader ->
            val gson = Gson()
            val shopListType = object : TypeToken<List<JsonObject>>() {}.type
            val data: List<JsonObject> = gson.fromJson(reader, shopListType)

            data.forEach { shopData ->
                val id = shopData.get("id").asInt
                val title = shopData.get("title").asString
                val general = shopData.get("general_store").asBoolean
                val stockString = shopData.get("stock").asString
                val stock = parseStock(stockString, id)
                val npcs = shopData.get("npcs")?.asString
                    ?.split(",")
                    ?.mapNotNull { it.toIntOrNull() } ?: emptyList()
                val currency = shopData.get("currency").asInt
                val highAlch = shopData.get("high_alch").asString == "1"
                val forceShared = shopData.get("force_shared")?.asString?.toBoolean() ?: false

                val samples = parseStock(shopData.get("samples")?.asString.orEmpty(), id)
                require(samples.size <= Shop.SAMPLE_CAPACITY && samples.all { it.amount > 0 && it.restockRate > 0 }) {
                    "Invalid free sample stock in shop $id"
                }
                val shop = Shop(title, stock.toTypedArray(), general, currency, highAlch, forceShared, samples.toTypedArray(), id)
                npcs.forEach { shopsByNpc[it] = shop }
                shopsById[id] = shop
            }
        }

        logShop("Parsed ${shopsById.size} shops.")
    }

    /**
     * Executes every tick. Manages shop restocking and player stock clearing
     * at defined intervals.
     */
    override fun tick() {
        shopsById.values.forEach(Shop::restock)
        sampleListeners.toList().forEach(ShopListener::refreshSamples)

        val playerStockClearInterval = secondsToTicks(ServerConstants.PLAYER_STOCK_CLEAR_INTERVAL * 60)
        if (getWorldTicks() % playerStockClearInterval == 0) {
            val clearToGe = ServerConstants.PLAYER_STOCK_RECIRCULATE
            if (clearToGe) {
                Shop.generalPlayerStock.toArray().filterNotNull().forEach {
                    GrandExchange.addBotOffer(it.id, it.amount)
                }
            }
            Shop.generalPlayerStock.clear()
        }
    }

    override fun defineListeners() {
        on(IntType.NPC, "trade", "shop") { player, node ->
            val npc = node as NPC
            if (npc.id == NPCs.ELLIS_TANNER_2824 || npc.id == NPCs.SBOTT_1041 || npc.id == NPCs.TANNER_804) {
                CraftingDefinition.Tan.open(player, npc.id)
                return@on true
            }
            if (npc.id == NPCs.REGGIE_7601) {
                openInterface(player, Components.HVH_REWARDS_732)
                return@on true
            }
            shopsByNpc[npc.id]?.openFor(player) ?: return@on false
            return@on true
        }

        on(NPCs.SIEGFRIED_ERKLE_933, IntType.NPC, "trade") { player, node ->
            val points = getQuestPoints(player)
            if (!GameWorld.settings!!.isMembers) {
                sendNPCDialogueLines(
                    player,
                    NPCs.SIEGFRIED_ERKLE_933,
                    FaceAnim.HALF_GUILTY,
                    false,
                    "I'm sorry but serves of this shop are only for the",
                    "pleasure of those who are rightful members of the",
                    "Legends Guild. I would get into serious trouble if I sold",
                    "a non-member an item from this store.",
                )
            } else if (points < 40) {
                sendNPCDialogueLines(
                    player,
                    NPCs.SIEGFRIED_ERKLE_933,
                    FaceAnim.HALF_GUILTY,
                    false,
                    "I'm sorry but serves of this shop are only for the",
                    "pleasure of those who are rightful members of the",
                    "Legends Guild.",
                )
            } else {
                shopsByNpc[node.id]?.openFor(player)
            }
            return@on true
        }

        on(NPCs.VIKING_FUR_MONGER_1316, IntType.NPC, "trade") { player, node ->
            if (!isQuestComplete(player, Quests.THE_FREMENNIK_TRIALS.questName)) {
                sendMessage(player, "Only Fremenniks may purchase furs here.")
                return@on true
            }
            shopsByNpc[node.id]?.openFor(player)
            return@on true
        }

        on(NPCs.CANDLE_MAKER_562, IntType.NPC, "trade") { player, node ->
            if (getQuestStage(player, Quests.MERLINS_CRYSTAL.questName) > 60) {
                openId(player, 56)
            } else {
                shopsByNpc[node.id]?.openFor(player)
            }
            return@on true
        }

        on(NPCs.OZIACH_747, IntType.NPC, "trade") { player, node ->
            val questStage = getQuestStage(player, Quests.DRAGON_SLAYER.questName)
            when (questStage) {
                0 -> sendNPCDialogue(player, node.id, "I ain't got nothing to sell ye, adventurer. Leave me be!", FaceAnim.ANNOYED)
                in 1..99 -> sendNPCDialogue(player, node.id, "I'm not sellin' ye anything till you've slayed that dragon! Now be off wi' ye.", FaceAnim.ANNOYED)
                else -> shopsByNpc[node.id]?.openFor(player)
            }
            return@on true
        }
    }

    override fun defineInterfaceListeners() {
        onNative(Components.SHOP_TEMPLATE_620, Shop.STOCK_LAYER) { player, _, operation, _, slot, itemId ->
            val shop = getAttribute<Shop?>(player, "shop", null) ?: return@onNative true
            if (itemId != -1) return@onNative true
            val selection = shop.stockSelection(player, slot) ?: return@onNative true
            val item = shop.getSelectedItem(player, selection) ?: return@onNative true
            if (operation in InterfaceOperation.OP3..InterfaceOperation.OP6 && !Shop.allowsBulkStockPurchase(item))
                return@onNative true
            when (operation) {
                InterfaceOperation.OP1 -> shop.showItemInfo(player, selection)
                InterfaceOperation.OP2 -> shop.buy(player, selection.slot, 1, selection.main)
                InterfaceOperation.OP3 -> shop.buy(player, selection.slot, 5, selection.main)
                InterfaceOperation.OP4 -> shop.buy(player, selection.slot, 10, selection.main)
                InterfaceOperation.OP5 -> shop.buy(player, selection.slot, 50, selection.main)
                InterfaceOperation.OP6 -> shop.buy(player, selection.slot, 500, selection.main)
                InterfaceOperation.OP10 -> sendMessage(player, item.definition.examine)
            }
            true
        }

        onNative(Components.SHOP_TEMPLATE_620, Shop.SAMPLE_LAYER) { player, _, operation, _, slot, itemId ->
            val shop = getAttribute<Shop?>(player, "shop", null) ?: return@onNative true
            if (itemId != -1) return@onNative true
            val selection = shop.sampleSelection(slot) ?: return@onNative true
            val item = shop.getSelectedItem(player, selection) ?: return@onNative true
            when (operation) {
                InterfaceOperation.OP1 -> shop.showItemInfo(player, selection)
                InterfaceOperation.OP2 -> shop.takeSample(player, selection, 1)
                InterfaceOperation.OP3 -> shop.takeSample(player, selection, 5)
                InterfaceOperation.OP4 -> shop.takeSample(player, selection, 10)
                InterfaceOperation.OP5 -> shop.takeSample(player, selection, 50)
                InterfaceOperation.OP10 -> sendMessage(player, item.definition.examine)
            }
            true
        }

        onNative(Shop.ITEM_INFO_INTERFACE) { player, _, operation, button, slot, _ ->
            val shop = getAttribute<Shop?>(player, "shop", null) ?: return@onNative true
            val main = player.interfaceManager.getComponent(Components.SHOP_TEMPLATE_620) ?: return@onNative true
            if (main.isHidden || slot != -1) return@onNative true
            if (button == 1 && operation == InterfaceOperation.OP1) {
                shop.closeItemInfo(player)
                return@onNative true
            }
            if (button != 21) return@onNative true
            val selection = getAttribute<ShopSelection?>(player, "shop-selection", null) ?: return@onNative true
            if (shop.getSelectedItem(player, selection) == null) return@onNative true
            val amount = when (operation) {
                InterfaceOperation.OP1 -> 1
                InterfaceOperation.OP2 -> 5
                InterfaceOperation.OP3 -> 10
                InterfaceOperation.OP4 -> 50
                else -> return@onNative true
            }
            if (selection.sample) shop.takeSample(player, selection, amount)
            else shop.buy(player, selection.slot, amount, selection.main)
            true
        }

        onClose(Components.SHOP_TEMPLATE_620) { player, _ ->
            getAttribute<ShopListener?>(player, "shop-listener", null)?.detach()
            removeAttribute(player, "shop")
            removeAttribute(player, "shop-cont")
            removeAttribute(player, "shop-main")
            removeAttribute(player, "shop-listener")
            removeAttribute(player, "shop-selection")
            if (player.interfaceManager.getComponent(Components.SHOP_TEMPLATE_SIDE_621) != null ||
                player.interfaceManager.getComponent(Shop.ITEM_INFO_INTERFACE) != null) {
                player.interfaceManager.closeSingleTab()
            }
            return@onClose true
        }

        onNative(Components.SHOP_TEMPLATE_SIDE_621) { player, component, opcode, button, slot, itemId ->
            val opValue = InterfaceOperation.OP1
            val sellOne = InterfaceOperation.OP2
            val sellFive = InterfaceOperation.OP3
            val sellTen = InterfaceOperation.OP4
            val sellX = InterfaceOperation.OP5

            val shop = getAttribute<Shop?>(player, "shop", null) ?: return@onNative false

            val session = player.session
            val main = player.interfaceManager.getComponent(Components.SHOP_TEMPLATE_620) ?: return@onNative true
            if (main.isHidden || button != 0 || slot !in 0 until player.inventory.capacity()) return@onNative true
            val itemInSlot = player.inventory[slot]
            if (itemInSlot == null) {
                sendMessage(player, "That item doesn't appear to be there anymore. Please try again.")
                return@onNative true
            }

            if (itemInSlot.id != itemId) return@onNative true
            if (opcode == InterfaceOperation.OP10) {
                sendMessage(player, itemInSlot.definition.examine)
                return@onNative true
            }
            if (opcode !in InterfaceOperation.OP1..InterfaceOperation.OP5) return@onNative true
            val (_, price) = shop.getSellPrice(player, slot)
            val def = itemDefinition(player.inventory[slot].id)

            val valueMsg = when {
                (price.amount == -1) || !def.hasShopCurrencyValue(price.id) || def.id in intArrayOf(
                    Items.COINS_995, Items.TOKKUL_6529, Items.ARCHERY_TICKET_1464, Items.CASTLE_WARS_TICKET_4067
                ) -> "This shop will not buy that item."

                else -> "${player.inventory[slot].name}: This shop will buy this item for ${price.amount} ${price.name.lowercase()}."
            }

            when (opcode) {
                opValue -> sendMessage(player, valueMsg)
                sellOne -> shop.sell(player, slot, 1)
                sellFive -> shop.sell(player, slot, 5)
                sellTen -> shop.sell(player, slot, 10)
                sellX -> sendInputDialogue(player, InputType.AMOUNT, "Enter the amount to sell:") { value ->
                    val amt = value as? Int ?: return@sendInputDialogue
                    if (amt <= 0 || player.session !== session || player.interfaceManager.getComponent(Components.SHOP_TEMPLATE_620) !== main || main.isHidden ||
                        player.interfaceManager.getComponent(Components.SHOP_TEMPLATE_SIDE_621) !== component ||
                        getAttribute<Shop?>(player, "shop", null) !== shop || player.inventory[slot] !== itemInSlot || itemInSlot.id != itemId)
                        return@sendInputDialogue
                    shop.sell(player, slot, amt)
                }
            }

            return@onNative true
        }
    }

    override fun defineDestinationOverrides() {
        setDest(IntType.NPC, "trade", "shop") { _, node ->
            val npc = node as NPC
            if (npc.getAttribute("facing_booth", false)) {
                val offsetX = npc.direction.stepX shl 1
                val offsetY = npc.direction.stepY shl 1
                return@setDest npc.location.transform(offsetX, offsetY, 0)
            }
            return@setDest node.location
        }
    }

    /**
     * Registers shop-related commands.
     */
    override fun defineCommands() {
        define("openshop", Privilege.ADMIN) { player, args ->
            if (args.size < 2) reject(player, "Usage: ::openshop shopId")
            val shopId = args[1].toInt()
            shopsById[shopId]?.openFor(player)
        }

        define("shopscript", Privilege.ADMIN) { player, args ->
            val arg1 = args[1].toInt()
            player.packetDispatch.sendRunScript(25, "vg", arg1, 92)
        }
    }
}
