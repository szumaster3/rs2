package content.global.skill.agility

import core.api.animate
import core.api.forceMove
import core.game.node.entity.player.Player
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.ForceMoveCtx
import shared.consts.Animations

/**
 * Force-moves the player through a shortcut.
 *
 * If the player is not standing on [start], they first walk there.
 * The shortcut animation and movement then begin together.
 *
 * @param player the player using the shortcut.
 * @param start the tile where the traversal begins.
 * @param destination the tile where the traversal ends.
 * @param animation the animation played while crossing.
 * @param direction the direction to face while crossing, or `null` for no explicit direction.
 * @param cycles the travel time in client cycles (30 cycles = 1 game tick).
 * Defaults to one full pass of [animation].
 * @param onArrival optional callback run when the traversal finishes.
 */
internal fun forceMoveShortcut(
    player: Player,
    start: Location,
    destination: Location,
    animation: Animation,
    direction: Direction? = null,
    cycles: Int = animCycles(animation),
    onArrival: (() -> Unit)? = null,
) {
    val origin = Location.create(player.location)
    val entrance = Location.create(start)
    val end = Location.create(destination)
    fun traverse() {
        if (cycles > animCycles(animation)) {
            // Reapply non-looping travel sequences when the route takes multiple passes.
            forceMove(player, entrance, end, 0, cycles, direction, animation.id, onArrival)
        } else {
            forceMove(player, entrance, end, 0, cycles, direction, animation, onArrival)
        }
    }
    if (origin == entrance) {
        traverse()
    } else {
        val approach = ForceMoveCtx.cyclesForDistance(origin.getDistance(entrance), 10)
        forceMove(player, origin, entrance, 0, approach, null, Animations.HUMAN_WALK_F_819) {
            traverse()
        }
    }
}

/**
 * Handles the hidden part of a shortcut, e.g. while the player is inside a tunnel.
 *
 * Both movement points are set to [destination], so there is no visible travel.
 * The player keeps the [animation] pose for the given time.
 *
 * @param player the player using the shortcut.
 * @param destination the tile where the player comes out.
 * @param animation the pose played while hidden.
 * @param cycles the total duration in client cycles, treated as at least 1.
 * @param direction the direction the player faces.
 * @param onArrival callback run when this phase finishes.
 */
internal fun forceMoveHidden(
    player: Player,
    destination: Location,
    animation: Animation,
    cycles: Int,
    direction: Direction,
    onArrival: () -> Unit,
) {
    forceMove(player, destination, destination, cycles.coerceAtLeast(1) - 1, 1, direction, animation, onArrival)
}

/**
 * Gets the length of a single pass of an animation.
 *
 * @param animation the animation to measure.
 * @return the length in client cycles (at least 1), or 30 if the value is unavailable.
 */
internal fun animCycles(animation: Animation): Int =
    animation.definition?.cycles?.coerceAtLeast(1) ?: 30

/**
 * Plays the exit animation of a shortcut and locks the player
 * for its duration plus one tick, so movement cannot interrupt it.
 *
 * @param player the player leaving the shortcut.
 * @param animation the exit animation.
 */
internal fun finishShortcut(player: Player, animation: Animation) {
    animate(player, animation, true)
    player.locks.lockStationaryAnimation((animation.definition?.fullDurationTicks ?: animation.duration) + 1)
}