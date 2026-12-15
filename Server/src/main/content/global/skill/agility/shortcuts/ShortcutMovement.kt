package content.global.skill.agility.shortcuts

import content.global.skill.agility.AgilityHandler
import core.api.animate
import core.api.clearLogoutListener
import core.api.forceMove
import core.api.lock
import core.api.registerLogoutListener
import core.api.rewardXP
import core.api.sendMessage
import core.game.node.entity.impl.ForceMoveSequence
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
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
        forceMoveShortcut(player, entrance, end, 0, cycles, direction, animation, onArrival)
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

/**
 * Plays a single movement mask with separate approach and travel times in client cycles.
 */
internal fun forceMoveShortcut(
    player: Player,
    start: Location,
    destination: Location,
    approachCycles: Int,
    travelCycles: Int,
    direction: Direction?,
    animation: Animation,
    onArrival: (() -> Unit)? = null,
) {
    if (approachCycles > 0 || travelCycles > animCycles(animation)) {
        // Delay the travel animation until the approach ends, or repeat it on long crossings.
        forceMove(player, start, destination, approachCycles, travelCycles, direction, animation.id, onArrival)
    } else {
        forceMove(player, start, destination, 0, travelCycles, direction, animation, onArrival)
    }
}

/**
 * Runs a speed-based course segment, including delayed starts and off-route landings.
 */
internal fun forceMoveShortcut(
    player: Player,
    start: Location,
    destination: Location,
    animation: Animation,
    speed: Int,
    direction: Direction? = null,
    approachAnimation: Animation = ForceMoveSequence.WALK_ANIMATION,
    landing: Location = destination,
    delay: Int = 0,
    lockOnStart: Boolean = true,
    onFinished: ((Boolean) -> Unit)? = null,
): ForceMoveSequence = forceMove(
    player, start, destination, approachAnimation, animation, direction, speed,
    landing = landing, delay = delay, lockOnStart = lockOnStart, onFinished = onFinished,
)

/**
 * Awards course progress on arrival and releases the logout handler on cancellation.
 */
internal fun crossCourseObstacle(
    player: Player,
    courseIndex: Int,
    start: Location,
    end: Location,
    anim: Animation,
    speed: Int,
    experience: Double,
    message: String?,
    delay: Int = 0,
    direction: Direction? = null,
): ForceMoveSequence {
    registerLogoutListener(player, "forcewalk") { p -> p.location = player.location.transform(0, 0, 0) }
    lock(player, start.getDistance(end).toInt() * 3)
    return forceMoveShortcut(player, start, end, anim, speed, direction, delay = delay, lockOnStart = false) { completed ->
        try {
            if (completed) {
                message?.let { sendMessage(player, it) }
                if (experience > 0.0) {
                    if (delay < 1) player.skills.addExperience(Skills.AGILITY, experience, true)
                    else rewardXP(player, Skills.AGILITY, experience)
                }
                AgilityHandler.setObstacleFlag(player, courseIndex)
            }
        } finally {
            clearLogoutListener(player, "forcewalk")
        }
    }
}
