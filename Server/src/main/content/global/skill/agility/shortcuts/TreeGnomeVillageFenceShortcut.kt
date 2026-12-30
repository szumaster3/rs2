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
 * Handles the gnome village shortcut.
 */
@Initializable
class TreeGnomeVillageFenceShortcut : AgilityShortcut(intArrayOf(2186), 0, 0.0, "squeeze-through") {

    override fun run(player: Player, scenery: Scenery, option: String, failed: Boolean) {
        val direction = if (player.location.y >= 3161) Direction.SOUTH else Direction.NORTH
        val start = player.location
        forceMoveShortcut(player, start, start.transform(direction, 1), SQUEEZE_ANIMATION, direction) {
            player.sendMessage("You squeeze through the loose railing.")
        }
    }

    companion object {
        private val SQUEEZE_ANIMATION = Animation.create(Animations.RAILING_SQUEEZE_3844)
    }
}