package content.region.tirannwn.isafdar.plugin

import core.api.addItem
import core.api.inInventory
import core.api.sendMessage
import core.api.teleport
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.link.TeleportManager
import core.game.world.map.Location
import shared.consts.Items
import shared.consts.Scenery

/**
 * @author Sir Kermit (original IsafdarListeners)
 */
class IsafdarPlugin: InteractionListener {
    override fun defineListeners() {
        on(Scenery.CAVE_ENTRANCE_4006, IntType.SCENERY, "enter") { player, _ ->
            teleport(player, Location(2314, 9624, 0), TeleportManager.TeleportType.INSTANT)
            return@on true
        }

        on(Scenery.CAVE_EXIT_4007, IntType.SCENERY, "exit") { player, _ ->
            teleport(player, Location(2312, 3217, 0), TeleportManager.TeleportType.INSTANT)
            return@on true
        }

        on(Scenery.BOOKCASE_8752, IntType.SCENERY, "search") { player, _ ->
            sendMessage(player, "You search the bookshelves...")
            if (!inInventory(player, Items.PRIFDDINAS_HISTORY_6073)) {
                if (addItem(player, Items.PRIFDDINAS_HISTORY_6073)) {
                    sendMessage(player, "and find a book named 'Prifddinas History'.", 1)
                } else {
                    sendMessage(player, "You don't have enough room in your inventory.", 1)
                }
            } else {
                sendMessage(player, "You don't find anything interesting.", 1)
            }
            return@on true
        }
    }
}
