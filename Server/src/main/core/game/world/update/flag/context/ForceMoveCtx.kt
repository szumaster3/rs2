package core.game.world.update.flag.context

import core.cache.def.impl.AnimationDefinition
import core.game.world.map.Direction
import core.game.world.map.Location
import core.tools.cyclesToTicks
import core.tools.ticksToCycles
import kotlin.math.abs

/**
 * A forced movement with a delay and a travel duration measured in client cycles.
 */
data class ForceMoveCtx @JvmOverloads constructor(
    val start: Location,
    val dest: Location,
    val startArrive: Int,
    val destArrive: Int,
    val direction: Direction,
    val allowProjectedLanding: Boolean = true,
) {
    val endCycle: Int get() = startArrive + maxOf(1, destArrive)
    val durationTicks: Int get() = cyclesToTicks(endCycle)

    fun isEncodableFrom(location: Location): Boolean =
        startArrive >= 0 && destArrive >= 0 &&
            startArrive.toLong() + maxOf(1, destArrive) <= 65535L &&
            direction.toInteger() in 0..3 &&
            listOf(start.x - location.x, start.y - location.y,
                dest.x - location.x, dest.y - location.y).all { it in -128..127 }

    fun snapshot(): ForceMoveCtx = copy(start = Location.create(start), dest = Location.create(dest))

    companion object {
        /**
         * Converts a movement speed in tenths of a tile per tick into client cycles.
         */
        @JvmStatic
        fun cyclesForDistance(distance: Double, speed: Int): Int {
            require(distance.isFinite() && distance >= 0.0) { "Invalid force movement distance" }
            if (distance == 0.0) return 0
            require(speed > 0) { "Force movement speed must be positive for a nonzero distance" }
            val ticks = kotlin.math.ceil(distance / (speed * 0.1))
            require(ticks <= Int.MAX_VALUE / ticksToCycles(1)) { "Force movement duration overflows client cycles" }
            return ticksToCycles(ticks.toInt())
        }

        /**
         * Player.method4068 cancels sequences whose opcode 10 is set to abort on movement.
         */
        @JvmStatic
        fun supportsDeferredLanding(animation: Int): Boolean =
            animation <= 0 || AnimationDefinition.forId(animation)?.postAnimationMovement?.let { it != 1 } == true

        /**
         * The force-movement mask supports only the four cardinal facings.
         */
        @JvmStatic
        fun cardinalDirection(start: Location, dest: Location, preferred: Direction?): Direction {
            if (preferred != null && preferred.toInteger() in 0..3) return preferred
            val dx = dest.x - start.x
            val dy = dest.y - start.y
            return if (abs(dx) > abs(dy)) {
                Direction.getDirection(preferred?.stepX ?: dx, 0)
            } else {
                Direction.getDirection(0, preferred?.stepY ?: dy)
            }
        }
    }
}
