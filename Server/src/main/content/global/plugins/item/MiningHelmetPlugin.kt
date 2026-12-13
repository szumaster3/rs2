package content.global.plugins.item

import core.game.global.action.DropListener
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.Items

class MiningHelmetPlugin : InteractionListener {

    override fun defineListeners() {
        on(Items.MINING_HELMET_5013, IntType.ITEM, "drop") { player, node ->
            return@on DropListener.drop(player, node.asItem())
        }
    }
}
