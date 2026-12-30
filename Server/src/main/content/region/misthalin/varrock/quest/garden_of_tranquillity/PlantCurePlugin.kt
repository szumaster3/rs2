package content.region.misthalin.varrock.quest.garden_of_tranquillity

import core.api.addItemOrDrop
import core.api.sendMessage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.Items

class PlantCurePlugin : InteractionListener {
    override fun defineListeners() {
        onUseWith(IntType.ITEM, Items.PLANT_CURE_6036, Items.RUNE_DUST_6467) { player, used, with ->
            val usedItem = used.asItem()
            val withItem = with.asItem()
            if (player.inventory.containsItems(usedItem, withItem) && player.inventory.remove(usedItem, withItem)) {
                addItemOrDrop(player, Items.PLANT_CURE_6468, 1)
                sendMessage(player, "You mix the rune dust into the plant cure.")
            }
            return@onUseWith true
        }
    }
}
