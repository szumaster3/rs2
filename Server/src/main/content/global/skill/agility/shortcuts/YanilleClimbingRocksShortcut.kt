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
class YanilleClimbingRocksShortcut : AgilityShortcut(
    intArrayOf(Locs.CLIMBING_ROCKS_2298), 5, 25.0, "climb-up"
) {
    private val entrance = Location(2561, 3107, 0)

    override fun getDestination(node: Node, n: Node): Location = entrance

    override fun run(player: Player, scenery: Scenery, option: String, failed: Boolean) {
        if (player.location != entrance) return
        val end = Location(2561, 3109, 0)
        val animation = Animations.HUMAN_REACHFORLADDER_828
        AgilityHandler.move(player, player.location, end, animationCycles(animation), animation, 30) {
            if (experience > 0) rewardXP(player, Skills.AGILITY, experience)
        }
    }
}
