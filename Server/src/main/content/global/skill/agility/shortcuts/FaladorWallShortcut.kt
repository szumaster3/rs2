package content.global.skill.agility.shortcuts

import content.global.skill.agility.AgilityShortcut
import core.api.animationCycles
import content.global.skill.agility.AgilityHandler
import core.api.rewardXP
import core.api.sendMessage
import core.game.node.entity.skill.Skills
import shared.consts.Scenery as Locs
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.world.map.Direction
import core.plugin.Initializable
import shared.consts.Animations

/**
 * Handles the crumbling wall shortcut in Falador.
 * @author Vexia (original CrumblingWallShortcut)
 */
@Initializable
class FaladorWallShortcut : AgilityShortcut(intArrayOf(Locs.CRUMBLING_WALL_11844), 5, 0.5, "climb-over") {

    override fun run(player: Player, scenery: Scenery, option: String, failed: Boolean) {
        val dir = Direction.getDirection(player.location, scenery.location)
        val destination = player.location.transform(dir, 2)
        val animId = Animations.LUC2_PLAYER_WALK_THROUGH_PAINTING_10980
        AgilityHandler.move(player, player.location, destination, animationCycles(animId), animId, direction = dir) {
            rewardXP(player, Skills.AGILITY, experience)
            sendMessage(player, "You climb over the crumbling wall.")
        }
    }
}
