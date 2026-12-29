package content.global.skill.herblore

import core.api.replaceItem
import core.api.sendMessage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.item.Item
import shared.consts.Items

/**
 * @author Zombiemode
 */
class ToadLegRemovalPlugin : InteractionListener {

    override fun defineListeners() {
        on(Items.SWAMP_TOAD_2150, IntType.ITEM, "remove-legs") { player, item ->
            if (replaceItem(player, item.asItem(), Item(Items.TOADS_LEGS_2152))) {
                sendMessage(player, "You pull the legs off the toad. Poor toad. At least they'll grow back.")
            }
            return@on true
        }
    }
}
