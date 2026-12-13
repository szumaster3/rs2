package content.global.plugins.inter.with_scenery

import core.api.isInInventorySlot
import core.api.replaceSlot
import core.api.sendMessage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.item.Item
import shared.consts.Items
import shared.consts.Scenery

class SackOnHayPlugin : InteractionListener {

    companion object {
        private val hayScenery = intArrayOf(Scenery.HAY_BALE_36892, Scenery.HAY_BALES_36894, Scenery.HAY_BALES_36896, Scenery.HAYSTACK_300, Scenery.HAY_BALES_34593, Scenery.HAY_BALES_298, Scenery.HAY_BALES_299)
    }

    override fun defineListeners() {

        /*
         * Handles use empty sack on hay.
         */

        onUseWith(IntType.SCENERY, Items.EMPTY_SACK_5418, *hayScenery) { player, used, _ ->
            val sack = used.asItem()
            if (isInInventorySlot(player, sack)) {
                replaceSlot(player, sack.slot, Item(Items.HAY_SACK_6057))
                sendMessage(player, "You fill the sack with hay.")
            }
            return@onUseWith true
        }
    }
}
