package content.global.skill.hunter

import core.api.*
import core.game.container.impl.EquipmentContainer
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.item.Item
import core.game.system.task.Pulse
import core.tools.secondsToTicks
import shared.consts.Items

/**
 * Maps each Oo'glog herb to its smouldering weapon-slot item.
 */
enum class HunterLure(val herb: Int, val burning: Int) {
    FEVER_GRASS(Items.FEVER_GRASS_12574, 12578),
    LAVENDER(Items.LAVENDER_12572, 12579),
    TANSYMUM(Items.TANSYMUM_12576, 12580),
}

/**
 * Lights an herb in the player's free hand and expires only that lure.
 */
class HunterLurePlugin : InteractionListener {
    override fun defineListeners() {
        val weapon = EquipmentContainer.SLOT_WEAPON
        for (lure in HunterLure.values()) {
            onUseWith(IntType.ITEM, Items.TINDERBOX_590, lure.herb) { player, used, target ->
                if (player.equipment[weapon] != null) {
                    sendMessage(player, "You need a free hand to light the herb.")
                    return@onUseWith true
                }
                val herb = (if (used.id == lure.herb) used else target).asItem()
                if (!inventoryTransaction(player) { removeFromSlot(herb) }) return@onUseWith true
                // Equipment and inventory transfers copy items but preserve their charge.
                val burning = Item(lure.burning, 1, getWorldTicks() and 0xffff)
                player.equipment.replace(burning, weapon)
                submitWorldPulse(object : Pulse(secondsToTicks(30), player) {
                    override fun pulse(): Boolean {
                        if (player.equipment[weapon]?.idHash == burning.idHash) {
                            player.equipment.replace(null, weapon)
                            addItemOrDrop(player, Items.ASHES_592, 1)
                        } else {
                            val slot = player.inventory.getSlotHash(burning)
                            if (slot >= 0) player.inventory.replace(Item(Items.ASHES_592), slot)
                        }
                        return true
                    }
                })
                return@onUseWith true
            }

            on(lure.burning, IntType.ITEM, "extinguish") { player, node ->
                inventoryTransaction(player) { replaceItem(node.asItem(), Item(lure.herb)) }
            }
        }
    }
}
