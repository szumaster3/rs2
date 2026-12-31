package content.global.skill.agility.shortcuts

import content.global.skill.agility.AgilityHandler
import content.global.skill.agility.AgilityShortcut
import core.api.animateScenery
import core.api.animationCycles
import core.api.forceMove
import core.api.impact
import core.api.sendMessage
import core.game.node.entity.combat.ImpactHandler
import core.api.playAudio
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import core.game.world.map.Direction
import core.plugin.Initializable
import core.tools.ticksToCycles
import kotlin.math.ceil
import shared.consts.Animations
import shared.consts.Sounds
import kotlin.random.Random

/**
 * Handles the strange floor shortcut at tav dungeon.
 * @author Vexia (original StrangeFloorShortcut)
 */
@Initializable
class TaverleyStrangeFloorShortcut : AgilityShortcut(intArrayOf(9294), 80, 12.5, "jump-over") {

    override fun run(player: Player, scenery: Scenery, option: String, failed: Boolean) {
        val fromLeft = player.location.x < 2880
        val start = Location.create(if (fromLeft) 2877 else 2881, 9813, 0)
        val end = Location.create(if (fromLeft) 2881 else 2877, 9813, 0)

        val direction = if (fromLeft) Direction.EAST else Direction.WEST
        val takeoff = start.transform(direction, 2)
        val fail = AgilityHandler.hasFailed(player, 1, 0.1)
        val approach = ticksToCycles(ceil(player.location.getDistance(start)).toInt())
        forceMove(player, start, takeoff, approach, 30, direction, Animations.IC_RUNNING_1995) {
            playAudio(player, Sounds.JUMP_2461)
            if (fail) {
                playAudio(player, Sounds.FLOOR_SPIKES_1383)
                playAudio(player, Sounds.JUMP_BLADES_2464)
                animateScenery(scenery, 1111)
            }
            val jump = Animations.HUMAN_JUMP_HURDLE_1603
            forceMove(player, takeoff, end, 0, animationCycles(jump), direction, jump) {
                if (fail) {
                    player.impactHandler.disabledTicks = 0
                    impact(player, Random.nextInt(1, 7), ImpactHandler.HitsplatType.NORMAL)
                    sendMessage(player, "You trigger the trap as you jump over it.")
                }
            }
        }
    }
}