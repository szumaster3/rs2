package content.global.skill.herblore

import core.api.inventoryTransaction
import core.api.replaceItem
import core.api.inInventory
import core.api.sendMessage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.item.Item
import shared.consts.Items

class CoconutProcessingPlugin : InteractionListener {
    override fun defineListeners() {

        /*
         * Handles smash the coconut with hammer.
         */

        onUseWith(IntType.ITEM, Items.COCONUT_5974, Items.HAMMER_2347) { player, coconut, _ ->
            if (inInventory(player, Items.HAMMER_2347) &&
                replaceItem(player, coconut.asItem(), Item(Items.COCONUT_5976))
            ) {
                sendMessage(player, "You crush the coconut with a hammer.")
            }
            return@onUseWith true
        }

        /*
         * Handles pour the smashed coconut piece into vial.
         */

        onUseWith(IntType.ITEM, Items.COCONUT_5976, Items.VIAL_229) { player, coconut, vial ->
            val success = inventoryTransaction(player) {
                replaceItem(coconut.asItem(), Item(Items.COCONUT_SHELL_5978))
                replaceItem(vial.asItem(), Item(Items.COCONUT_MILK_5935))
            }
            if (success) {
                sendMessage(player, "You overturn the coconut into a vial.")
            }
            return@onUseWith true
        }
    }
}
