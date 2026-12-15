package content.global.skill.agility.shortcuts.listeners.jumping

import content.global.skill.agility.shortcuts.animCycles
import content.global.skill.agility.shortcuts.canUseShortcut
import content.global.skill.agility.shortcuts.data.BasaltPath
import content.global.skill.agility.shortcuts.data.SteppingStone
import content.global.skill.agility.shortcuts.forceMoveShortcut
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import shared.consts.Animations

/**
 * Handles stepping stones and basalt paths.
 * @author Ceikry
 * @author Woah (original BasaltRockShortcut)
 */
class SteppingStoneListener : InteractionListener {
    override fun defineListeners() {
        for (stone in SteppingStone.values()) {
            on(stone.ids, IntType.SCENERY, stone.option) { player, _ ->
                val destination = stone.destination(player.location) ?: return@on false
                if (player.skills.getLevel(Skills.AGILITY) < stone.level) {
                    sendMessage(player, "You need an agility level of ${stone.level} for this shortcut.")
                    return@on true
                }
                closeAllInterfaces(player)
                jumpNext(player, destination)
                return@on true
            }
        }

        for (path in BasaltPath.values()) {
            on(path.id, IntType.SCENERY, path.option) { player, _ ->
                if (!canUseShortcut(player, 1)) return@on true
                queueScript(player, 1, QueueStrength.SOFT) {
                    val destination = when (player.location) {
                        path.from -> path.to
                        path.to -> path.from
                        else -> {
                            sendMessage(player, "I can't reach.")
                            return@queueScript stopExecuting(player)
                        }
                    }
                    faceLocation(player, destination)
                    forceMoveShortcut(player, player.location, destination, Animation(Animations.HUMAN_STEPPINGSTONEJUMP_769))
                    stopExecuting(player)
                }
                return@on true
            }
        }
    }

    override fun defineDestinationOverrides() {
        for (path in BasaltPath.values()) {
            setDest(IntType.SCENERY, intArrayOf(path.id), path.option) { _, _ -> path.to }
        }
    }

    /**
     * Starts the next jump only after the previous stone has been reached.
     */
    private fun jumpNext(player: Player, destination: Location) {
        val start = player.location
        if (start == destination) return
        val next = start.transform(
            (destination.x - start.x).coerceIn(-1, 1),
            (destination.y - start.y).coerceIn(-1, 1),
            0
        )
        player.locks.lockTeleport((animCycles(ANIMATION) + 29) / 30 + 1)
        forceMoveShortcut(player, start, next, ANIMATION) {
            jumpNext(player, destination)
        }
    }

    private companion object {
        val ANIMATION = Animation(Animations.HUMAN_SPOT_JUMP_741)
    }
}
