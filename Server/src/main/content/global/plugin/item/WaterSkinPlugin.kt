package content.global.plugin.item

import content.global.plugin.item.with_scenery.WaterSourcePlugin.WaterVessel
import core.api.inventoryTransaction
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.item.Item
import shared.consts.Items

/**
 * @author 'Vexia
 */
class WaterSkinPlugin : InteractionListener {

    override fun defineListeners() {
        onUseWith(IntType.ITEM, WATERSKINS, *VESSELS.keys.toIntArray()) { player, used, with ->
            val skin = used.asItem()
            val vessel = with.asItem()

            val empty = VESSELS[vessel.id]?.inputs?.single() ?: return@onUseWith false
            val filled = if (vessel.id == Items.VIAL_OF_WATER_227) {
                skin.id - 2
            } else {
                Items.WATERSKIN_4_1823
            }

            return@onUseWith inventoryTransaction(player) {
                replaceItem(vessel, Item(empty)) &&
                        replaceItem(skin, Item(filled))
            }
        }
    }

    private companion object {
        private val WATERSKINS = intArrayOf(
            Items.WATERSKIN_3_1825,
            Items.WATERSKIN_2_1827,
            Items.WATERSKIN_1_1829,
            Items.WATERSKIN_0_1831
        )

        private val VESSELS = arrayOf(
            WaterVessel.JUG,
            WaterVessel.BUCKET,
            WaterVessel.BOWL,
            WaterVessel.VIAL
        ).associateBy { it.output }
    }
}