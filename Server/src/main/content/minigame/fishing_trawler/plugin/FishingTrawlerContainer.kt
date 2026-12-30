package content.minigame.fishing_trawler.plugin

import core.api.ContainerListener
import core.api.IfaceSettingsBuilder
import core.api.unnote
import core.game.container.Container
import core.game.container.ContainerEvent
import core.game.container.ContainerType
import core.game.container.SortType
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.ContainerContext
import shared.consts.Components

/**
 * Represents the Fishing Trawler reward container.
 */
class FishingTrawlerContainer(val player: Player) :
    Container(CONTAINER_SIZE, ContainerType.ALWAYS_STACK, SortType.ID) {

    var isClosed = false
    var rewardListener: RewardListener? = null

    init {
        listeners.add(RewardListener().also { rewardListener = it })
    }

    /**
     * Opens the reward interface
     */
    fun open() {
        if (player.interfaceManager.openComponent(INTERFACE_ID) == null) return
        for (item in TrawlerLoot.claimCatch(player)) {
            add(item)
        }

        player.setAttribute("ft-container", this)
        val settings = IfaceSettingsBuilder()
            .enableOptions(InterfaceOperation.OP1, InterfaceOperation.OP2, InterfaceOperation.OP10)
            .setInterfaceEventsDepth(1).build()
        player.packetDispatch.sendIfaceSettings(settings, CONTAINER_CHILD, INTERFACE_ID, 0, CONTAINER_SIZE - 1)
        refresh()
    }

    /**
     * Withdraw item from the container.
     *
     * @param slot The slot index.
     * @param amount The item amount.
     */
    fun withdraw(slot: Int, amount: Int) {
        val item = get(slot) ?: return
        if (isClosed) return
        val take = amount.coerceAtMost(item.amount)
        if (take < 1) return
        val count = take.coerceAtMost(player.inventory.getMaximumAdd(item))
        if (count > 0) {
            val removing = Item(item.id, count)
            if (remove(removing, slot, true) && !player.inventory.add(removing)) {
                add(removing)
            }
        }
        if (count < take) {
            player.sendMessage("You don't have enough inventory space for all of that.")
        }

        shift()
    }

    /**
     * Sends the entire selected catch stack to the bank.
     */
    fun depositToBank(slot: Int, itemId: Int) {
        if (isClosed) return
        val item = get(slot)
        if (item == null || item.id != itemId || item.amount <= 0) {
            refresh()
            return
        }

        val bank = player.bank
        val deposit = unnote(item)
        if (!bank.canAdd(deposit)) {
            player.sendMessage("You can't bank that item.")
            refresh()
            return
        }
        if (!bank.hasSpaceFor(deposit) || bank.getAddSlot(deposit) == -1) {
            player.sendMessage("There is not enough space left in your bank.")
            refresh()
            return
        }

        if (!remove(item, slot, false)) {
            refresh()
            return
        }
        if (!bank.add(deposit)) {
            replace(item, slot, false)
            refresh()
            return
        }
        // The drag-complete script hides the source child until the inventory is rebuilt.
        refresh()
    }

    /**
     * Closes the container.
     */
    fun close() {
        if (isClosed) return
        isClosed = true
        dropAllRemainingItems()
        clear()
        player.packetDispatch.deleteClientContainer(CONTAINER_ID, false)
    }

    /**
     * Handles drop for all remaining items on the ground.
     */
    private fun dropAllRemainingItems() {
        for (slot in 0 until CONTAINER_SIZE) {
            val item = get(slot) ?: continue

            if (item.definition.isStackable) {
                GroundItemManager.create(item, player.location, player)
            } else {
                repeat(item.amount) {
                    GroundItemManager.create(Item(item.id, 1), player.location, player)
                }
            }

            remove(item, slot, true)
        }
    }

    inner class RewardListener : ContainerListener {
        override fun update(c: Container?, event: ContainerEvent?) {
            refresh(c)
        }

        override fun refresh(c: Container?) {
            if (c == null || isClosed || player.getAttribute<FishingTrawlerContainer>("ft-container") !== this@FishingTrawlerContainer) return
            PacketRepository.send(
                Encoders578.CONTAINER_PACKET,
                ContainerContext(player, INTERFACE_ID, CONTAINER_CHILD, CONTAINER_ID, c.toArray(), false)
            )
        }
    }

    companion object {
        /**
         * The fishing trawler reward interface id.
         */
        const val INTERFACE_ID = Components.TRAWLER_REWARD_367

        /**
         * The native reward grid component.
         */
        const val CONTAINER_CHILD = 18

        const val BANK_MODEL_CHILD = 15
        const val BANK_TEXT_CHILD = 16

        /**
         * The inventory read by trawler_reward_setup.
         */
        private const val CONTAINER_ID = 0

        /**
         * The size of the container.
         */
        const val CONTAINER_SIZE = 40
    }
}
