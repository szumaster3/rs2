package content.global.skill.fletching

import core.api.amountInInventory
import core.api.removeItem
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Items
import kotlin.math.min

/**
 * All usable feather variations.
 */
internal val FEATHER_IDS       = intArrayOf(
    Items.FEATHER_314, Items.STRIPY_FEATHER_10087, Items.RED_FEATHER_10088,
    Items.BLUE_FEATHER_10089, Items.YELLOW_FEATHER_10090, Items.ORANGE_FEATHER_10091
)

/**
 * Counts all feathers in the player's inventory across all feather types.
 */
internal fun getFeatherAmount(player: Player): Int =
    FEATHER_IDS.sumOf { id -> player.inventory.getAmount(Item(id)) }

/**
 * Determines feather priority used when converting shafts to headless arrows.
 */
internal fun getFeatherPriorityOrder(): List<Int> {
    val normal = Items.FEATHER_314
    val others = FEATHER_IDS.filter { it != normal }
    return listOf(normal) + others
}

/**
 * Removes [amount] feathers of any type, starting with [preferred] and then the other types.
 */
internal fun removeFeathers(player: Player, preferred: Int, amount: Int): Boolean {
    var toRemove = amount
    val order = listOf(preferred) + FEATHER_IDS.filter { it != preferred }

    for (id in order) {
        if (toRemove <= 0) break

        val have = amountInInventory(player, id)
        if (have <= 0) continue

        val count = min(have, toRemove)
        if (!removeItem(player, Item(id, count))) return false

        toRemove -= count
    }
    return toRemove <= 0
}
