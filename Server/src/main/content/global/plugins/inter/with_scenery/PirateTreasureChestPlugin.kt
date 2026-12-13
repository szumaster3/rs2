package content.global.plugins.inter.with_scenery

import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.item.Item
import shared.consts.Items
import shared.consts.Scenery
import shared.consts.Sounds

/**
 * @author Byte (original ChestKeyListener)
 */
class PirateTreasureChestPlugin : InteractionListener {
    override fun defineListeners() {

        /*
         * Handles using the chest key (Pirate's Treasure quest).
         */

        onUseWith(IntType.SCENERY, Items.CHEST_KEY_432, Scenery.CHEST_2079) { player, used, with ->
            val key = used.asItem()
            if (!isInInventorySlot(player, key) || !with.isActive || getScenery(with.location) !== with) return@onUseWith true
            replaceSlot(player, key.slot, Item(Items.PIRATE_MESSAGE_433))
            replaceScenery(with.asScenery(), 2080, 3)
            playAudio(player, Sounds.PIRATECHEST_UNLOCK_2308)
            sendMessage(player, "You unlock the chest.")
            sendMessage(player, "All that's in the chest is a message...",1)
            sendMessage(player, "You take the message from the chest.",2)
            return@onUseWith true
        }
    }
}
