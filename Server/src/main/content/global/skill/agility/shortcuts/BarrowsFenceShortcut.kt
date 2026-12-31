package content.global.skill.agility.shortcuts

import content.data.Quests
import core.api.animationCycles
import core.api.forceMove

import content.global.skill.agility.AgilityShortcut
import core.api.hasRequirement
import core.api.sendDialogue
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.world.map.Direction
import core.plugin.Initializable
import shared.consts.Animations

/**
 * Handles the barrows shortcut.
 */
@Initializable
class BarrowsFenceShortcut : AgilityShortcut(intArrayOf(18411), 1, 0.0, "climb-over") {

    override fun run(player: Player, scenery: Scenery, option: String, failed: Boolean) {
        if (!hasRequirement(player, Quests.IN_AID_OF_THE_MYREQUE.questName)) {
            sendDialogue(player, "Um... those vampyres don't look very nice. I'm not going through here.")
            return
        }
        val direction = if (player.location.y < 3264) Direction.NORTH else Direction.SOUTH
        val animId = Animations.LUC2_PLAYER_WALK_THROUGH_PAINTING_10980
        val destination = player.location.transform(direction, 1)
        forceMove(player, player.location, destination, 0, animationCycles(animId), direction, animId)
    }
}