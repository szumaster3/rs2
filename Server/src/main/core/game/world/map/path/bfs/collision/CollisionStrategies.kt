/*
 * Based on rsmod pathfinder (c) 2020 RS Mod, ISC License.
 * Permission to use, copy, modify, and/or distribute this software for any purpose
 * with or without fee is hereby granted, provided that the above copyright notice
 * and this permission notice appear in all copies.
 */
@file:Suppress("unused")

package core.game.world.map.path.bfs.collision

public object CollisionStrategies {
    public val Normal: CollisionStrategy = NormalBlockFlagCollision()
    internal val RouteBlocker: CollisionStrategy = RouteBlockFlagCollision(Normal)
    internal val RouteMovement: CollisionStrategy = RouteMovementFlagCollision

    internal fun withRouteBlockers(delegate: CollisionStrategy): CollisionStrategy =
        if (delegate === Normal) RouteBlocker else RouteBlockFlagCollision(delegate)
    public val Blocked: CollisionStrategy = BlockedFlagCollision()
    public val Fly: CollisionStrategy = LineOfSightBlockFlagCollision()
    public val Indoors: CollisionStrategy = IndoorsFlagCollision()
    public val Outdoors: CollisionStrategy = OutdoorsFlagCollision()
}
