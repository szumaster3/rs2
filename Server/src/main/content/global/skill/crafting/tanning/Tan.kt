package content.global.skill.crafting.tanning

import core.api.*
import core.cache.def.impl.DataMap
import core.game.component.Component
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.item.Item
import shared.consts.Components
import shared.consts.Items

/**
 * Represents tanning definitions.
 */
class Tan private constructor(val item: Int, val product: Int, val button: Int, val costPerItem: Int) {
    companion object {
        private const val PRODUCT_ENUM = 2018
        private const val HIDE_ENUM = 2019
        private const val COST_ENUM = 2021

        val entries: List<Tan> by lazy {
            val hides = DataMap.get(HIDE_ENUM)
            val products = DataMap.get(PRODUCT_ENUM)
            val costs = DataMap.get(COST_ENUM)
            (1..8).map { button ->
                val item = hides.getInt(button)
                val product = products.getInt(button)
                val cost = when (button) {
                    3 -> 20
                    4 -> 15
                    else -> costs.getInt(button)
                }
                check(item > 0 && product > 0 && cost > 0) { "Missing tanning definition for button $button" }
                Tan(item, product, button, cost)
            }
        }

        fun forId(id: Int): Tan? = if (id in 1..8) entries[id - 1] else null

        fun open(player: Player, npc: Int) {
            player.interfaceManager.open(Component(Components.TANNER_324))
        }

        fun tan(player: Player, amount: Int, def: Tan) {
            val availableAmount = minOf(amount, player.inventory.getAmount(Item(def.item)))
            if (availableAmount <= 0) {
                sendMessage(player, "You don't have any ${getItemName(def.item).lowercase()} to tan.")
                return
            }

            val coinsRequired = def.costPerItem * availableAmount
            if (!inInventory(player, Items.COINS_995, coinsRequired)) {
                sendMessage(player, "You don't have enough coins to tan that many.")
                return
            }

            val removed = removeItem(player, Item(Items.COINS_995, coinsRequired)) &&
                    removeItem(player, Item(def.item, availableAmount))
            if (!removed) {
                sendMessage(player, "You don't have enough coins to tan that many.")
                return
            }

            closeInterface(player)
            addItem(player, def.product, availableAmount)
            val itemName = getItemName(def.item).lowercase()
            sendMessage(
                player,
                "The tanner tans ${if (availableAmount > 1) "$availableAmount ${itemName}s" else itemName} for you."
            )

            if (def.button == 1) {
                finishDiaryTask(player, DiaryType.LUMBRIDGE, 1, 2)
            }
        }
    }
}
