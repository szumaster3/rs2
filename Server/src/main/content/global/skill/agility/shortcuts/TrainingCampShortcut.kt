package content.global.skill.agility.shortcuts

import content.global.skill.agility.AgilityShortcut
import core.api.animationCycles
import core.api.forceMove
import core.api.rewardXP
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.plugin.Initializable
import core.tools.ticksToCycles
import kotlin.math.ceil
import shared.consts.Animations
import shared.consts.Scenery.LOOSE_RAILING_19171

/**
 * Handles the combat training wall shortcut.
 */
@Initializable
class TrainingCampShortcut : AgilityShortcut(intArrayOf(LOOSE_RAILING_19171), 1, 1.0, "squeeze-through") {

    override fun run(player: Player, scenery: Scenery, option: String, failed: Boolean) {
        val start = if (player.location.x <= 2522) scenery.location else scenery.location.transform(1, 0, 0)
        val end = start.transform(if (player.location.x <= 2522) 1 else -1, 0, 0)
        val animId = Animations.ROGUESDEN_CONTORTION_2240
        val approach = ticksToCycles(ceil(player.location.getDistance(start)).toInt())
        forceMove(player, start, end, approach, animationCycles(animId), null, animId) {
            rewardXP(player, Skills.AGILITY, experience)
        }
    }
}
