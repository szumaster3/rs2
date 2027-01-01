package content.global.skill.agility.shortcuts

import content.global.skill.agility.AgilityHandler
import content.global.skill.agility.AgilityShortcut
import core.api.*
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.Animations
import shared.consts.Sounds
import shared.consts.Scenery as Locs

/**
 * Handles the rope swing shortcut.
 */
@Initializable
class MossGiantRopeShortcut : AgilityShortcut(intArrayOf(Locs.ROPESWING_2322, Locs.ROPESWING_2323), 10, 3.0, "swing-on") {

    override fun handle(player: Player, node: Node, option: String): Boolean {
        val scenery = node.asScenery()

        if (!checkRequirements(player)) return false
        if (!player.location.withinDistance(scenery.location, 4)) {
            sendMessage(player, "You can't reach that.")
            return false
        }
        if (!AgilityHandler.useRope(node.location)) {
            sendMessage(player, "The rope is being used.")
            return false
        }

        run(player, scenery, option, false)
        return true
    }

    override fun run(player: Player, obj: Scenery, option: String, failed: Boolean) {
        val end = if (obj.id == Locs.ROPESWING_2322) Location(2704, 3209, 0) else Location(2709, 3205, 0)

        playAudio(player, Sounds.SWING_ACROSS_2494)
        animateScenery(player, obj, Animations.ROPESWING_LONG_497, true)
        val animId = Animations.FEVER_PLAYER_ROPE_SWING_LAND_SUCCESS_3130
        AgilityHandler.move(player, player.location, end, animationCycles(animId), animId) {
            rewardXP(player, Skills.AGILITY, experience)
            sendMessage(player, "You skillfully swing across.")
            finishDiaryTask(player, DiaryType.KARAMJA, 0, 1)
        }
    }

    override fun getDestination(node: Node?, n: Node): Location {
        return if (n.id == Locs.ROPESWING_2322) Location(2709, 3209, 0) else Location(2705, 3205, 0)
    }
}
