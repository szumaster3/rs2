package content.global.skill.agility.shortcuts

import content.global.skill.agility.AgilityShortcut
import content.global.skill.agility.forceMoveShortcut
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import shared.consts.Animations

/**
 * Handles the Oo'glog wall rock passage shortcut.
 */
@Initializable
class OoglogRockPassageShortcut : AgilityShortcut(intArrayOf(29099), 29, 0.0, "squeeze-through") {

    override fun run(player: Player, obj: Scenery, option: String, failed: Boolean) {
        val start = player.location
        val end = start.transform(0, if (start.y == 2871) -2 else 2, 0)
        forceMoveShortcut(player, start, end, Animation(Animations.ROGUESDEN_CONTORTION_2240))
    }
}