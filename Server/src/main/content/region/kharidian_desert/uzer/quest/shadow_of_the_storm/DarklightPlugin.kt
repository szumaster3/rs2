package content.region.kharidian_desert.uzer.quest.shadow_of_the_storm

import core.api.inventoryTransaction
import content.data.Quests

import core.api.hasRequirement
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
            return@onUseWith inventoryTransaction(player) {
                removeFromSlot(ink)
                replaceItem(sword, Item(Items.DARKLIGHT_6746))
            }
        }
    }
}
