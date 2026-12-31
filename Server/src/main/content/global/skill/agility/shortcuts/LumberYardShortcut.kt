package content.global.skill.agility.shortcuts

import core.api.animationCycles
import core.api.forceMove
import core.cache.def.impl.SceneryDefinition
import core.game.interaction.OptionHandler
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.plugin.Initializable
import core.plugin.Plugin
import core.tools.ticksToCycles
import kotlin.math.ceil
import shared.consts.Animations
import shared.consts.Scenery

/**
 * Handles the squeeze under lumberyard wall shortcut.
 */
@Initializable
class LumberYardShortcut : OptionHandler() {

    override fun handle(player: Player, node: Node, option: String): Boolean {
        if (option != "squeeze-under") return true

        val right = player.location.x > node.location.x

        val start = Location(if (right) 3296 else player.location.x, 3498, player.location.z)
        val dest  = Location(if (right) 3295 else 3296, 3498, player.location.z)

        val animId = Animations.PLAYER_SNEAKS_THROUGH_FENCE_REVERSED_9221
        val approach = ticksToCycles(ceil(player.location.getDistance(start)).toInt())
        forceMove(player, start, dest, approach, animationCycles(animId), null, animId)

        return true
    }

    @Throws(Throwable::class)
    override fun newInstance(arg: Any?): Plugin<Any> {
        SceneryDefinition.forId(Scenery.FENCE_31149).handlers["option:squeeze-under"] = this
        return this
    }
}
