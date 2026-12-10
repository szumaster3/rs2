package content.global.skill.fletching.grapple

import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.*

class GrappleListener : InteractionListener {
    override fun defineListeners() {
        /*
         * Handles creating mithril grapple base by attaching mithril bolts to grapple tips.
         */

        onUseWith(IntType.ITEM, Items.MITHRIL_BOLTS_9142, Items.MITH_GRAPPLE_TIP_9416) { player, used, with ->
            if (getStatLevel(player, Skills.FLETCHING) < 59) {
                sendMessage(player, "You need a Fletching level of 59 to make this.")
                return@onUseWith true
            }

            if (inInventory(player, Items.MITHRIL_BOLTS_9142, 1) &&
                inInventory(player, Items.MITH_GRAPPLE_TIP_9416, 1) &&
                removeItem(player, Item(Items.MITHRIL_BOLTS_9142, 1)) &&
                removeItem(player, Item(Items.MITH_GRAPPLE_TIP_9416, 1))
            ) {
                addItem(player, Items.MITH_GRAPPLE_9418, 1)
                sendMessage(player, "You attach the grapple tip to the bolt.")
            } else {
                sendMessage(player, "You don't have the required items.")
            }
            return@onUseWith true
        }

        /*
         * Handles attaching a rope to a mithril grapple base to create a mithril grapple.
         */

        onUseWith(IntType.ITEM, Items.ROPE_954, Items.MITH_GRAPPLE_9418) { player, used, with ->
            if (getStatLevel(player, Skills.FLETCHING) < 59) {
                sendMessage(player, "You need a Fletching level of 59 to make this.")
                return@onUseWith true
            }

            if (inInventory(player, Items.ROPE_954, 1) &&
                inInventory(player, Items.MITH_GRAPPLE_9418, 1) &&
                removeItem(player, Item(Items.ROPE_954, 1)) &&
                removeItem(player, Item(Items.MITH_GRAPPLE_9418, 1))
            ) {
                addItem(player, Items.MITH_GRAPPLE_9419, 1)
                sendMessage(player, "You tie the rope to the grapple.")
            } else {
                sendMessage(player, "You don't have the required items.")
            }
            return@onUseWith true
        }
    }
}
