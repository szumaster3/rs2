package content.global.skill.cooking

import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.node.scenery.Scenery

/**
 * @author Woah
 */
class SinewCookingPulse(
    player: Player?,
    scenery: Scenery?,
    initial: Int,
    product: Int,
    amount: Int,
) : CookingPulse(player!!, scenery!!, initial, product, amount) {
    override fun checkRequirements(): Boolean {
        properties = CookableItems.SINEW
        return super.checkRequirements()
    }

    override fun isBurned(
        player: Player,
        scenery: Scenery,
        food: Int,
    ): Boolean = false

    override fun getMessage(
        food: Item,
        product: Item,
        burned: Boolean,
    ): String = "You dry a piece of beef and extract the sinew."
}
