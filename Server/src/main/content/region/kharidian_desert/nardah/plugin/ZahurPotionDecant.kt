package content.region.kharidian_desert.nardah.plugin

import content.data.consumables.Consumables
import core.game.consumable.Potion
import core.game.container.Container
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Items

internal enum class ZahurDecantResult {
    SUCCESS,
    NO_POTIONS,
    NO_COINS,
    NO_SPACE,
}

internal const val ZAHUR_DECANT_FEE = 50

/**
 * Converts four-dose potions into three-dose potions and preserves any remaining doses.
 */
internal fun decantToThreeDoses(player: Player): ZahurDecantResult {
    val inventory = player.inventory
    val planned = Container(inventory.capacity()).apply { copy(inventory) }
    val doses = mutableMapOf<Potion, Int>()

    for ((slot, item) in inventory.toArray().withIndex()) {
        if (item == null) continue
        val consumable = Consumables.getConsumableById(item.id) ?: continue
        val potion = consumable.consumable as? Potion ?: continue
        if (consumable == Consumables.GUTH_REST || potion.ids.size != 4 || potion.ids[0] != item.id) continue
        doses[potion] = (doses[potion] ?: 0) + 4 * item.amount
        planned.replace(null, slot, false)
    }

    if (doses.isEmpty()) return ZahurDecantResult.NO_POTIONS
    if (!planned.remove(Item(Items.COINS_995, ZAHUR_DECANT_FEE), false)) return ZahurDecantResult.NO_COINS

    for ((potion, total) in doses) {
        val full = Item(potion.ids[1], total / 3)
        if (!planned.hasSpaceFor(full) || !planned.add(full, false)) return ZahurDecantResult.NO_SPACE

        val remainder = total % 3
        if (remainder != 0) {
            val partial = Item(potion.ids[potion.ids.size - remainder])
            if (!planned.hasSpaceFor(partial) || !planned.add(partial, false)) return ZahurDecantResult.NO_SPACE
        }
    }

    val after = planned.toArray()
    for ((slot, item) in inventory.toArray().withIndex()) {
        val replacement = after[slot]
        if (item?.id != replacement?.id || item?.amount != replacement?.amount) {
            inventory.replace(replacement, slot, false)
        }
    }
    inventory.update()
    return ZahurDecantResult.SUCCESS
}
