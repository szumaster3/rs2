package content.data.tables

import core.api.shouldRemoveNothings
import core.api.utils.WeightBasedTable
import core.api.utils.WeightedItem
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.tools.RandomFunction
import org.w3c.dom.Element
import org.w3c.dom.Node
import shared.consts.Items
import javax.xml.parsers.DocumentBuilder

/**
 * A drop table with optional removal of empty rolls.
 */
internal class SpecialDropTable : WeightBasedTable() {
    override fun roll(receiver: Entity?): ArrayList<Item> {
        val items = ArrayList(guaranteedItems)
        var effectiveWeight = totalWeight
        val p = receiver as? Player
        if (p != null && shouldRemoveNothings(p)) {
            effectiveWeight -= nothingWeight
        }

        if (size == 1) {
            items.add(get(0))
        } else if (isNotEmpty()) {
            var rngWeight = RandomFunction.randomDouble(effectiveWeight)
            for (item in shuffled()) {
                if (item.id == Items.DWARF_REMAINS_0) continue
                rngWeight -= item.weight
                if (rngWeight <= 0) {
                    items.add(item)
                    break
                }
            }
        }
        return convertWeightedItems(items, receiver)
    }

    private val nothingWeight: Double
        get() {
            var sum = 0.0
            for (item in this) {
                if (item.id == Items.DWARF_REMAINS_0) {
                    sum += item.weight
                }
            }
            return sum
        }

    fun parse(builder: DocumentBuilder, file: String?) {
        val doc = builder.parse(file)
        val itemNodes = doc.getElementsByTagName("item")
        for (i in 0 until itemNodes.length) {
            val itemNode = itemNodes.item(i)
            if (itemNode.nodeType == Node.ELEMENT_NODE) {
                val item = itemNode as? Element ?: continue
                val itemId = item.getAttribute("id").toInt()
                val minAmt = item.getAttribute("minAmt").toInt()
                val maxAmt = item.getAttribute("maxAmt").toInt()
                val weight = item.getAttribute("weight").toInt()
                add(WeightedItem(itemId, minAmt, maxAmt, weight.toDouble(), false))
            }
        }
    }
}
