package content.global.skill.agility.shortcuts

import content.global.skill.agility.AgilityShortcut
import core.api.animationCycles
import core.api.forceMove
import core.api.sendMessage
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.world.map.Direction
import core.plugin.Initializable
import shared.consts.Animations

/**
 * Handles the drayor manor wall shortcut.
 */
@Initializable
class DraynorManorShortcut : AgilityShortcut(intArrayOf(37703), 28, 0.0, "squeeze-through") {

    override fun run(player: Player, scenery: Scenery, option: String, failed: Boolean) {
        val direction = if (player.location.x >= 3086) Direction.WEST else Direction.EAST
        val animId = Animations.RAILING_SQUEEZE_3844
        val destination = player.location.transform(direction, 1)
        forceMove(player, player.location, destination, 0, animationCycles(animId), direction, animId) {
            sendMessage(player, "You squeeze through the loose railing.")
        }
    }
}
