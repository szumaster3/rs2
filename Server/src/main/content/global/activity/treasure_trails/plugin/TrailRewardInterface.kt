package content.global.activity.treasure_trails.plugin

import core.api.*
import core.game.component.Component
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.ContainerContext
import shared.consts.Components

/**
 * Displays clue and Barrows rewards in the reward container.
 */
class TrailRewardInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onNative(Components.TRAIL_REWARD_364, 4) { player, _, operation, _, slot, itemID ->
            val items = getAttribute(player, REWARD_ITEMS, emptyList<Int>())
            if (operation == InterfaceOperation.OP1 && slot in items.indices && items[slot] == itemID) {
                sendMessage(player, itemDefinition(itemID).examine)
            }
            return@onNative true
        }
        onClose(Components.TRAIL_REWARD_364) { player, _ ->
            removeAttribute(player, REWARD_ITEMS)
            return@onClose true
        }
    }

    companion object {
        private const val REWARD_ITEMS = "trail:reward-items"
        private const val CONTAINER_ID = 141
        private const val CAPACITY = 9

        /**
         * Shows the rewards without modifying the awarded items.
         */
        fun show(player: Player, rewards: List<Item>) {
            if (player.interfaceManager.open(Component(Components.TRAIL_REWARD_364)) == null) return
            val visible = rewards.take(CAPACITY)
            setAttribute(player, REWARD_ITEMS, visible.map { it.id })
            val items = Array<Item?>(CAPACITY) { visible.getOrNull(it) }
            PacketRepository.send(Encoders578.CONTAINER_PACKET, ContainerContext(player, -1, -1, CONTAINER_ID, items, false))
            val settings = IfaceSettingsBuilder().enableOption(0).build()
            sendIfaceSettings(player, settings, 4, Components.TRAIL_REWARD_364, 0, CAPACITY - 1)
            if (rewards.size > CAPACITY) sendMessage(player, "Additional rewards are not shown in the reward interface.")
        }
    }
}
