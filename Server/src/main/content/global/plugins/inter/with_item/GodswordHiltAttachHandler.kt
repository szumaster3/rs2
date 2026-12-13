package content.global.plugins.inter.with_item

import core.api.getItemName
import core.api.isInInventorySlot
import core.api.removeItemFromSlot
import core.api.replaceSlot
import core.api.sendMessage
import core.game.interaction.NodeUsageEvent
import core.game.interaction.UseWithHandler
import core.game.node.item.Item
import core.plugin.Initializable
import core.plugin.Plugin
import core.tools.StringUtils
import shared.consts.Items

/**
 * @author Emperor (original GodswordHiltAttachPlugin)
 */
@Initializable
class GodswordHiltAttachHandler : UseWithHandler(Items.ARMADYL_HILT_11702, Items.BANDOS_HILT_11704, Items.SARADOMIN_HILT_11706, Items.ZAMORAK_HILT_11708) {

    override fun newInstance(arg: Any?): Plugin<Any> {
        addHandler(Items.GODSWORD_BLADE_11690, ITEM_TYPE, this)
        return this
    }

    override fun handle(event: NodeUsageEvent): Boolean {
        val first = event.usedItem ?: return false
        val second = event.baseItem ?: return false
        val (hilt, baseItem) = if (first.id == Items.GODSWORD_BLADE_11690) second to first else first to second
        if (baseItem.id != Items.GODSWORD_BLADE_11690 || !nodeAllowed(hilt.id)) return false
        val player = event.player
        if (!isInInventorySlot(player, hilt) || !isInInventorySlot(player, baseItem)) return false
        if (!removeItemFromSlot(player, hilt, refresh = false)) return false
        val item = Item(hilt.id - 8)
        replaceSlot(player, baseItem.slot, item)
        val name = getItemName(item.id)
        sendMessage(player, "You attach the hilt to the blade and make a" + (if (StringUtils.isPlusN(name)) "n " else " ") + name + ".")
        return true
    }
}
