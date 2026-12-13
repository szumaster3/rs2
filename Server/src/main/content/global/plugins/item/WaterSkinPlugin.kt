package content.global.plugins.item

import content.global.plugins.inter.with_scenery.WaterSourcePlugin.WaterVessel
import core.api.isInInventorySlot
import core.api.replaceSlot
import core.game.interaction.NodeUsageEvent
import core.game.interaction.UseWithHandler
import core.game.node.item.Item
import core.plugin.Initializable
import core.plugin.Plugin
import shared.consts.Items

/**
 * @author 'Vexia
 */
@Initializable
class WaterSkinPlugin :
    UseWithHandler(Items.WATERSKIN_3_1825, Items.WATERSKIN_2_1827, Items.WATERSKIN_1_1829, Items.WATERSKIN_0_1831) {

    private val waterSkinId = Item(Items.WATERSKIN_4_1823)
    private val data = arrayOf(WaterVessel.JUG, WaterVessel.BUCKET, WaterVessel.BOWL, WaterVessel.VIAL)

    override fun newInstance(arg: Any?): Plugin<Any> {
        for (i in data.indices) {
            addHandler(data[i].output, ITEM_TYPE, this)
        }
        return this
    }

    override fun handle(event: NodeUsageEvent): Boolean {
        val player = event.player
        val used = event.usedItem ?: return false
        val base = event.baseItem ?: return false
        val (vessel, skin) = if (data.any { it.output == used.id }) used to base else base to used
        val empty = data.firstOrNull { it.output == vessel.id }?.inputs?.single() ?: return false
        if (!isInInventorySlot(player, skin) || !isInInventorySlot(player, vessel)) return false
        val filled = if (vessel.id == Items.VIAL_OF_WATER_227) Item(skin.id - 2) else waterSkinId
        replaceSlot(player, vessel.slot, Item(empty), refresh = false)
        replaceSlot(player, skin.slot, filled)
        return true
    }
}
