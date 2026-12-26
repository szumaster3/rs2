package content.global.skill.fletching

import core.api.amountInInventory
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Items
import kotlin.math.min

/**
 * All usable feather variations.
 */
internal val FEATHER_IDS = intArrayOf(
    Items.FEATHER_314, Items.STRIPY_FEATHER_10087, Items.RED_FEATHER_10088,
    Items.BLUE_FEATHER_10089, Items.YELLOW_FEATHER_10090, Items.ORANGE_FEATHER_10091
)

/**
 * Counts all feathers in the player's inventory across all feather types.
 */
internal fun getFeatherAmount(player: Player): Int =
    FEATHER_IDS.sumOf { id -> amountInInventory(player, id).toLong() }.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

/**
 * Selects the exact stacks for a batch before any materials are consumed.
 */
internal fun feathersFor(player: Player, preferred: Int, amount: Int): List<Item>? {
    val feathers = mutableListOf<Item>()
    var toRemove = amount
    val order = listOf(preferred) + FEATHER_IDS.filter { it != preferred }

    for (id in order) {
        if (toRemove <= 0) break

        val have = amountInInventory(player, id)
        if (have <= 0) continue

        val count = min(have, toRemove)
        feathers.add(Item(id, count))

        toRemove -= count
    }
    return feathers.takeIf { toRemove == 0 }
}
