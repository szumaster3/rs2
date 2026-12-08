package content.global.skill.agility.shortcuts

import content.global.skill.agility.AgilityHandler
import content.global.skill.agility.AgilityShortcut
import core.api.finishDiaryTask
import core.api.queueScript
import core.api.stopExecuting
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import shared.consts.Animations

/**
 * Represents the fence jump shortcut.
 * @author Vexia (original FenceJumpShortcut)
 */
@Initializable
class VarrockFenceJumpShortcut : AgilityShortcut(intArrayOf(9300), 13, 0.0, "jump-over") {

    override fun run(player: Player, scenery: Scenery, option: String, failed: Boolean) {
        player.faceLocation(scenery.location)
        queueScript(player, delay = 1, strength = QueueStrength.WEAK) { _ ->
            player.animate(jumpAnim)
            finishDiaryTask(player, DiaryType.VARROCK, 0, 5)
            return@queueScript stopExecuting(player)
        }

        AgilityHandler.forceWalk(
            player,
            -1,
            if (player.location.y >= 3335) locations[1] else locations[0],
            if (player.location.y >= 3335) locations[2] else locations[3],
            runningAnim,
            18,
            0.0,
            null
        )
    }

    companion object {
        private val runningAnim = Animation(Animations.IC_RUNNING_1995)
        private val jumpAnim = Animation(Animations.HUMAN_JUMP_HURDLE_1603)
        private val locations =
            arrayOf(Location(3240, 3331, 0), Location(3240, 3338, 0), Location(3240, 3334, 0), Location(3240, 3335, 0))
    }
}
