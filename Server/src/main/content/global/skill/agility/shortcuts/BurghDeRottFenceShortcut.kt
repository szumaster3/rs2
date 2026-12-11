package content.global.skill.agility.shortcuts

import content.global.skill.agility.AgilityShortcut
import content.global.skill.agility.forceMoveShortcut
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.world.map.Direction
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import shared.consts.Animations

/**
 * Handles the low fence shortcut.
 */
@Initializable
class BurghDeRottFenceShortcut : AgilityShortcut(intArrayOf(12776), 25, 0.0, "jump-over") {

    override fun run(player: Player, scenery: Scenery, option: String, failed: Boolean) {
        val direction = if (player.location.x == 3473) Direction.EAST else Direction.WEST
        forceMoveShortcut(player, player.location, player.location.transform(direction, 1),
            Animation(Animations.WILD_DITCH_JUMP_6132), direction)
    }
}
