package content.global.plugin.item.with_item

import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.item.Item
import core.tools.StringUtils
import shared.consts.Items

/**
 * @author Emperor (original GodswordHiltAttachPlugin)
 */
class GodswordHiltAttachPlugin : InteractionListener {

    override fun defineListeners() {
        onUseWith(IntType.ITEM, HILTS, Items.GODSWORD_BLADE_11690) { player, used, with ->
            val first = used as? Item ?: return@onUseWith false
            val second = with as? Item ?: return@onUseWith false

            val (hilt, blade) = if (first.id == Items.GODSWORD_BLADE_11690) {
                second to first
            } else {
                first to second
            }

            val item = Item(hilt.id - 8)

            val success = inventoryTransaction(player) {
                removeFromSlot(hilt) && replaceItem(blade, item)
            }

            if (!success) return@onUseWith false

            val name = getItemName(item.id)
            sendMessage(player, "You attach the hilt to the blade and make a" + (if (StringUtils.isPlusN(name)) "n " else " ") + name + ".")

            return@onUseWith true
        }
    }

    private companion object {
        private val HILTS = intArrayOf(
            Items.ARMADYL_HILT_11702,
            Items.BANDOS_HILT_11704,
            Items.SARADOMIN_HILT_11706,
            Items.ZAMORAK_HILT_11708
        )
    }
}