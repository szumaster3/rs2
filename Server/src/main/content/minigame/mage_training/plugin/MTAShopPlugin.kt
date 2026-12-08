package content.minigame.mage_training.plugin

import core.api.*
import core.game.container.Container
import core.game.container.ContainerType
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.ContainerContext
import shared.consts.Components
import shared.consts.Items

/**
 * Handles the Magic Training Arena (MTA) shop interface logic.
 * @author Vexia (original MTAShop)
 * @author Vexia
 */
class MTAShopPlugin : InterfaceListener {
    private val container = Container(ITEMS.size, ContainerType.SHOP)
    private val viewers: MutableList<Player> = ArrayList(100)

    init {
        container.add(*ITEMS)
        Pulser.submit(
            object : Pulse(100) {
                override fun pulse(): Boolean {
                    for (item in container.toArray()) {
                        if (item == null) continue
                        if (item.amount < 100) {
                            item.amount += 1
                        }
                    }
                    update()
                    return false
                }
            }
        )
    }

    /**
     * Updates the shop display for all active viewers.
     */
    private fun update() {
        for (player in viewers) {
            if (player.isActive) sendStock(player)
        }
    }

    private fun sendStock(player: Player) {
        PacketRepository.send(Encoders578.CONTAINER_PACKET, ContainerContext(player, -1, -1, STOCK_INV, container, false))
    }

    /**
     * Handles the purchase of an item by a player.
     */
    fun buy(player: Player, item: Item, slot: Int) {
        val prices = PRICES.getOrNull(slot) ?: return

        if (item.id == Items.ARENA_BOOK_6891) {
            if (!removeItem(player, Item(Items.COINS_995, 200))) {
                sendMessage(player, "You don't have enough coins.")
            } else {
                addItem(player, Items.ARENA_BOOK_6891)
            }
            return
        }

        if (item.amount < 1) {
            sendMessage(player, "The shop has run out of stock.")
            return
        }

        val purchaseItem = Item(item.id, 1)

        if (!hasSpaceFor(player, purchaseItem)) {
            sendMessage(player, "You don't have enough inventory space.")
            return
        }

        for (i in prices.indices) {
            if (MTAZone.getPoints(player, i) < prices[i]) {
                sendMessage(player, "You cannot afford that item.")
                return
            }
        }

        if (item.id == Items.BONES_TO_PEACHES_6926 && player.getSavedData().activityData.unlockBoneToPeachSpell) {
            sendMessage(player, "You already unlocked that spell.")
            return
        }

        var itemToRemove: ContainerisedItem? = null
        if (slot in 1..3) {
            val required = ITEMS[slot - 1]
            itemToRemove = hasAnItem(player, required.id)
            if (!itemToRemove.exists() && !player.hasItem(Item(Items.MASTER_WAND_6914, 1))) {
                sendMessage(player, "You don't have the required wand to buy this upgrade.")
                return
            }
        }

        if (container.getAmount(purchaseItem) - 1 <= 0) {
            container[slot].amount = 0
        } else {
            container.remove(purchaseItem)
        }

        if (item.id == Items.BONES_TO_PEACHES_6926) {
            player.getSavedData().activityData.unlockBoneToPeachSpell = true
            sendDialogue(player, "The Guardian teaches you how to use the Bones to Peaches spell!")
        } else {
            if (itemToRemove == null || itemToRemove.remove()) {
                player.inventory.add(purchaseItem)
            }
        }

        for (i in prices.indices) {
            MTAZone.decrementPoints(player, i, prices[i])
        }
        MTAZone.updatePoints(player)
        update()
    }

    /**
     * Displays the value (cost) of an item to the player.
     */
    fun value(player: Player, item: Item, slot: Int) {
        val prices = PRICES.getOrNull(slot) ?: return

        if (item.id != Items.ARENA_BOOK_6891) {
            sendMessage(player, "The ${item.name} costs ${prices[0]} Telekinetic, ${prices[1]} Alchemist,")
            sendMessage(player, "${prices[2]} Enchantment and ${prices[3]} Graveyard Pizazz Points.")
        } else {
            sendMessage(player, "The arena book costs 200 gold coins.")
        }
    }

    override fun defineInterfaceListeners() {
        onOpen(Components.MAGICTRAINING_SHOP_197) { player, component ->
            viewers.add(player)
            Pulser.submit(
                object : Pulse(1, player) {
                    override fun pulse(): Boolean {
                        if (player.interfaceManager.getComponent(Components.MAGICTRAINING_SHOP_197) !== component) return true
                        val settings = IfaceSettingsBuilder().enableOption(InterfaceOperation.OP1)
                            .enableOption(InterfaceOperation.OP2).enableOption(InterfaceOperation.OP10).build()
                        player.packetDispatch.sendIfaceSettings(settings, STOCK_LAYER, Components.MAGICTRAINING_SHOP_197,
                            0, container.capacity() - 1)
                        sendStock(player)
                        MTAZone.updatePoints(player)
                        return true
                    }
                }
            )
            return@onOpen true
        }

        onClose(Components.MAGICTRAINING_SHOP_197) { player, _ ->
            viewers.remove(player)
            return@onClose true
        }

        onNative(Components.MAGICTRAINING_SHOP_197, STOCK_LAYER) { player, _, operation, _, slot, itemId ->
            val item = container[slot] ?: return@onNative true
            if (item.id != itemId) return@onNative true
            when (operation) {
                InterfaceOperation.OP1 -> value(player, item, slot)
                InterfaceOperation.OP2 -> buy(player, item, slot)
                InterfaceOperation.OP10 -> sendMessage(player, item.definition.examine)
            }
            return@onNative true
        }
    }

    companion object {
        private const val STOCK_LAYER = 16
        private const val STOCK_INV = 347

        @JvmStatic
        val ITEMS = arrayOf(
            Item(Items.BEGINNER_WAND_6908, 100),
            Item(Items.APPRENTICE_WAND_6910, 100),
            Item(Items.TEACHER_WAND_6912, 100),
            Item(Items.MASTER_WAND_6914, 100),
            Item(Items.INFINITY_TOP_6916, 100),
            Item(Items.INFINITY_HAT_6918, 100),
            Item(Items.INFINITY_BOOTS_6920, 100),
            Item(Items.INFINITY_GLOVES_6922, 100),
            Item(Items.INFINITY_BOTTOMS_6924, 100),
            Item(Items.MAGES_BOOK_6889, 100),
            Item(Items.BONES_TO_PEACHES_6926, 100),
            Item(Items.BATTLESTAFF_1391, 100),
            Item(Items.MIST_RUNE_4695, 100),
            Item(Items.DUST_RUNE_4696, 100),
            Item(Items.SMOKE_RUNE_4697, 100),
            Item(Items.MUD_RUNE_4698, 100),
            Item(Items.STEAM_RUNE_4694, 100),
            Item(Items.LAVA_RUNE_4699, 100),
            Item(Items.COSMIC_RUNE_564, 100),
            Item(Items.CHAOS_RUNE_562, 100),
            Item(Items.NATURE_RUNE_561, 100),
            Item(Items.DEATH_RUNE_560, 100),
            Item(Items.LAW_RUNE_563, 100),
            Item(Items.SOUL_RUNE_566, 100),
            Item(Items.BLOOD_RUNE_565, 100),
            Item(Items.ARENA_BOOK_6891, 1),
        )

        @JvmStatic
        val PRICES = arrayOf(
            intArrayOf(30, 30, 300, 30),
            intArrayOf(60, 60, 600, 60),
            intArrayOf(150, 200, 1500, 150),
            intArrayOf(240, 240, 2400, 240),
            intArrayOf(400, 450, 4000, 400),
            intArrayOf(350, 400, 3000, 350),
            intArrayOf(120, 120, 1200, 120),
            intArrayOf(175, 225, 1500, 175),
            intArrayOf(450, 500, 5000, 450),
            intArrayOf(500, 550, 6000, 500),
            intArrayOf(200, 300, 2000, 200),
            intArrayOf(1, 2, 20, 2),
            intArrayOf(1, 1, 15, 1),
            intArrayOf(1, 1, 15, 1),
            intArrayOf(1, 1, 15, 1),
            intArrayOf(1, 1, 15, 1),
            intArrayOf(1, 1, 15, 1),
            intArrayOf(1, 1, 15, 1),
            intArrayOf(0, 0, 5, 0),
            intArrayOf(0, 1, 5, 1),
            intArrayOf(0, 1, 0, 1),
            intArrayOf(2, 1, 20, 1),
            intArrayOf(2, 0, 0, 0),
            intArrayOf(2, 2, 25, 2),
            intArrayOf(2, 2, 25, 2),
            intArrayOf(0, 0, 0, 0),
        )
    }
}
