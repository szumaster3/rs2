/*
 * Based on rsmod pathfinder (c) 2020 RS Mod, ISC License.
 * Permission to use, copy, modify, and/or distribute this software for any purpose
 * with or without fee is hereby granted, provided that the above copyright notice
 * and this permission notice appear in all copies.
 */
package core.game.world.map.path.search

import core.game.world.map.Point
import java.util.ArrayDeque

internal class Route(
    val coords: ArrayDeque<Point>,
    val alternative: Boolean,
    val success: Boolean
)
