package content.region.kandarin.feldip_hills.oo_glog.plugin

import core.api.forceMove
import core.api.refreshAppearance
import core.cache.def.impl.SceneryDefinition
import core.game.interaction.OptionHandler
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.map.zone.ZoneBorders
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import core.plugin.Plugin
import core.tools.ticksToCycles
import kotlin.math.ceil
import shared.consts.Animations

/**
 * Handles ogre spa interactions.
 */
@Initializable
class OgreSpaPlugin : OptionHandler() {

    private val spaPools = listOf(
        ZoneBorders(2522, 2842, 2527, 2848, 0),// BANDOS_POOL
        ZoneBorders(2533, 2853, 2542, 2856, 0),// SUPPHUR_POOL
        ZoneBorders(2555, 2861, 2559, 2866, 0),// SALT_POOL
        ZoneBorders(2572, 2863, 2577, 2866, 0),// THEMRAL_POOL
        ZoneBorders(2592, 2859, 2600, 2862, 0) // MUD_POOL
    )

    private fun inside(player: Player) = spaPools.any { it.insideBorder(player) }

    override fun newInstance(arg: Any?): Plugin<Any> {
        for (i in intArrayOf(29057, 29058, 29018, 29031, 29032, 29044, 29045, 29004, 29005)) {
            SceneryDefinition.forId(i).handlers["option:climb-over"] = this
        }
        return this
    }

    override fun handle(player: Player?, node: Node?, option: String?): Boolean {
        if (player == null || node !is Scenery) return false

        val delta = Location.getDelta(player.location, node.location)
        val destination = node.location.transform(delta)
        val direction = Direction.getDirection(player.location, node.location)

        val isInside = !inside(player)
        val anim = if (isInside) 8698 else 8694
        val animDuration = if (isInside) 13 else 8

        val travel = ticksToCycles(ceil(player.location.getDistance(destination) / (animDuration * 0.1)).toInt())
        forceMove(player, player.location, destination, 0, travel, direction, anim)

        if (isInside) player.appearance.setAnimations(Animation(Animations.TROLL_WALK_SHIELD_1139)) else player.appearance.setDefaultAnimations()
        refreshAppearance(player)
        return true
    }
}