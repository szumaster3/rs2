package content.global.activity.mobilising_armies.plugin

import core.api.IfaceSettingsBuilder
import core.api.closeInterface
import core.api.getVarp
import core.api.hasSpaceFor
import core.api.itemDefinition
import core.api.openInterface
import core.api.sendIfaceSettings
import core.api.sendMessage
import core.api.sendString
import core.api.setVarc
import core.api.setVarp
import core.cache.def.impl.DataMap
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Items
import java.util.Locale

/**
 * Represents the Lord Marshal Brogan's reward shop.
 */
class BroganRewardShopInterface : InterfaceListener {

    override fun defineInterfaceListeners() {
        onOpen(BROGAN_REWARD_SHOP_ID) { player, component ->
            component.afterOpen = {
                when {
                    !hasRequiredRank(player) -> {
                        closeInterface(player)
                        sendMessage(player, "You need a rank of at least 300 to access this reward shop.")
                    }

                    !hasValidStock() -> {
                        closeInterface(player)
                        sendMessage(player, "The reward shop stock is not configured correctly.")
                    }

                    else -> refresh(player)
                }
            }
            return@onOpen true
        }

        onNative(BROGAN_REWARD_SHOP_ID, STOCK_COMPONENT) { player, _, operation, _, slot, itemId ->
            if (player.interfaceManager.opened?.id != BROGAN_REWARD_SHOP_ID) return@onNative true

            val stock = RewardShopStock.values().getOrNull(slot) ?: return@onNative true
            if (itemId != stock.itemId) return@onNative true

            when (operation) {
                InterfaceOperation.OP1 -> sendMessage(player, "The ${itemDefinition(stock.itemId).name} costs ${format(stock.price)} reward credits.")
                InterfaceOperation.OP2 -> buy(player, stock)
                InterfaceOperation.OP3 -> sendMessage(player, itemDefinition(stock.itemId).examine)
            }
            return@onNative true
        }

        onNative(BROGAN_REWARD_SHOP_ID, CLOSE_BUTTON) { player, _, operation, _, _, _ ->
            if (operation == InterfaceOperation.OP1 && player.interfaceManager.opened?.id == BROGAN_REWARD_SHOP_ID) {
                closeInterface(player)
            }
            return@onNative true
        }
    }

    private fun refresh(player: Player) {
        sendString(player, "Lord Marshal Brogan's reward shop", BROGAN_REWARD_SHOP_ID, TITLE_COMPONENT)

        /*
         * Script 2480 builds the dynamic stock widgets and sets their amounts to unlimited.
         */

        setVarc(player, STOCK_ENUM_VARC, STOCK_ENUM)
        player.packetDispatch.sendRunScript(POPULATE_SCRIPT, "")

        val settings = IfaceSettingsBuilder()
            .enableOptions(InterfaceOperation.OP1, InterfaceOperation.OP2, InterfaceOperation.OP3)
            .build()

        sendIfaceSettings(player, settings, STOCK_COMPONENT, BROGAN_REWARD_SHOP_ID, 0, RewardShopStock.values().lastIndex)
        updateCredits(player)
    }

    private fun buy(player: Player, stock: RewardShopStock) {
        if (!hasRequiredRank(player)) {
            sendMessage(player, "You need a rank of at least 300 to purchase these rewards.")
            return
        }

        val credits = getVarp(player, CREDITS_VARP)
        val item = Item(stock.itemId)

        if (credits < stock.price) {
            sendMessage(player, "You don't have enough reward credits.")
            updateCredits(player)
            return
        }

        if (!hasSpaceFor(player, item) || !player.inventory.add(item, false)) {
            sendMessage(player, "You don't have enough inventory space.")
            return
        }

        setVarp(player, CREDITS_VARP, credits - stock.price, true)
        player.inventory.update()
        updateCredits(player)

        sendMessage(player, "You have received: ${itemDefinition(stock.itemId).name}.")
    }

    private fun updateCredits(player: Player) {
        sendString(player, format(getVarp(player, CREDITS_VARP)), BROGAN_REWARD_SHOP_ID, CREDITS_COMPONENT)
    }

    companion object {
        const val BROGAN_REWARD_SHOP_ID     = 41

        private const val CLOSE_BUTTON      = 7
        private const val TITLE_COMPONENT   = 14
        private const val STOCK_COMPONENT   = 15
        private const val CREDITS_COMPONENT = 17

        private const val RANK_VARP         = 1447
        private const val CREDITS_VARP      = 1448
        private const val REQUIRED_RANK     = 300

        private const val STOCK_ENUM_VARC   = 875
        private const val STOCK_ENUM        = 2381
        private const val EMPTY_STOCK_ITEM  = 11760
        private const val POPULATE_SCRIPT   = 2480

        private fun hasRequiredRank(player: Player): Boolean =
            getVarp(player, RANK_VARP) >= REQUIRED_RANK

        /*
         * Script 2480 iterates the cache enum until the empty-item sentinel.
         * Ensure the server catalogue agrees with its slot order.
         */
        private fun hasValidStock(): Boolean {
            val data = DataMap.get(STOCK_ENUM)
            val stock = RewardShopStock.values()
            return data.defaultInt == EMPTY_STOCK_ITEM &&
                data.dataStore.size == stock.size &&
                stock.indices.all { data.getInt(it) == stock[it].itemId }
        }

        private fun format(value: Int): String = String.format(Locale.US, "%,d", value)

        @JvmStatic
        fun openFor(player: Player) {
            if (!hasRequiredRank(player)) {
                sendMessage(player, "You need a rank of at least 300 to access this reward shop.")
                return
            }
            openInterface(player, BROGAN_REWARD_SHOP_ID)
        }
    }
}

/**
 * Represents Lord Marshal reward stock (enum 2381 slot order).
 *
 * @param itemId The reward item id.
 * @param price The cost in reward credits.
 */
private enum class RewardShopStock(val itemId: Int, val price: Int, ) {
    QUEST_KIT_ELITE(Items.QUEST_KIT_ELITE_15004, 267700),
    SUPERIOR_LOCATOR(Items.SUPERIOR_LOCATOR_15008, 102900),
    LORD_MARSHAL_CAP(Items.LORD_MARSHAL_CAP_15039, 144100),
    LORD_MARSHAL_TOP(Items.LORD_MARSHAL_TOP_15040, 185300),
    LORD_MARSHAL_TROUSERS(Items.LORD_MARSHAL_TROUSERS_15041, 185300),
    LORD_MARSHAL_SKIRT(Items.LORD_MARSHAL_SKIRT_15042, 185300),
    LORD_MARSHAL_BOOTS(Items.LORD_MARSHAL_BOOTS_15043, 144100),
    LORD_MARSHAL_GLOVES(Items.LORD_MARSHAL_GLOVES_15044, 144100),
    ;
}
