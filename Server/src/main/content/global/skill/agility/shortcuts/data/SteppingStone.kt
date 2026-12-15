package content.global.skill.agility.shortcuts.data

import core.game.world.map.Location
import shared.consts.Scenery

internal enum class SteppingStone(
    val ids: IntArray,
    val option: String,
    val level: Int,
    val start: Location,
    val end: Location,
) {
    CROSSING(
        intArrayOf(Scenery.STEPPING_STONES_2335, Scenery.STEPPING_STONES_2333),
        "cross",
        30,
        Location(2925, 2947, 0),
        Location(2925, 2951, 0)
    ),
    STONE(
        intArrayOf(Scenery.STONE_9315),
        "jump-onto",
        31,
        Location(3149, 3363, 0),
        Location(3154, 3363, 0)
    );

    fun destination(origin: Location): Location? = when (origin) {
        start -> end
        end -> start
        else -> null
    }
}
