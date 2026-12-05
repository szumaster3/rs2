/*
 * Based on rsmod pathfinder (c) 2020 RS Mod, ISC License.
 * Permission to use, copy, modify, and/or distribute this software for any purpose
 * with or without fee is hereby granted, provided that the above copyright notice
 * and this permission notice appear in all copies.
 */
package core.game.world.map.path.bfs.bound

import core.game.world.map.path.ClipMaskSupplier

fun reachRectangle(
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
): Boolean = when {
    srcSize > 1 -> {
        RectangleBoundaryUtils
            .collides(x, y, destX, destY, srcSize, srcSize, destWidth, destHeight) ||
                RectangleBoundaryUtils.reachRectangleN(
                    flags,
                    x,
                    y,
                    z,
                    accessBitMask,
                    destX,
                    destY,
                    srcSize,
                    srcSize,
                    destWidth,
                    destHeight
                )
    }

    else ->
        RectangleBoundaryUtils
            .collides(x, y, destX, destY, srcSize, srcSize, destWidth, destHeight) ||
                RectangleBoundaryUtils.reachRectangle1(
                    flags,
                    x,
                    y,
                    z,
                    accessBitMask,
                    destX,
                    destY,
                    destWidth,
                    destHeight
                )
}
