package content.region.other.tutorial_island.plugin

import core.api.*
import core.game.node.entity.player.Player

/**
 * Restores missing tutorial supplies without duplicating existing items.
 */
internal object TutorialSupplies {
    data class Supply(
        val id: Int,
        val amount: Int = 1,
        val equipment: Boolean = false,
        val message: String? = null,
        val displayId: Int = id
    )

    fun missing(player: Player, supply: Supply): Int {
        val equipped = if (supply.equipment) amountInEquipment(player, supply.id) else 0
        return (supply.amount - amountInInventory(player, supply.id) - equipped).coerceAtLeast(0)
    }

    fun hasAll(player: Player, vararg supplies: Supply): Boolean = supplies.all { missing(player, it) == 0 }

    /**
     * Returns true when a recovery dialogue was displayed, even if the inventory was full.
     */
    fun restore(
        player: Player,
        instructor: String,
        vararg supplies: Supply,
        singleMessage: String? = null,
        pairMessage: String? = null
    ): Boolean {
        val needed = supplies.distinctBy { it.id }.filter { missing(player, it) > 0 }
        if (needed.isEmpty()) return false
        val given = needed.filter { supply ->
            val before = amountInInventory(player, supply.id)
            addItem(player, supply.id, missing(player, supply))
            amountInInventory(player, supply.id) > before
        }
        val names = given.joinToString(" and ") { "<col=08088A>${getItemName(it.id).lowercase()}</col>" }
        val message = "$instructor gives you $names."
        when (given.size) {
            0 -> sendDialogue(player, "You need to make some room in your inventory first.")
            1 -> sendItemDialogue(player, given[0].displayId, singleMessage ?: given[0].message ?: message)
            2 -> sendDoubleItemDialogue(player, given[0].displayId, given[1].displayId, pairMessage ?: message)
            else -> sendDialogue(player, message)
        }
        if (!hasAll(player, *supplies)) {
            sendMessage(player, "Make some room in your inventory for the remaining supplies.")
        }
        return true
    }
}
