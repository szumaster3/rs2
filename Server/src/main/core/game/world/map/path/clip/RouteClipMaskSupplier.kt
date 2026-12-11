package core.game.world.map.path.clip

import core.game.world.map.path.ClipMaskSupplier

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
    if (usesRouteBlockers()) ClipStrategies.RouteBlocker else ClipStrategies.Normal

internal fun ClipMaskSupplier.routeMovementStrategy(): CollisionStrategy =
    if (usesRouteBlockers()) ClipStrategies.RouteMovement else ClipStrategies.Normal
