package content.region.other.tutorial_island.plugin

import core.api.*
import core.game.node.entity.player.Player
import core.game.node.item.Item

/**
 * Restores missing tutorial supplies without duplicating existing items.
 */
internal object TutorialSupplies {
    data class Supply(
        val id: Int,
        val amount: Int = 1,
        val equipment: Boolean = false,
        val message: String? = null,
        val displayId: Int = id,
        val emptyContainerId: Int? = null,
    )

    fun missing(player: Player, supply: Supply): Int {
        val equipped = if (supply.equipment) amountInEquipment(player, supply.id) else 0
        return (supply.amount - amountInInventory(player, supply.id) - equipped).coerceAtLeast(0)
    }

    fun hasAll(player: Player, vararg supplies: Supply): Boolean = supplies.all { missing(player, it) == 0 }

    /**
     * Returns true when a recovery dialogue was displayed, even if the inventory was full.
     */
    fun restore(player: Player, instructor: String, vararg supplies: Supply, singleMessage: String? = null, pairMessage: String? = null): Boolean {
        val needed = supplies.distinctBy { it.id }.filter { missing(player, it) > 0 }
        if (needed.isEmpty()) return false
        val given = needed.filter { supply ->
            val before = amountInInventory(player, supply.id)
            var remaining = missing(player, supply)
            val emptyContainerId = supply.emptyContainerId
            if (emptyContainerId != null) {
                val emptyContainer = Item(emptyContainerId)
                while (remaining > 0) {
                    val slot = player.inventory.getSlot(emptyContainer)
                    if (slot == -1) break
                    player.inventory.replace(Item(supply.id), slot)
                    remaining--
                }
            }
            if (remaining > 0) addItem(player, supply.id, remaining)
            amountInInventory(player, supply.id) > before
        }
        val names = given.joinToString(" and ") { "<col=08088A>${getItemName(it.id).lowercase()}</col>" }
        val message = "$instructor gives you $names."
        when (given.size) {
            0 -> sendChatboxMessage(player, "You need to make some room in your inventory first.")
            1 -> sendItemDialogue(player, given[0].displayId, singleMessage ?: given[0].message ?: message)
            2 -> sendDoubleItemDialogue(player, given[0].displayId, given[1].displayId, pairMessage ?: message)
            else -> sendChatboxMessage(player, message)
        }
        if (!hasAll(player, *supplies)) {
            sendChatboxMessage(player, "You don't have enough inventory space.")
        }
        return true
    }
}
