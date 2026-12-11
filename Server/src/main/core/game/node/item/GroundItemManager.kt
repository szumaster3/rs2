package core.game.node.item

import core.game.bots.AIRepository
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.update.flag.chunk.ItemUpdateFlag
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.BuildItemContext

/**
 * Registers ground items and processes their reveal and expiry ticks.
 *
 * @author Emperor
 */
class GroundItemManager {
    companion object {
        private val groundItems = ArrayList<GroundItem>(20)

        @JvmStatic
        fun create(item: Item, location: Location?): GroundItem = create(GroundItem(item, location, null))

        @JvmStatic
        fun create(item: Item, location: Location?, playerUid: Int, ticks: Int): GroundItem =
            create(GroundItem(item, location, playerUid, ticks))

        @JvmStatic
        fun create(item: Item, player: Player?): GroundItem = create(GroundItem(item, player?.location, player))

        @JvmStatic
        fun create(item: Item, location: Location?, player: Player?): GroundItem =
            create(GroundItem(item, location, player))

        @JvmStatic
        fun create(items: Array<out Item>, location: Location?, player: Player?) {
            for (item in items) create(GroundItem(item, location, player))
        }

        @JvmStatic
        fun create(item: GroundItem): GroundItem {
            if (!item.definition.isTradeable) item.isRemainPrivate = true
            if (item.dropper != null && item.hasItemPlugin()) {
                item.plugin.remove(item.dropper!!, item, ItemPlugin.DROP)
            }
            item.isRemoved = false
            item.isRevealPending = item.isPrivate
            RegionManager.getRegionPlane(item.location).add(item)
            groundItems.add(item)
            if (item.dropper?.isArtificial == true) AIRepository.addItem(item)
            return item
        }

        @JvmStatic
        fun destroy(item: GroundItem?): GroundItem? {
            if (item == null) return null
            groundItems.remove(item)
            AIRepository.removeItem(item)
            RegionManager.getRegionPlane(item.location).remove(item)
            if (item.isAutoSpawn) item.respawn()
            return item
        }

        @JvmStatic
        fun get(itemId: Int, location: Location, player: Player?): GroundItem? =
            RegionManager.getRegionPlane(location).getItem(itemId, location, player)

        @JvmStatic
        fun increase(item: Item, location: Location, player: Player?): GroundItem {
            val ground = get(item.id, location, player)
            if (ground == null || !ground.droppedBy(player!!) || !ground.isPrivate || ground.isRemoved) {
                return create(item, location, player)
            }
            val oldAmount = ground.amount
            ground.amount = oldAmount + item.amount
            PacketRepository.send(Encoders578.UPDATE_GROUND_ITEM_AMOUNT, BuildItemContext(player, ground, oldAmount))
            return ground
        }

        @JvmStatic
        fun pulse() {
            for (item in groundItems.toTypedArray()) {
                if (item.isAutoSpawn) continue
                if (!item.isActive) {
                    groundItems.remove(item)
                    AIRepository.removeItem(item)
                    if (!item.isRemoved) RegionManager.getRegionPlane(item.location).remove(item)
                } else if (item.isRevealPending && !item.isPrivate && !item.isRemoved) {
                    item.isRevealPending = false
                    RegionManager.getRegionChunk(item.location).flag(ItemUpdateFlag(item, ItemUpdateFlag.REVEAL_TYPE))
                }
            }
        }

        @JvmStatic
        fun getItems(): MutableList<GroundItem> = groundItems
    }
}
