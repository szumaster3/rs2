package content.global.skill.agility.shortcuts

import content.global.skill.agility.AgilityShortcut
import core.api.animationCycles
import core.api.forceMove
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.world.map.Direction
import core.plugin.Initializable
import shared.consts.Animations

/**
 * Handles the low fence shortcut.
 */
@Initializable
class BurghDeRottFenceShortcut : AgilityShortcut(intArrayOf(12776), 25, 0.0, "jump-over") {

    override fun run(player: Player, scenery: Scenery, option: String, failed: Boolean) {
        val direction = if (player.location.x == 3473) Direction.EAST else Direction.WEST
        val animId = Animations.WILD_DITCH_JUMP_6132
        val destination = player.location.transform(direction, 1)
        forceMove(player, player.location, destination, 0, animationCycles(animId), direction, animId)
    }
}
