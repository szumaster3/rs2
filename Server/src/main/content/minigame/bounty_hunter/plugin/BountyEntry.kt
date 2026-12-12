package content.minigame.bounty_hunter.plugin

import core.api.removeAttribute
import core.game.node.entity.player.Player
import core.game.world.GameWorld

/**
 * @author Emperor
 */
class BountyEntry {
    var target: Player? = null

    var hunter: Player? = null

    fun update(player: Player) {
        player.packetDispatch.sendString(target?.username ?: "No one", TARGET_OVERLAY, 8)
        expirePenalties(player)
    }

    fun expirePenalties(player: Player) {
        if (GameWorld.ticks > player.getAttribute("pickup_penalty", 0)) removeAttribute(player, "pickup_penalty")
        if (GameWorld.ticks > player.getAttribute("exit_penalty", 0)) removeAttribute(player, "exit_penalty")
    }

    companion object {
        const val TARGET_OVERLAY = 591
    }
}
