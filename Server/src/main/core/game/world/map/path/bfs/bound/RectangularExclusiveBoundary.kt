/*
 * Based on rsmod pathfinder (c) 2020 RS Mod, ISC License.
 * Permission to use, copy, modify, and/or distribute this software for any purpose
 * with or without fee is hereby granted, provided that the above copyright notice
 * and this permission notice appear in all copies.
 */
package core.game.world.map.path.bfs.bound

import core.game.world.map.path.ClipMaskSupplier

/**
 * @author Kris | 12/09/2021
 */
internal fun reachExclusiveRectangle(
    flags: ClipMaskSupplier,
    x: Int,
    y: Int,
    z: Int,
    accessBitMask: Int,
    destX: Int,
    destY: Int,
    srcSize: Int,
    destWidth: Int,
    destHeight: Int
): Boolean {
    if (RectangleBoundaryUtils.collides(x, y, destX, destY, srcSize, srcSize, destWidth, destHeight)) return false
    // Revision 578 checks the destination edge for exclusive reach at every mover size.
    return RectangleBoundaryUtils.reachRectangleN(
        flags, x, y, z, accessBitMask, destX, destY, srcSize, srcSize, destWidth, destHeight
    )
}
