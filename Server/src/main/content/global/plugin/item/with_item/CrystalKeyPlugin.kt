package content.global.plugin.item.with_item

import core.api.inventoryTransaction
import core.api.sendMessage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.Items

/**
 * @author Byte (original CrystalKeyCreateListener)
 */
class CrystalKeyPlugin: InteractionListener {

    override fun defineListeners() {

        /*
         * Handles creating the crystal key.
         */

        onUseWith(IntType.ITEM, Items.LOOP_HALF_OF_A_KEY_987, Items.TOOTH_HALF_OF_A_KEY_985) { player, used, with ->
            val success = inventoryTransaction(player) {
                removeFromSlot(used.asItem())
                removeFromSlot(with.asItem())
                addItem(Items.CRYSTAL_KEY_989)
            }
            if (success) {
                sendMessage(player, "You join the two halves of the key together.")
                return@onUseWith true
            }
            return@onUseWith false
        }
    }
}
