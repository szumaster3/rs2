package content.global.skill.agility.shortcuts

import content.global.skill.agility.AgilityHandler
import content.global.skill.agility.AgilityShortcut
import core.api.animationCycles
import core.api.rewardXP
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.Animations
import shared.consts.Scenery as Locs

@Initializable
class MeiyerditchJuttingWallShortcut : AgilityShortcut(
    intArrayOf(Locs.JUTTING_WALL_30555, Locs.JUTTING_WALL_30556, Locs.JUTTING_WALL_30557), 65, 0.0, "squeeze-past"
) {
    private val west = Location(3545, 9826, 0)
    private val east = Location(3549, 9826, 0)

    override fun getDestination(node: Node, n: Node): Location = if (node.location.x < 3547) west else east

    override fun run(player: Player, scenery: Scenery, option: String, failed: Boolean) {
        val end = if (player.location == west) east else west
        val animation = Animations.PLAYER_SHORTCUT_SHIMMY_ACROSS_483
        AgilityHandler.move(player, player.location, end, animationCycles(animation), animation, 30) {
            if (experience > 0) rewardXP(player, Skills.AGILITY, experience)
        }
    }
}
