package content.global.skill.agility.shortcuts

import content.global.skill.agility.AgilityShortcut
import core.api.*
import core.api.utils.Vector
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.scenery.Scenery
import core.plugin.Initializable
import core.tools.ticksToCycles
import kotlin.math.ceil
import shared.consts.Animations

/**
 * Represents the south Varrock fence shortcut.
 * @author Vexia
 */
@Initializable
class VarrockFenceShortcut : AgilityShortcut(
    intArrayOf(shared.consts.Scenery.FENCE_9300), 13, 0.0, "jump-over"
) {
    override fun run(player: Player, scenery: Scenery, option: String, failed: Boolean) {
        val direction = Vector.betweenLocs(player.location, scenery.location).toDirection()
        val start = scenery.location.transform(direction, 1)
        val approach = ticksToCycles(ceil(player.location.getDistance(start)).toInt())

        forceMove(player, player.location, start, approach, 30, direction, Animations.IC_RUNNING_1995) {
            animate(player, Animations.HUMAN_JUMP_HURDLE_1603)
            finishDiaryTask(player, DiaryType.VARROCK, 0, 5)
        }
    }
}