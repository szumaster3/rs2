package core.game.ge

import core.api.*
import core.cache.def.impl.DataMap
import core.game.component.Component
import core.game.ge.GrandExchange.Companion.getRecommendedPrice
import core.game.node.entity.player.Player
import shared.consts.Components
import shared.consts.Vars

/**
 * Provides functionality for managing and displaying guide prices in the Grand Exchange.
 * @author 'Vexia (original GEGuidePrice)
 */
object GuidePrices {
    const val INTERFACE_ID = Components.EXCHANGE_INTERFACE_EXPERTS_885

    /**
     * Opens the guide price interface for the specified player and type.
     *
     * @param player the player requesting the guide prices.
     * @param type   the type of guide prices to display.
     */
    @JvmStatic
    fun open(player: Player, type: GuideType) {
        setVarc(player, Vars.VARC_GRAND_EXCHANGE_EXPERT_CATEGORY_1001, type.nativeCategory)
        if (player.interfaceManager.open(Component(INTERFACE_ID)) == null) return
        type.display(player)
    }

    /**
     * Clears the guide price interface for the specified player.
     *
     * @param player the player whose guide price interface should be cleared.
     */
    fun clear(player: Player) {
        removeAttribute(player, "guide-price")
    }

    /**
     * Represents the guide price categories in the client.
     * @author 'Vexia
     */
    enum class GuideType(val nativeCategory: Int) {
        LOGS(3),
        ORES(1),
        RUNES(2),
        HERBS(4),
        WEAPONS_AND_ARMOUR(5);

        private val itemsBySlot by lazy {
            DataMap.get(737 + nativeCategory).dataStore.toSortedMap().values.mapNotNull { it as? Int }
        }

        fun nativeItems(): List<Int> = itemsBySlot

        /**
         * Displays the guide prices for the player.
         *
         * @param player the player to display the guide prices for.
         */
        fun display(player: Player) {
            player.setAttribute("guide-price", this)
            val items = nativeItems()
            // CS2 1167 creates icon/text child pairs; enum 737 maps the corresponding static timer widgets.
            // CS2 1169 installs the clock-gated 1168 on the timer widget, so no server/client clock guessing is needed.
            val mask = IfaceSettingsBuilder().enableOption(0).build()
            val timerWidgets = DataMap.get(737).dataStore
            for ((index, itemId) in items.withIndex()) {
                val icon = index * 2
                player.packetDispatch.sendIfaceSettings(mask, 16, INTERFACE_ID, icon, icon)
                if (!timerWidgets.containsKey(index)) continue
                val price = getRecommendedPrice(itemId, false)
                val label = String.format(java.util.Locale.US, "%,d", price)
                // Logical arguments: text child, timer enum index, price string. API takes reverse wire order.
                player.packetDispatch.sendRunScript(1169, "iis", label, index, icon + 1)
            }
        }
    }
}
