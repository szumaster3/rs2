package core.game.world.map.path

import core.game.world.map.path.bfs.collision.CollisionStrategies
import core.game.world.map.path.bfs.collision.CollisionStrategy

/**
 * Supplies collision flags with revision 578 route-blocking bits.
 * Custom clipping suppliers that expose only movement flags do not implement this interface.
 */
interface RouteClipMaskSupplier : ClipMaskSupplier {
    val usesRouteBlockers: Boolean get() = true
}

internal fun ClipMaskSupplier.usesRouteBlockers(): Boolean =
    this is RouteClipMaskSupplier && usesRouteBlockers

internal fun ClipMaskSupplier.routeCollisionStrategy(): CollisionStrategy =
    if (usesRouteBlockers()) CollisionStrategies.RouteBlocker else CollisionStrategies.Normal

internal fun ClipMaskSupplier.routeMovementStrategy(): CollisionStrategy =
    if (usesRouteBlockers()) CollisionStrategies.RouteMovement else CollisionStrategies.Normal
