package content.global.skill.agility.shortcuts

import core.api.*
import core.cache.def.impl.SceneryDefinition
import core.game.interaction.OptionHandler
import core.game.interaction.QueueStrength
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.world.map.Location
import core.game.world.map.Direction
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import core.plugin.Plugin
import shared.consts.Animations

/**
 * Represents the climb through desert wall shortcut.
 * @author ceik (original WallShortcut)
 */
@Initializable
class DesertWallShortcut : OptionHandler() {

    override fun newInstance(arg: Any?): Plugin<Any>? {
        SceneryDefinition.forId(SCENERY_ID).handlers["option:climb-through"] = this
        return null
    }

    override fun handle(player: Player, node: Node, option: String): Boolean {
        if (getStatLevel(player, Skills.AGILITY) < REQUIRED_AGILITY_LEVEL) {
            sendMessage(player, "You need an Agility level of at least $REQUIRED_AGILITY_LEVEL to do this.")
            return true
        }

        if (node.id == SCENERY_ID) {
            val direction = Direction.getLogicalDirection(START_LOCATION, END_LOCATION)
            queueScript(player, 0, QueueStrength.STRONG) {
                if (!finishedMoving(player)) return@queueScript keepRunning(player)
                animate(player, CLIMB_DOWN, true)
                forceMove(player, node.location, node.location, 60, 0, direction, CLIMB_DOWN.id) {
                    animate(player, CRAWL_THROUGH, true)
                    forceMove(player, END_LOCATION, END_LOCATION, 120, 0, direction, CRAWL_THROUGH.id) {
                        animate(player, CLIMB_UP, true)
                        player.lock((CLIMB_UP.definition?.fullDurationTicks ?: CLIMB_UP.duration) + 1)
                    }
                }
                stopExecuting(player)
            }
        }
        return true
    }

    companion object {
        const val REQUIRED_AGILITY_LEVEL = 21
        const val SCENERY_ID = shared.consts.Scenery.HOLE_6620
        val START_LOCATION: Location = Location.create(3320, 2796, 0)
        val END_LOCATION: Location = Location.create(3324, 2796, 0)
        val CLIMB_DOWN: Animation = Animation.create(Animations.AGILTY_SHORTCUT_ENTER_HOLE_2589)
        val CRAWL_THROUGH: Animation = Animation.create(Animations.AGILTY_SHORTCUT_TUNNEL_WALK_2590)
        val CLIMB_UP: Animation = Animation.create(Animations.AGILTY_SHORTCUT_EXIT_HOLE_2591)
    }
}
