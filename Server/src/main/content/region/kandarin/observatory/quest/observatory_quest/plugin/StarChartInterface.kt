package content.region.kandarin.observatory.quest.observatory_quest.plugin

import core.api.sendModelOnInterface
import core.api.sendString
import core.game.interaction.InterfaceListener
import shared.consts.Components

class StarChartInterface : InterfaceListener {

    private val zodiac = mapOf(
        19 to "Aquarius",
        20 to "Aries",
        21 to "Cancer",
        22 to "Capricorn",
        23 to "Gemini",
        24 to "Leo",
        25 to "Libra",
        26 to "Pisces",
        27 to "Sagittarius",
        28 to "Scorpio",
        29 to "Taurus",
        30 to "Virgo"
    )
    private val stars = mapOf(
        19 to 27064,
        20 to 27066,
        21 to 27067,
        22 to 27061,
        23 to 27068,
        24 to 27058,
        25 to 27057,
        26 to 27062,
        27 to 27056,
        28 to 27055,
        29 to 27059,
        30 to 27060
    )

    override fun defineInterfaceListeners() {

        /*
         * Handles observe the random constellation.
         */

        onNative(Components.QIP_OBS_STARCHART_104) { player, _, operation, buttonID, slot, _ ->
            if (operation != 0 || slot != -1) return@onNative false
            val modelID = stars[buttonID] ?: return@onNative false
            val sign = zodiac[buttonID] ?: return@onNative false

            sendModelOnInterface(player, Components.QIP_OBS_STARCHART_104, 55, modelID, 0)
            sendString(player, sign, Components.QIP_OBS_STARCHART_104, 57)
            return@onNative true
        }
    }
}
