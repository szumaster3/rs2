package content.global.plugins.inter.with_item

import core.api.addItem
import core.api.isInInventorySlot
import core.api.removeItemFromSlot
import core.api.replaceSlot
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
            if (isInInventorySlot(player, with.asItem()) && removeItemFromSlot(player, used.asItem())) {
                sendItemDialogue(player, Items.HANGOVER_CURE_1504, "You mix the snape grass into the bucket.")
                replaceSlot(player, with.asItem().slot, Item(Items.HANGOVER_CURE_1504, 1))
                return@onUseWith true
            }
            return@onUseWith false
        }
    }
}
