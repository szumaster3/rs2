package content.minigame.trawler.plugin

import core.api.sendString
import core.api.setVarp
import core.game.node.entity.player.Player
import shared.consts.Components
import shared.consts.Vars

private const val interfaceID = Components.TRAWLER_OVERLAY_366
private const val netOkayChild = 27
private const val netRippedChild = 28
private const val fishChild = 29
private const val timeChild = 30

/**
 * @author Ceikry
 */
object FishingTrawlerOverlay {
    @JvmStatic
    fun sendUpdate(
        player: Player,
        waterPercent: Int,
        netRipped: Boolean,
        fishCaught: Int,
        timeLeft: Int,
    ) {
        setVarp(player, Vars.VARP_FISHING_TRAWLER_WATER_LEVEL_391, waterPercent.coerceIn(0, 100))
        player.packetDispatch.sendInterfaceConfig(interfaceID, if (netRipped) netRippedChild else netOkayChild, false)
        player.packetDispatch.sendInterfaceConfig(interfaceID, if (netRipped) netOkayChild else netRippedChild, true)
        sendString(player, "${if (fishCaught > 0) fishCaught else "Nothing"}", interfaceID, fishChild)
        sendString(player, "$timeLeft Minutes", interfaceID, timeChild)
    }
}
