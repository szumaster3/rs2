package content.global.skill.agility.shortcuts.listeners.climbing

import content.global.skill.agility.AgilityHandler
import content.global.skill.agility.shortcuts.data.RockClimb
import content.global.skill.agility.shortcuts.hasShortcutLevel
import core.api.*
import core.api.utils.Vector
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.combat.ImpactHandler
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery as GameScenery
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import shared.consts.Animations
import shared.consts.Scenery

/**
 * Handles rock climbing shortcuts.
 * @author Sir Kermit
 */
class RockClimbListener : InteractionListener {
    override fun defineListeners() {
        on(KHARID_ROCKS, IntType.SCENERY, "climb") { player, node ->
            if (!hasShortcutLevel(player, 38, "climb these rocks")) return@on true
            queueScript(player, 0, QueueStrength.STRONG) {
                val down = node.id == Scenery.ROCKS_9331
                val destination = if (down) KHARID_END else KHARID_START
                val animation = if (down) Animations.DEATH_HUMAN_CLIMBING_DOWN_1148 else Animations.HUMAN_CLIMBING_DOWN_740
                forceMove(player, node.location, destination, 30, 120, Direction.EAST, animation) {
                    resetAnimator(player)
                }
                true
            }
            true
        }

        for (route in RockClimb.values()) {
            on(route.id, IntType.SCENERY, "climb") { player, node ->
                if (!hasShortcutLevel(player, route.requiredLevel(player.location))) return@on true
                val direction = route.direction ?: Vector.betweenLocs(player.location, node.location).toDirection()
                climb(player, route.destination, direction)
                return@on true
            }
        }

        on(Scenery.ROCKS_2231, IntType.SCENERY, "climb") { player, node ->
            if (hasShortcutLevel(player, 15)) handleClimbShortcut(player, node.asScenery())
            return@on true
        }

        on(Scenery.ROCKS_19849, IntType.SCENERY, "climb") { player, _ ->
            if (!hasShortcutLevel(player, 25)) return@on true
            val destination = if (player.location.x <= 2322) Location(2324, 3497, 0) else Location(2322, 3502, 0)
            climb(player, destination, Direction.SOUTH)
            return@on true
        }
    }

    override fun defineDestinationOverrides() {
        setDest(IntType.SCENERY, KHARID_ROCKS, "climb") { _, node ->
            if (node.id == Scenery.ROCKS_9331) KHARID_START else KHARID_END
        }
    }

    private fun handleClimbShortcut(player: Player, scenery: GameScenery) {
        val damage = (getStatLevel(player, Skills.HITPOINTS) / 10.0).toInt()
        val direction = if (player.location.x == 2795) Direction.WEST else Direction.EAST
        val fail = AgilityHandler.hasFailed(player, 1, 0.053)

        val destination = scenery.location.transform(
            if (direction == Direction.WEST) -3 else 3,
            0,
            0
        )

        Pulser.submit(object : Pulse(0, player) {
            override fun pulse(): Boolean {
                val target = if (fail) {
                    sendChat(player, "Ouch")
                    sendMessage(player, "You fall and hurt yourself.")

                    impact(player, damage, ImpactHandler.HitsplatType.NORMAL)
                    impact(player, damage, ImpactHandler.HitsplatType.NORMAL)

                    scenery.location.transform(1, 0, 0)
                } else {
                    destination
                }

                forceMove(
                    player,
                    scenery.location,
                    target,
                    CLIMB_ANIMATION,
                    CLIMB_ANIMATION,
                    Direction.WEST,
                    MOVE_CYCLES
                ).endAnimation = Animation.RESET

                return true
            }
        })
    }

    /**
     * Moves the player across a rock climbing shortcut.
     */
    private fun climb(player: Player, destination: Location, direction: Direction) {
        forceMove(player, destination, MOVE_CYCLES, CLIMB_ANIMATION.id, direction) {
            animate(player, Animation.RESET, true)
        }
    }

    private companion object {
        val KHARID_ROCKS = intArrayOf(Scenery.ROCKS_9331, Scenery.ROCKS_9332)
        val KHARID_START = Location(3307, 3315, 0)
        val KHARID_END = Location(3303, 3315, 0)
        const val MOVE_CYCLES = 13
        val CLIMB_ANIMATION = Animation(Animations.HUMAN_CLIMBING_DOWN_740)
    }
}
