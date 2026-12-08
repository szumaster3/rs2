package content.global.plugins.item

import content.global.plugins.inter.with_scenery.WaterSourcePlugin.WaterVessel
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
        val waterSkin = if (event.usedItem.name.contains("skin")) event.usedItem else event.baseItem
        val vessil = if (!event.usedItem.name.contains("skin")) event.usedItem else event.baseItem
        if (event.player.inventory.remove(waterSkin)) {
            event.player.inventory.add(
                if (vessil.id == Items.VIAL_OF_WATER_227) {
                    Item(waterSkin.id - 2)
                } else {
                    waterSkinId
                },
            )
            for (i in data.indices) {
                if (data[i].output == vessil.id && event.player.inventory.remove(vessil)) {
                    event.player.inventory.add(Item(data[i].inputs.single()))
                }
            }
        }
        return true
    }
}
