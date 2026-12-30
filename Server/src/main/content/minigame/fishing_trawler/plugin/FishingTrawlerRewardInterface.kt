package content.minigame.fishing_trawler.plugin

import core.api.sendMessage
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation

/**
 * Represents the Fishing trawler reward interface.
 * https://youtu.be/7My3i0ewdtM?si=5ci64SSI_ePYRdPw&t=525
 */
class FishingTrawlerRewardInterface : InterfaceListener {

    override fun defineInterfaceListeners() {
        onOpen(FishingTrawlerContainer.INTERFACE_ID) { player, _ ->
            player.impactHandler.disabledTicks = 15
            return@onOpen true
        }

        /*
         * Handles close and drop items.
         */

        onClose(FishingTrawlerContainer.INTERFACE_ID) { player, _ ->
            val container = player.getAttribute<FishingTrawlerContainer>("ft-container")
            if (container != null) {
                val hasRemaining = !container.isEmpty
                container.close()
                player.removeAttribute("ft-container")
                if (hasRemaining) {
                    sendMessage(player, core.tools.RED + "The remaining items have been dropped on the ground!")
                }
            }
            return@onClose true
        }

        /*
         * Handles withdraw for buttons.
         */

        onNative(FishingTrawlerContainer.INTERFACE_ID, FishingTrawlerContainer.CONTAINER_CHILD) { player, _, operation, _, slot, itemId ->
            val container = player.getAttribute<FishingTrawlerContainer>("ft-container") ?: return@onNative true
            val item = container[slot] ?: return@onNative true
            if (container.isClosed || item.id != itemId) return@onNative true

            when (operation) {
                InterfaceOperation.OP1 -> container.withdraw(slot, 1)
                InterfaceOperation.OP2 -> container.withdraw(slot, item.amount)
                InterfaceOperation.OP10 -> sendMessage(player, item.definition.examine)
            }

            return@onNative true
        }
    }
}