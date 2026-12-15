package content.global.skill.agility.shortcuts.listeners.climbing

import content.global.skill.agility.shortcuts.canUseShortcut
import content.global.skill.agility.shortcuts.hasShortcutLevel
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.skill.Skills
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import shared.consts.Animations
import shared.consts.Scenery

/**
 * Handles the weathered wall and Watchtower trellis.
 */
class WallClimbListener : InteractionListener {
    override fun defineListeners() {
        on(Scenery.TRELLIS_20056, IntType.SCENERY, "climb-up") { player, _ ->
            if (!canUseShortcut(player, 18)) return@on true
            animate(player, trellisAnimation)
            sendMessage(player, "You climb up the wall...")
            queueScript(player, 2) {
                teleport(player, watchtowerExit)
                rewardXP(player, Skills.AGILITY, 31.0)
                sendMessage(player, "...and squeeze in through the window.")
                return@queueScript stopExecuting(player)
            }
            return@on true
        }

        on(WEATHERED_WALL, IntType.SCENERY, "jump-up", "jump-down") { player, node ->
            if (!hasShortcutLevel(player, 58, "climb this wall")) return@on true

            val isJumpingUp = node.id == Scenery.WEATHERED_WALL_9308
            val destination = if (isJumpingUp) Location(3671, 9888, 2) else Location(3670, 9888, 3)

            player.lock(3)
            GameWorld.Pulser.submit(object : Pulse(1, player) {
                var counter = 0
                override fun pulse(): Boolean {
                    when (counter++) {
                        0 -> player.animate(if (isJumpingUp) FIRST_ANIM else UP_ANIM)
                        1 -> {
                            if (isJumpingUp) player.animate(SECOND_ANIM)
                            player.properties.teleportLocation = destination
                            return true
                        }
                    }
                    return false
                }
            })
            return@on true
        }
    }

    private companion object {
        val watchtowerExit = Location.create(2548, 3117, 1)
        val trellisAnimation = Animation.create(Animations.HUMAN_REACHFORLADDER_828)
        val WEATHERED_WALL = intArrayOf(Scenery.WEATHERED_WALL_9307, Scenery.WEATHERED_WALL_9308)
        val FIRST_ANIM: Animation = Animation(Animations.AGILITY_SHORTCUT_WALL_JUMPDOWN_2586)
        val SECOND_ANIM: Animation = Animation(Animations.AGILITY_SHORTCUT_WALL_JUMPDOWN2_2588)
        val UP_ANIM: Animation = Animation(Animations.HUMAN_CLIMBING_737)
    }
}
