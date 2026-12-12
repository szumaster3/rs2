package content.global.plugins.iface

import core.api.*
import core.game.interaction.InterfaceListener
import core.game.interaction.QueueStrength
import core.game.node.item.Item
import shared.consts.Animations
import shared.consts.Components
import shared.consts.Graphics
import shared.consts.Items

class SnowGlobeInterface : InterfaceListener {

    override fun defineInterfaceListeners() {
        onClose(Components.XMAS07_SNOWGLOBE_659) { player, _ ->
            if (!inInventory(player, Items.SNOW_GLOBE_11949)) return@onClose true
            animate(player, Animations.XMAS07_SNOWGLOBE_PUT_AWAY_7538)
            queueScript(player, 1, QueueStrength.WEAK) {
                visualize(player, Animations.XMAS_07_PLAYER_STOMPING_SNOW_7528, Graphics.XMAS_07_PLAYER_SNOWFALL_1284)
                val space = freeSlots(player)
                if (space > 0) player.inventory.add(Item(Items.SNOWBALL_11951, space))
                return@queueScript stopExecuting(player)
            }
            true
        }
    }
}