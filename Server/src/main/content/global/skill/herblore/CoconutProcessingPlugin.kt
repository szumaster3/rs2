package content.global.skill.herblore

import core.api.InventoryChanges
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
            val changes = InventoryChanges(player)
            if (inInventory(player, Items.HAMMER_2347) &&
                changes.replaceItem(coconut.asItem(), Item(Items.COCONUT_5976)) && changes.commit()
            ) {
                sendMessage(player, "You crush the coconut with a hammer.")
            }
            return@onUseWith true
        }

        /*
         * Handles pour the smashed coconut piece into vial.
         */

        onUseWith(IntType.ITEM, Items.COCONUT_5976, Items.VIAL_229) { player, coconut, vial ->
            val changes = InventoryChanges(player)
            if (changes.replaceItem(coconut.asItem(), Item(Items.COCONUT_SHELL_5978)) &&
                changes.replaceItem(vial.asItem(), Item(Items.COCONUT_MILK_5935)) && changes.commit()
            ) {
                sendMessage(player, "You overturn the coconut into a vial.")
            }
            return@onUseWith true
        }
    }
}
