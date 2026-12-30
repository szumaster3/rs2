package content.global.skill.agility.shortcuts

import content.global.skill.agility.AgilityShortcut
import content.global.skill.agility.forceMoveShortcut
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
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
        forceMoveShortcut(player, start, end, Animation(Animations.ROGUESDEN_CONTORTION_2240)) {
            player.skills.addExperience(Skills.AGILITY, experience, true)
        }
    }
}
