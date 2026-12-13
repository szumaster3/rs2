package content.global.plugins.inter.with_item

import core.api.isInInventorySlot
import core.api.removeItemFromSlot
import core.api.replaceSlot
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.item.Item
import shared.consts.Items

class DesertDisguisePlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles creating the Desert Disguise.
         */

        onUseWith(IntType.ITEM, Items.KARIDIAN_HEADPIECE_4591, Items.FAKE_BEARD_4593) { player, used, with ->
            if (isInInventorySlot(player, used.asItem()) && removeItemFromSlot(player, with.asItem())) {
                replaceSlot(player, used.asItem().slot, Item(Items.DESERT_DISGUISE_4611, 1))
                return@onUseWith true
            }
            return@onUseWith false
        }
    }
}
