package content.global.skill.agility.shortcuts.data

import core.game.world.map.Direction
import core.game.world.map.Location
import shared.consts.Scenery

internal enum class RockClimb(
    val id: Int,
    private val level: Int,
    val destination: Location,
    val direction: Direction? = null,
) {
    ROCKS_9335(Scenery.ROCKS_9335, 1, Location(3427, 3478, 0), Direction.WEST),
    ROCKS_9336(Scenery.ROCKS_9336, 1, Location(3424, 3476, 0), Direction.WEST),
    HANDHOLDS_26327(Scenery.ROCKY_HANDHOLDS_26327, 60, Location(2942, 3768, 0)),
    HANDHOLDS_26328(Scenery.ROCKY_HANDHOLDS_26328, 60, Location(2950, 3767, 0)),
    HANDHOLDS_26324(Scenery.ROCKY_HANDHOLDS_26324, 60, Location(2928, 3757, 0)),
    HANDHOLDS_26323(Scenery.ROCKY_HANDHOLDS_26323, 60, Location(2927, 3761, 0)),
    ROCKS_9297(Scenery.ROCKS_9297, 0, Location(2346, 3300, 0)),
    ROCKS_9296(Scenery.ROCKS_9296, 0, Location(2344, 3294, 0));

    fun requiredLevel(origin: Location): Int {
        if (this != ROCKS_9296 && this != ROCKS_9297) return level
        return when (origin) {
            Location(2346, 3300, 0), Location(2344, 3294, 0) -> 59
            Location(2338, 3281, 0), Location(2338, 3286, 0) -> 85
            Location(2332, 3252, 0), Location(2338, 3253, 0) -> 68
            else -> level
        }
    }
}
