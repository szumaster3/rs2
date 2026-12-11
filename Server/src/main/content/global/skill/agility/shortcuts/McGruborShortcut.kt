package content.global.skill.agility.shortcuts

import content.global.skill.agility.AgilityShortcut
import content.global.skill.agility.forceMoveShortcut
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.world.map.Direction
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import shared.consts.Animations

/**
 * Handles the wall shortcut.
 */
@Initializable
class McGruborShortcut : AgilityShortcut(intArrayOf(51), 1, 0.0, "squeeze-through") {

    override fun run(player: Player, scenery: Scenery, option: String, failed: Boolean) {
        val direction = if (player.location.x < 2662) Direction.EAST else Direction.WEST
        forceMoveShortcut(player, player.location, player.location.transform(direction, 1),
            Animation(Animations.RAILING_SQUEEZE_3844), direction) {
            player.sendMessage("You squeeze through the loose railing.")
        }
    }
}