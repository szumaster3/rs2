package content.global.plugins.inter.with_item

import core.api.addItem
import core.api.removeItem
import core.api.replaceSlot
import core.api.sendItemDialogue
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.item.Item
import shared.consts.Items

class HangoverCureListener : InteractionListener {

    override fun defineListeners() {
        onUseWith(IntType.ITEM, CHOCOLATE_DUST, BUCKET_OF_MILK) { player, _, _ ->
            if(hasLevelDyn(player, Skills.COOKING, 4)){
                if(removeItem(player, CHOCOLATE_DUST) and removeItem(player, BUCKET_OF_MILK)){
                    addItem(player, CHOCOLATE_MILK)
                    sendItemDialogue(player, CHOCOLATE_MILK, "You mix the chocolate into the bucket.")
                }
            }
            else {
                sendDialogue(player, "You need a Cooking level of at least 4 to make chocolate milk.")
            }
            return@onUseWith true
        }
        /*
         * Handles creating hangover cure.
         */

        onUseWith(IntType.ITEM, Items.SNAPE_GRASS_231, Items.CHOCOLATEY_MILK_1977) { player, used, with ->
            if (removeItem(player, used.asItem()) && removeItem(player, with.asItem())) {
                sendItemDialogue(player, Items.HANGOVER_CURE_1504, "You mix the snape grass into the bucket.")
                replaceSlot(player, with.asItem().slot, Item(Items.HANGOVER_CURE_1504, 1))
                return@onUseWith true
            }
            return@onUseWith false
        }
    }
}
