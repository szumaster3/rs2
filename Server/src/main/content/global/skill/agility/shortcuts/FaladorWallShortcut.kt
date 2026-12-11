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
 * Handles the crumbling wall shortcut in Falador.
 * @author Vexia (original CrumblingWallShortcut)
 */
@Initializable
class FaladorWallShortcut : AgilityShortcut(intArrayOf(11844), 5, 0.0, "climb-over") {

    override fun run(player: Player, scenery: Scenery, option: String, failed: Boolean) {
        val dir = Direction.getDirection(player.location, scenery.location)
        val destination = player.location.transform(dir, 2)
        forceMoveShortcut(player, player.location, destination, Animation(Animations.LUC2_PLAYER_WALK_THROUGH_PAINTING_10980), dir)
    }
}
