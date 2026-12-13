package content.global.plugins.inter.with_scenery

import core.api.animate
import core.api.isInInventorySlot
import core.api.replaceSlot
import core.api.sendMessage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.item.Item
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Scenery

/**
 * @author Byte (original CauldronOfThunderListener)
 */
class CauldronOfThunderPlugin : InteractionListener {

    private val ITEM_MAP = mapOf(
        Items.RAW_BEEF_2132 to Items.ENCHANTED_BEEF_522,
        Items.RAW_RAT_MEAT_2134 to Items.ENCHANTED_RAT_MEAT_523,
        Items.RAW_BEAR_MEAT_2136 to Items.ENCHANTED_BEAR_MEAT_524,
        Items.RAW_CHICKEN_2138 to Items.ENCHANTED_CHICKEN_525,
    )

    override fun defineListeners() {

        /*
         * Handles interaction with cauldron of thunder.
         */

        onUseWith(IntType.SCENERY, ITEM_MAP.keys.toIntArray(), Scenery.CAULDRON_OF_THUNDER_2142) { player, used, _ ->

            val resultItem = ITEM_MAP[used.id] ?: return@onUseWith false
            val meat = used.asItem()
            if (!isInInventorySlot(player, meat)) return@onUseWith true
            replaceSlot(player, meat.slot, Item(resultItem))
            player.lock(1)
            animate(player, Animations.HUMAN_REACHFORLADDERTOP_833)

            sendMessage(
                player,
                "You dip the ${used.name.lowercase()} in the cauldron."
            )

            return@onUseWith true
        }
    }
}
