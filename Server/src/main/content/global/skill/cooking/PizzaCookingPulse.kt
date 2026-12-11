package content.global.skill.cooking

import core.api.sendMessage
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.node.scenery.Scenery

class PizzaCookingPulse(override var player: Player, override var scenery: Scenery, initial: Int, product: Int, amount: Int) : CookingPulse(player, scenery, initial, product, amount) {
    override fun checkRequirements(): Boolean {
        if (!CookingRecipeListener.isBakingRange(scenery)) {
            sendMessage(player, "This can only be cooked on a range.")
            return false
        }
        return super.checkRequirements()
    }

    override fun getMessage(food: Item, product: Item, burned: Boolean): String =
        if (burned) {
            "You accidentally burn the pizza."
        } else {
            "You cook a delicious looking pizza."
        }
}
