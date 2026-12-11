package content.global.skill.cooking

import core.api.addItem
import core.api.inInventory
import core.api.playAudio
import core.api.removeItem
import core.api.sendMessage
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import shared.consts.Sounds

class BurnPulse
internal constructor(
    override var player: Player,
    override var scenery: Scenery,
    override var initial: Int,
    override var product: Int,
    override var amount: Int
) : CookingPulse(player, scenery, initial, product, amount) {

    override fun checkRequirements(): Boolean = amount > 0 && scenery.isActive && inInventory(player, initial)

    override fun reward(): Boolean {
        if (delay == 1) {
            delay = if (CookingRecipeListener.isBakingRange(scenery)) 5 else 4
            return false
        }
        if (cook(player, null, false, initial, product)) {
            amount--
        } else {
            return true
        }

        return amount < 1
    }

    override fun cook(player: Player, sceneryId: Scenery?, burned: Boolean, initial: Int, product: Int): Boolean {
        val initialItem = Item(initial)
        val productItem = Item(product)

        if (removeItem(player, initialItem)) {
            super.animate()
            addItem(player, productItem.id)
            getMessage(initialItem, productItem, burned)?.let { sendMessage(player, it) }
            playAudio(player, Sounds.FRY_2577)
            return true
        }
        return false
    }
}
