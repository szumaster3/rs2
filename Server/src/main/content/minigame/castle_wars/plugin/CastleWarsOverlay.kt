package content.minigame.castle_wars.plugin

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
    fun sendGameUpdate(player: Player, minutesRemaining: Int) {
        setVarp(player, Vars.VARP_CASTLEWARS_START_MINUTES_380, minutesRemaining)
    }
}
