package content.global.skill.agility.shortcuts

import content.global.skill.agility.AgilityShortcut
import core.api.animationCycles
import core.api.finishDiaryTask
import core.api.forceMove
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import core.game.world.map.Direction
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import core.tools.ticksToCycles
import kotlin.math.ceil
import shared.consts.Animations

/**
 * Represents the fence jump shortcut.
 * @author Vexia (original FenceJumpShortcut)
 */
@Initializable
class VarrockFenceJumpShortcut : AgilityShortcut(intArrayOf(9300), 13, 0.0, "jump-over") {

    override fun run(player: Player, scenery: Scenery, option: String, failed: Boolean) {
        val southbound = player.location.y >= 3335
        val start = if (southbound) locations[1] else locations[0]
        val end = if (southbound) locations[2] else locations[3]
        val direction = if (southbound) Direction.SOUTH else Direction.NORTH
        val takeoff = start.transform(direction, 2)
        val approach = ticksToCycles(ceil(player.location.getDistance(start)).toInt())
        forceMove(player, start, takeoff, approach, 30, direction, runningAnim.id) {
            forceMove(player, takeoff, end, 0, animationCycles(jumpAnim.id), direction, jumpAnim.id) {
                finishDiaryTask(player, DiaryType.VARROCK, 0, 5)
            }
        }
    }

    companion object {
        private val runningAnim = Animation(Animations.IC_RUNNING_1995)
        private val jumpAnim = Animation(Animations.HUMAN_JUMP_HURDLE_1603)
        private val locations =
            arrayOf(Location(3240, 3331, 0), Location(3240, 3338, 0), Location(3240, 3334, 0), Location(3240, 3335, 0))
    }
}
