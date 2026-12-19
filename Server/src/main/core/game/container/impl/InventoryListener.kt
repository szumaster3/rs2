package core.game.container.impl

import content.global.skill.construction.decoration.bookcase.BookcaseInterface
import content.global.skill.summoning.SummoningPouch
import core.api.ContainerListener
import core.game.container.Container
import core.game.container.ContainerEvent
import core.game.node.entity.player.Player
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.ContainerContext
import shared.consts.Components

/**
 * Synchronizes inventory changes with the client and the player's state.
 *
 * @author Emperor
 */
class InventoryListener(private val player: Player) : ContainerListener {
    private fun updatePlayerState(container: Container) {
        player.settings.updateWeight()

        val familiarManager = player.familiarManager
        val previous = familiarManager.isHasPouch
        val hasPouch = container.toArray().any { it != null && SummoningPouch.get(it.id) != null }
        familiarManager.isHasPouch = hasPouch
        if (previous != hasPouch) player.appearance.sync()
    }

    override fun refresh(container: Container?) {
        requireNotNull(container)
        PacketRepository.send(
            Encoders578.CONTAINER_PACKET,
            ContainerContext(player, Components.INVENTORY_149, 0, INVENTORY_KEY, container, false)
        )
        BookcaseInterface.recordDiscoveredBooks(player, container.toArray())
        updatePlayerState(container)
    }

    override fun update(container: Container?, event: ContainerEvent?) {
        requireNotNull(container)
        requireNotNull(event)
        if (event.isClear) {
            refresh(container)
            return
        }
        PacketRepository.send(
            Encoders578.CONTAINER_PACKET,
            ContainerContext(player, Components.INVENTORY_149, 0, INVENTORY_KEY, event.items, false, *event.slots)
        )
        BookcaseInterface.recordDiscoveredBooks(player, event.items)
        updatePlayerState(container)
    }

    private companion object {
        const val INVENTORY_KEY = 93
    }
}
