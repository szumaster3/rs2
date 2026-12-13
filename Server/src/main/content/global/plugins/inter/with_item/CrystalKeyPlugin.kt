package content.global.plugins.inter.with_item

import core.api.addItem
import core.api.isInInventorySlot
import core.api.removeItemFromSlot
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
            if (isInInventorySlot(player, with.asItem()) && removeItemFromSlot(player, used.asItem()) &&
                removeItemFromSlot(player, with.asItem())) {
                addItem(player, Items.CRYSTAL_KEY_989)
                sendMessage(player, "You join the two halves of the key together.")
                return@onUseWith true
            }
            return@onUseWith false
        }
    }
}
