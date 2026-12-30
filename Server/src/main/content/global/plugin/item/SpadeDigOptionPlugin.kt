package content.global.plugin.item

import core.api.playAudio
import core.api.sendMessage
import core.game.global.action.DigSpadeHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.Items
import shared.consts.Sounds

/**
 * A plugin that handles the "Dig" option on the spade item.
 *
 * @author 'Vexia, Emperor
 */
class SpadeDigOptionPlugin : InteractionListener {

    override fun defineListeners() {
        on(Items.SPADE_952, IntType.ITEM, "dig") { player, _ ->
            playAudio(player, Sounds.DIGSPADE_1470)

            if (!DigSpadeHandler.dig(player)) {
                sendMessage(player, "You dig but find nothing.")
            }

            return@on true
        }
    }
}