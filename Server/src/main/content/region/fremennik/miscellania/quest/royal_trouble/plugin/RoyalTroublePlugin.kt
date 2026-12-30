package content.region.fremennik.miscellania.quest.royal_trouble.plugin

import core.api.addItem
import core.api.inInventory
import core.api.replaceSlot
import core.game.node.item.Item
import core.api.sendMessage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.Items
import shared.consts.Scenery

class RoyalTroublePlugin : InteractionListener {
    private val fires = intArrayOf(
        Scenery.FIRE_REMAINS_15206, Scenery.FIRE_REMAINS_15207, Scenery.FIRE_REMAINS_15208,
        Scenery.FIRE_REMAINS_15209, Scenery.FIRE_REMAINS_15210,
    )
    private val diaries = intArrayOf(
        Items.BURNT_DIARY_7961, Items.BURNT_DIARY_7962, Items.BURNT_DIARY_7963,
        Items.BURNT_DIARY_7964, Items.BURNT_DIARY_7965,
    )

    override fun defineListeners() {
        on(fires, IntType.SCENERY, "search") { player, node ->
            val index = fires.indexOf(node.id)
            if (index == 0) {
                if (diaries.any { inInventory(player, it) }) {
                    sendMessage(player, "You search the embers but find nothing.")
                } else if (addItem(player, diaries[0])) {
                    sendMessage(player, "You find a burnt diary with one page in the embers.")
                }
            } else if (index > 0) {
                val slot = player.inventory.getSlot(Item(diaries[index - 1]))
                if (slot < 0) {
                    sendMessage(player, "You search the embers but find nothing.")
                } else {
                    replaceSlot(player, slot, Item(diaries[index]), true)
                    sendMessage(player, "You find some diary pages in the embers.")
                    sendMessage(player, "You add them to the diary you have.")
                }
            }
            return@on true
        }

        on(Scenery.ROCKS_15213, IntType.SCENERY, "look-at") { player, _ ->
            if (diaries.none { inInventory(player, it) }) {
                sendMessage(player, "I should check the fires I saw earlier in the tunnel.")
            } else {
                sendMessage(player, "You can't reach!")
            }
            return@on true
        }
    }
}
