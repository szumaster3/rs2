package content.minigame.castlewars.plugin

import core.api.setVarbit
import core.api.setVarp
import core.game.node.entity.player.Player
import shared.consts.Vars

/**
 * @author dginovker
 */
object CastleWarsOverlay {
    @JvmStatic
    fun sendLobbyUpdate(
        player: Player,
        bothTeamsHavePlayers: Boolean,
        gameStartMinutes: Int,
    ) {
        setVarp(player, Vars.VARP_CASTLEWARS_START_MINUTES_380, if (bothTeamsHavePlayers) gameStartMinutes else 0)
    }

    @JvmStatic
    fun sendGameUpdate(player: Player) {
        setVarbit(player, Vars.VARBIT_CASTLEWARS_SARADOMIN_FLAG_STATE_143, 0)
        setVarbit(player, Vars.VARBIT_CASTLEWARS_SARADOMIN_SCORE_145, 5)
        setVarbit(player, Vars.VARBIT_CASTLEWARS_ZAMORAK_FLAG_STATE_153, 0)
        setVarbit(player, Vars.VARBIT_CASTLEWARS_ZAMORAK_SCORE_155, 7)
    }
}
