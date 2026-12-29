package content.global.plugin.item.with_item

import core.api.inventoryTransaction
import core.api.sendMessage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.item.Item
import shared.consts.Items

class HaySackPlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles using hay sack on bronze spear.
         */

        onUseWith(IntType.ITEM, Items.HAY_SACK_6057, Items.BRONZE_SPEAR_1237) { player, used, with ->
            val success = inventoryTransaction(player) {
                removeFromSlot(with.asItem())
                replaceItem(used.asItem(), Item(Items.HAY_SACK_6058))
            }
            if (success) {
                sendMessage(player, "You stick the bronze spear through the hay sack.")
            }
            return@onUseWith true
        }
    }
}
