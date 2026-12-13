package content.region.desert.uzer.quest.agrith

import content.data.Quests

import core.api.hasRequirement
import core.api.isInInventorySlot
import core.api.removeItemFromSlot
import core.api.replaceSlot
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.item.Item
import shared.consts.Items

class DarklightPlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles use the black dye on silverlight.
         */

        onUseWith(IntType.ITEM, Items.BLACK_MUSHROOM_INK_4622, Items.SILVERLIGHT_2402) { player, used, with ->
            if (!hasRequirement(player, Quests.SHADOW_OF_THE_STORM.questName)) return@onUseWith false
            val ink = used.asItem()
            val sword = with.asItem()
            if (!isInInventorySlot(player, ink) || !isInInventorySlot(player, sword)) return@onUseWith true
            if (removeItemFromSlot(player, ink)) {
                replaceSlot(player, sword.slot, Item(Items.DARKLIGHT_6746))
            }
            return@onUseWith true
        }
    }
}
