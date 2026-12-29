package content.global.plugin.item.with_item

import core.api.inventoryTransaction
import core.api.sendItemDialogue
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.item.Item
import shared.consts.Items

class HangoverCureListener : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles creating hangover cure.
         */

        onUseWith(IntType.ITEM, Items.SNAPE_GRASS_231, Items.CHOCOLATEY_MILK_1977) { player, used, with ->
            val success = inventoryTransaction(player) {
                removeFromSlot(used.asItem())
                replaceItem(with.asItem(), Item(Items.HANGOVER_CURE_1504, 1))
            }
            if (success) {
                sendItemDialogue(player, Items.HANGOVER_CURE_1504, "You mix the snape grass into the bucket.")
                return@onUseWith true
            }
            return@onUseWith false
        }
    }
}
