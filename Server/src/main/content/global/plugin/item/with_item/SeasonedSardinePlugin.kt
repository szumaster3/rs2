package content.global.plugin.item.with_item

import core.api.inventoryTransaction
import core.api.sendDialogue
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.Items

/**
 * @author 'Vexia
 */
class SeasonedSardinePlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles creating the doogle sardine (Gertrude's cat quest).
         */

        onUseWith(IntType.ITEM, Items.RAW_SARDINE_327, Items.DOOGLE_LEAVES_1573) { player, used, with ->
            val success = inventoryTransaction(player) {
                removeFromSlot(used.asItem())
                removeFromSlot(with.asItem())
                addItem(Items.DOOGLE_SARDINE_1552)
            }
            if (success) {
                sendDialogue(player, "You rub the doogle leaves over the sardine.")
            }
            return@onUseWith true
        }
    }
}
