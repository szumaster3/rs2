package content.region.kandarin.gnome_stronghold.quest.eyes_of_glouphrie

import core.api.inventoryTransaction
import core.api.sendMessage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.Items

class MagicGluePlugin : InteractionListener {

    override fun defineListeners() {
        onUseWith(IntType.ITEM, Items.GROUND_MUD_RUNES_9594, Items.BUCKET_OF_SAP_4687) { player, used, with ->
            val usedItem = used.asItem()
            val withItem = with.asItem()
            val success = inventoryTransaction(player) {
                removeFromSlot(usedItem)
                removeFromSlot(withItem)
                addItem(Items.MAGIC_GLUE_9592)
            }
            if (success) {
                sendMessage(player, "You mix the mud rune powder into the tree sap. It looks sticky.")
            }
            return@onUseWith true
        }
    }
}