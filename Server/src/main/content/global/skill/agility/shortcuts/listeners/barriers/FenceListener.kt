package content.global.skill.agility.shortcuts.listeners.barriers

import content.data.Quests
import content.global.skill.agility.shortcuts.canUseShortcut
import content.global.skill.agility.shortcuts.forceMoveShortcut
import content.global.skill.agility.shortcuts.hasShortcutLevel
import core.api.hasRequirement
import core.api.sendDialogue
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import shared.consts.Animations
import shared.consts.Scenery

/**
 * Handles short fence and wall crossings.
 * @author Vexia (original CrumblingWallShortcut)
 */
class FenceListener : InteractionListener {
    override fun defineListeners() {
        on(Scenery.BROKEN_FENCE_18411, IntType.SCENERY, "climb-over") { player, _ ->
            if (!hasRequirement(player, Quests.IN_AID_OF_THE_MYREQUE.questName)) {
                sendDialogue(player, "Um... those vampyres don't look very nice. I'm not going through here.")
                return@on true
            }

            val direction = if (player.location.y < 3264) Direction.NORTH else Direction.SOUTH

            cross(player, direction, Animations.LUC2_PLAYER_WALK_THROUGH_PAINTING_10980)
            return@on true
        }

        on(Scenery.LOW_FENCE_12776, IntType.SCENERY, "jump-over") { player, _ ->
            if (!hasShortcutLevel(player, 25)) return@on true

            val direction = if (player.location.x == 3473) Direction.EAST else Direction.WEST

            cross(player, direction, Animations.WILD_DITCH_JUMP_6132)
            true
        }

        on(Scenery.CRUMBLING_WALL_11844, IntType.SCENERY, "climb-over") { player, node ->
            if (!canUseShortcut(player, 5)) return@on true
            val dir = Direction.getDirection(player.location, node.location)
            cross(player, dir, Animations.LUC2_PLAYER_WALK_THROUGH_PAINTING_10980, 2)
            return@on true
        }

        on(Scenery.FENCE_31149, IntType.SCENERY, "squeeze-under") { player, node ->
            val right = player.location.x > node.location.x

            val start = Location(if (right) 3296 else player.location.x, 3498, player.location.z)
            val dest = Location(if (right) 3295 else 3296, 3498, player.location.z)

            forceMoveShortcut(
                player,
                start,
                dest,
                Animation(Animations.PLAYER_SNEAKS_THROUGH_FENCE_REVERSED_9221)
            )
            return@on true
        }
    }

    private fun cross(player: Player, direction: Direction, animation: Int, distance: Int = 1) {
        val start = player.location
        forceMoveShortcut(player, start, start.transform(direction, distance), Animation(animation), direction)
    }
}
