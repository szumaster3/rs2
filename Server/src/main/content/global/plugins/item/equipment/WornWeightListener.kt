package content.global.plugins.item.equipment

import core.game.container.Container
import core.game.global.action.EquipHandler
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Items

/**
 * Swaps weight-reducing items to their "worn" variants on equip
 * and back to the base variants on unequip.
 */
class WornWeightListener : InteractionListener {

    // configname (base)                  id      configname (worn)                       id
    // ---------------------------------  ------  --------------------------------------  ------
    // hunting_light_cape                 10069   hunting_light_cape_worn                 10073
    // hunting_lighter_cape               10071   hunting_lighter_cape_worn               10074
    // barbassault_penance_gloves         10553   barbassault_penance_gloves_worn         10554
    // agile_agility_top                  14936   agile_agility_top_worn                  14937
    // agile_agility_legs                 14938   agile_agility_legs_worn                 14939

    override fun defineListeners() {
        onEquip(TO_WORN.keys.toIntArray()) { player, node ->
            val item = node.asItem() ?: return@onEquip true
            val wornId = TO_WORN[item.id] ?: return@onEquip true
            val slot = item.slot
            if (player.inventory[slot] != item) return@onEquip false
            player.inventory.replace(Item(wornId, 1), slot)
            val wornItem = player.inventory[slot] ?: return@onEquip false
            EquipHandler.handleEquip(player, wornItem)
            restoreInventory(player)
            return@onEquip false
        }

        onUnequip(TO_BASE.keys.toIntArray()) { player, node ->
            val worn = node.asItem() ?: return@onUnequip true
            val baseId = TO_BASE[worn.id] ?: return@onUnequip true
            val slot = (0..13).firstOrNull { player.equipment[it]?.id == worn.id } ?: return@onUnequip false
            player.equipment.replace(Item(baseId, 1), slot)
            EquipHandler.unequip(player, slot, baseId)
            return@onUnequip false
        }
    }

    companion object {
        val TO_WORN = mapOf(
            Items.SPOTTED_CAPE_10069   to Items.SPOTTED_CAPE_10073,
            Items.SPOTTIER_CAPE_10071  to Items.SPOTTIER_CAPE_10074,
            Items.PENANCE_GLOVES_10553 to Items.PENANCE_GLOVES_10554,
            Items.AGILE_TOP_14936      to Items.AGILE_TOP_14937,
            Items.AGILE_LEGS_14938     to Items.AGILE_LEGS_14939,
        )

        val TO_BASE = TO_WORN.entries.associate { (base, worn) -> worn to base }

        /**
         * Worn variants must never exist outside of the equipment.
         */
        @JvmStatic
        fun restoreInventory(player: Player) = restoreContainer(player.inventory)

        /**
         * Converts every worn item in the container back to its base variant.
         */
        @JvmStatic
        fun restoreContainer(container: Container) {
            for (slot in 0 until container.capacity()) {
                val item = container[slot] ?: continue
                val base = TO_BASE[item.id] ?: continue
                container.replace(Item(base, item.amount), slot)
            }
        }
    }
}