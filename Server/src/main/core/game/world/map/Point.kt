package core.game.world.map

import core.game.world.map.path.Path

/**
 * Represents a point.
 *
 * A waypoint can carry a direction without being a movement step. Only queued
 * steps with explicit deltas move an entity relative to its current tile.
 *
 * @author Emperor
 */
class Point(
    val x: Int,
    val y: Int,
    val direction: Direction?,
    val diffX: Int,
    val diffY: Int,
    var isRunDisabled: Boolean,
    val stepValidation: Path.StepValidation?
) {
    constructor(x: Int, y: Int) : this(x, y, null)

    constructor(x: Int, y: Int, direction: Direction?) : this(x, y, direction, 0, 0)

    constructor(x: Int, y: Int, direction: Direction?, diffX: Int, diffY: Int) :
        this(x, y, direction, diffX, diffY, false)

    constructor(x: Int, y: Int, direction: Direction?, diffX: Int, diffY: Int, runDisabled: Boolean) :
        this(x, y, direction, diffX, diffY, runDisabled, null)
}
