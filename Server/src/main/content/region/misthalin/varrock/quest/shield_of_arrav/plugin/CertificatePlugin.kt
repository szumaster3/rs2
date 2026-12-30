package content.region.misthalin.varrock.quest.shield_of_arrav.plugin

import core.api.addItemOrDrop
import core.api.freeSlots
import core.api.sendMessage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.item.Item
import shared.consts.Items

/**
 * @author 'Vexia
 */
class CertificatePlugin: InteractionListener {

    override fun defineListeners() {

        /*
         * Handles combining two half-certificates into a full certificate.
         */

        onUseWith(IntType.ITEM, Items.HALF_CERTIFICATE_11173, Items.HALF_CERTIFICATE_11174) { player, used, with ->
            val first = used.asItem()
            val second = with.asItem()
            val inventory = player.inventory
            if (inventory[first.slot] !== first || inventory[second.slot] !== second) return@onUseWith true
            if (first.amount > 1 && second.amount > 1 && freeSlots(player) == 0) {
                sendMessage(player, "You don't have enough room for the certificate.")
                return@onUseWith true
            }
            if (!inventory.remove(Item(first.id), first.slot, false)) return@onUseWith true
            if (!inventory.remove(Item(second.id), second.slot, false)) {
                addItemOrDrop(player, first.id)
            } else {
                addItemOrDrop(player, Items.CERTIFICATE_769)
            }
            inventory.update()
            return@onUseWith true
        }
    }
}
