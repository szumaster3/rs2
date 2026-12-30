package content.minigame.fishing_trawler.plugin

import core.api.setVarbit
import core.api.setVarc
import core.game.node.entity.player.Player
import shared.consts.Components

/**
 * @author Ceikry
 */
object FishingTrawlerOverlay {
    // interface_15 and its trawler_* CS2 transmit listeners (build 578).
    const val INTERFACE_ID = Components.TRAWLER_GAME_OVERLAY_15
    private const val VARBIT_FISHING_TRAWLER_ACTIVITY_651 = 651
    private const val VARC_FISHING_TRAWLER_WATER_SCALE_816 = 816
    private const val VARC_FISHING_TRAWLER_WATER_LEVEL_817 = 817
    private const val VARC_FISHING_TRAWLER_NET_STATUS_818 = 818
    private const val VARC_FISHING_TRAWLER_CATCH_AMOUNT_819 = 819
    private const val VARC_FISHING_TRAWLER_TIME_LEFT_820 = 820

    fun initialize(player: Player) {
        // Mode 1 displays the supplied water percentage without further scaling.
        setVarc(player, VARC_FISHING_TRAWLER_WATER_SCALE_816, 1)
        // CS2 defines the full activity bar as 1000. Historical server-side
        // activity decay and contribution values are not available in the dumps.
        setVarbit(player, VARBIT_FISHING_TRAWLER_ACTIVITY_651, 1000)
    }

    @JvmStatic
    fun sendUpdate(
        player: Player,
        waterPercent: Int,
        netRipped: Boolean,
        fishCaught: Int,
        timeLeft: Int,
    ) {
        setVarc(player, VARC_FISHING_TRAWLER_WATER_LEVEL_817, waterPercent.coerceIn(0, 100))
        setVarc(player, VARC_FISHING_TRAWLER_NET_STATUS_818, if (netRipped) 1 else 0)
        setVarc(player, VARC_FISHING_TRAWLER_CATCH_AMOUNT_819, fishCaught * 2)
        setVarc(player, VARC_FISHING_TRAWLER_TIME_LEFT_820, timeLeft.coerceAtLeast(0))
    }

    fun reset(player: Player) {
        setVarbit(player, VARBIT_FISHING_TRAWLER_ACTIVITY_651, 0)
    }
}
