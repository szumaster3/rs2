package content.region.kharidian_desert.sophanem.quest.contact

import core.api.openInterface
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.Components
import shared.consts.Items

class ContactPlugin : InteractionListener {

    override fun defineListeners() {
        on(BLOODY_PARCHMENT, IntType.ITEM, "Read") { player, _ ->
            openInterface(player, BLOODY_SCROLL)
            return@on true
        }
    }

    companion object {
        private const val BLOODY_PARCHMENT = Items.PARCHMENT_10585
        private const val BLOODY_SCROLL = Components.CONTACT_SCROLL_BLOOD_498
    }
}
