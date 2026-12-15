package content.global.skill.agility.shortcuts.data

import core.game.world.map.Direction
import core.game.world.map.Location
import shared.consts.Scenery

internal class JumpRoute(val start: Location, val end: Location, val direction: Direction) {
    val takeoff: Location = start.transform(direction, 2)
}

internal enum class RunningJump(val id: Int, val level: Int, private val forward: JumpRoute, private val reverse: JumpRoute) {
    VARROCK(
        Scenery.FENCE_9300, 13,
        JumpRoute(Location(3240, 3331, 0), Location(3240, 3335, 0), Direction.NORTH),
        JumpRoute(Location(3240, 3338, 0), Location(3240, 3334, 0), Direction.SOUTH),
    ),
    TAVERLEY(
        Scenery.STRANGE_FLOOR_9294, 80,
        JumpRoute(Location(2877, 9813, 0), Location(2881, 9813, 0), Direction.EAST),
        JumpRoute(Location(2881, 9813, 0), Location(2877, 9813, 0), Direction.WEST),
    );

    fun route(from: Location): JumpRoute = when (this) {
        VARROCK -> if (from.y < 3335) forward else reverse
        TAVERLEY -> if (from.x < 2880) forward else reverse
    }
}
