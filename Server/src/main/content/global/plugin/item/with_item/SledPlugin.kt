package content.global.plugin.item.with_item

import core.api.*
import core.game.global.action.EquipHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.item.Item
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Sounds

class SledPlugin : InteractionListener {

    override fun defineListeners() {
        /*
         * Handles creating wax.
         */

        onUseWith(IntType.ITEM, Items.SWAMP_TAR_1939, Items.BUCKET_OF_WAX_30) { player, used, with ->
            val itemSlot = with.asItem().slot
            if (!inInventory(player, Items.CAKE_TIN_1887)) {
                sendMessage(player, "You need cake tin to do that.")
                return@onUseWith true
            }
            if (!inInventory(player, with.asItem(), itemSlot)) return@onUseWith true
            val success = inventoryTransaction(player) {
                removeFromSlot(used.asItem())
                removeItem(Items.CAKE_TIN_1887)
                replaceItem(with.asItem(), Item(Items.WAX_4085))
                addItem(Items.BUCKET_1925)
            }
            if (success) {
                sendMessage(player, "You made some sled wax.")
            }
            return@onUseWith true
        }

        /*
         * Handles using wax on sled.
         */

        onUseWith(IntType.ITEM, Items.WAX_4085, Items.SLED_4083) { player, used, with ->
            val waxItem = used.asItem()
            val sledItem = with.asItem()

            if (!inInventory(player, waxItem.id) || !inInventory(player, sledItem.id)) {
                sendMessage(player, "You don't have the required items to do this.")
                return@onUseWith true
            }

            lock(player, 6)
            lockInteractions(player, 6)

            val waxSlot = waxItem.slot
            val sledSlot = sledItem.slot

            if (inInventory(player, waxItem, waxSlot) && inInventory(player, sledItem, sledSlot)) {
                animate(player, Animations.TROLLROMANCE_TOBOGGAN_WAXING_1470)
                playAudio(player, Sounds.WAX_SLED_1871)

                replaceSlot(player, waxSlot, Item(Items.CAKE_TIN_1887))
                replaceSlot(player, sledSlot, Item(Items.SLED_4084))

                sendMessage(player, "You wax the sled. You're now ready to go.")
            }

            return@onUseWith true
        }

        /*
         * Handles ride interaction with sled.
         */

        on(Items.SLED_4084, IntType.ITEM, "ride") { player, node ->
            EquipHandler.handleEquip(player, node.asItem())
            return@on true
        }

        /*
         * Handles equip interaction with the sled.
         */

        onEquip(Items.SLED_4084) { player, _ ->
            lock(player, 2)
            lockInteractions(player, 2)
            playAudio(player, Sounds.EQUIP_SLED_1864)
            animate(player, Animations.TROLLROMANCE_TOBOGGAN_READY_1461)
            return@onEquip true
        }

        /*
         * Handles unequiping interaction with the sled.
         */

        onUnequip(Items.SLED_4084) { _, _ ->
            return@onUnequip true
        }
    }
}
