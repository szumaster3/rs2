package content.region.karamja.shilo_village.quest.one_small_favour

import core.api.sendDialogue
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.Items

class OneSmallFavourPlugin : InteractionListener {

    override fun defineListeners() {
        on(Items.WEATHER_REPORT_4435, IntType.ITEM, "read") { player, _ ->
            sendDialogue(
                player,
                "Generally quite changeable weather, perhaps starting quite sunny with some chances of rain, snow, or hail, and a large possibility of a thunderstorm or clear skies",
            )
            return@on true
        }
    }
}
