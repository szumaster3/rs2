package content.global.skill.agility.shortcuts.data

import core.game.world.map.Location
import shared.consts.Scenery

internal enum class BalanceLog(
    val id: Int,
    val level: Int,
    val experience: Double,
    val start: Location,
    val end: Location,
    val option: String
) {
    LOG_2296(Scenery.LOG_BALANCE_2296, 20, 5.0, Location(2598, 3477, 0), Location(2603, 3477, 0), "walk-across"),
    LOG_2332(Scenery.A_WOODEN_LOG_2332, 1, 1.0, Location(2910, 3049, 0), Location(2906, 3049, 0), "cross"),
    LOG_3933(Scenery.LOG_BALANCE_3933, 45, 1.0, Location(2290, 3232, 0), Location(2290, 3239, 0), "cross"),
    LOG_3932(Scenery.LOG_BALANCE_3932, 45, 1.0, Location(2258, 3250, 0), Location(2264, 3250, 0), "cross"),
    LOG_3931(Scenery.LOG_BALANCE_3931, 45, 1.0, Location(2202, 3237, 0), Location(2196, 3237, 0), "cross");

    // At equal distances both selections historically use the end tile.
    fun entrance(from: Location) = if (from.getDistance(start) < from.getDistance(end)) start else end

    fun destination(from: Location) = if (from.getDistance(start) <= from.getDistance(end)) end else start
}
