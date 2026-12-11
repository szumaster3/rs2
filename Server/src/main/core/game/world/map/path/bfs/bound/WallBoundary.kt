/*
 * Based on rsmod pathfinder (c) 2020 RS Mod, ISC License.
 * Permission to use, copy, modify, and/or distribute this software for any purpose
 * with or without fee is hereby granted, provided that the above copyright notice
 * and this permission notice appear in all copies.
 */
@file:Suppress("DuplicatedCode")

package core.game.world.map.path.bfs.bound

import core.game.world.map.path.ClipMaskSupplier
import core.game.world.map.path.bfs.flag.CollisionFlag

fun reachWall(
    flags: ClipMaskSupplier,
    x: Int,
    y: Int,
    z: Int,
    destX: Int,
    destY: Int,
    srcSize: Int,
    shape: Int,
    rot: Int
): Boolean = when {
    srcSize == 1 && x == destX && y == destY -> true
    srcSize != 1 && destX >= x && srcSize + x - 1 >= destX &&
            destY >= y && srcSize + y - 1 >= destY -> true

    srcSize == 1 -> reachWall1(
        flags,
        x,
        y,
        z,
        destX,
        destY,
        shape,
        rot
    )

    else -> reachWallN(
        flags,
        x,
        y,
        z,
        destX,
        destY,
        srcSize,
        shape,
        rot
    )
}

private fun reachWall1(
    flags: ClipMaskSupplier,
    x: Int,
    y: Int,
    z: Int,
    destX: Int,
    destY: Int,
    shape: Int,
    rot: Int
): Boolean {
    when (shape) {
        0 -> {
            when (rot) {
                0 -> {
                    if (x == destX - 1 && y == destY) {
                        return true
                    }
                    if (x == destX && y == destY + 1 &&
                        (flags[x, y, z] and CollisionFlag.REACH_BLOCK_NORTH) == 0
                    ) return true
                    if (x == destX && y == destY - 1 &&
                        (flags[x, y, z] and CollisionFlag.REACH_BLOCK_SOUTH) == 0
                    ) return true
                }

                1 -> {
                    if (x == destX && y == destY + 1) {
                        return true
                    }
                    if (x == destX - 1 && y == destY &&
                        (flags[x, y, z] and CollisionFlag.REACH_BLOCK_WEST) == 0
                    ) return true
                    if (x == destX + 1 && y == destY &&
                        (flags[x, y, z] and CollisionFlag.REACH_BLOCK_EAST) == 0
                    ) return true
                }

                2 -> {
                    if (x == destX + 1 && y == destY) {
                        return true
                    }
                    if (x == destX && y == destY + 1 &&
                        (flags[x, y, z] and CollisionFlag.REACH_BLOCK_NORTH) == 0
                    ) return true
                    if (x == destX && y == destY - 1 &&
                        (flags[x, y, z] and CollisionFlag.REACH_BLOCK_SOUTH) == 0
                    ) return true
                }

                3 -> {
                    if (x == destX && y == destY - 1) {
                        return true
                    }
                    if (x == destX - 1 && y == destY &&
                        (flags[x, y, z] and CollisionFlag.REACH_BLOCK_WEST) == 0
                    ) return true
                    if (x == destX + 1 && y == destY &&
                        (flags[x, y, z] and CollisionFlag.REACH_BLOCK_EAST) == 0
                    ) return true
                }
            }
        }

        2 -> {
            when (rot) {
                0 -> {
                    if (x == destX - 1 && y == destY) {
                        return true
                    }
                    if (x == destX && y == destY + 1) {
                        return true
                    }
                    if (x == destX + 1 && y == destY &&
                        (flags[x, y, z] and CollisionFlag.REACH_BLOCK_EAST) == 0
                    ) return true
                    if (x == destX && y == destY - 1 &&
                        (flags[x, y, z] and CollisionFlag.REACH_BLOCK_SOUTH) == 0
                    ) return true
                }

                1 -> {
                    if (x == destX - 1 && y == destY &&
                        (flags[x, y, z] and CollisionFlag.REACH_BLOCK_WEST) == 0
                    ) return true
                    if (x == destX && y == destY + 1) {
                        return true
                    }
                    if (x == destX + 1 && y == destY) {
                        return true
                    }
                    if (x == destX && y == destY - 1 &&
                        (flags[x, y, z] and CollisionFlag.REACH_BLOCK_SOUTH) == 0
                    ) return true
                }

                2 -> {
                    if (x == destX - 1 && y == destY &&
                        (flags[x, y, z] and CollisionFlag.REACH_BLOCK_WEST) == 0
                    ) return true
                    if (x == destX && y == destY + 1 &&
                        (flags[x, y, z] and CollisionFlag.REACH_BLOCK_NORTH) == 0
                    ) return true
                    if (x == destX + 1 && y == destY) {
                        return true
                    }
                    if (x == destX && y == destY - 1) {
                        return true
                    }
                }

                3 -> {
                    if (x == destX - 1 && y == destY) {
                        return true
                    }
                    if (x == destX && y == destY + 1 &&
                        (flags[x, y, z] and CollisionFlag.REACH_BLOCK_NORTH) == 0
                    ) return true
                    if (x == destX + 1 && y == destY &&
                        (flags[x, y, z] and CollisionFlag.REACH_BLOCK_EAST) == 0
                    ) return true
                    if (x == destX && y == destY - 1) {
                        return true
                    }
                }
            }
        }

        9 -> {
            if (x == destX && y == destY + 1 &&
                (flags[x, y, z] and CollisionFlag.WALL_SOUTH) == 0
            ) return true
            if (x == destX && y == destY - 1 &&
                (flags[x, y, z] and CollisionFlag.WALL_NORTH) == 0
            ) return true
            if (x == destX - 1 && y == destY &&
                (flags[x, y, z] and CollisionFlag.WALL_EAST) == 0
            ) return true

            return x == destX + 1 && y == destY &&
                    (flags[x, y, z] and CollisionFlag.WALL_WEST) == 0
        }
    }
    return false
}

private fun reachWallN(
    flags: ClipMaskSupplier,
    x: Int,
    y: Int,
    z: Int,
    destX: Int,
    destY: Int,
    srcSize: Int,
    shape: Int,
    rot: Int
): Boolean {
    val east = x + srcSize - 1
    val north = y + srcSize - 1
    when (shape) {
        0 -> {
            when (rot) {
                0 -> {
                    if (x == destX - srcSize && y <= destY && north >= destY) {
                        return true
                    }
                    if (destX in x..east && y == destY + 1 &&
                        (flags[destX, y, z] and CollisionFlag.REACH_BLOCK_NORTH) == 0
                    ) return true
                    if (destX in x..east && y == destY - srcSize &&
                        (flags[destX, north, z] and CollisionFlag.REACH_BLOCK_SOUTH) == 0
                    ) return true
                }

                1 -> {
                    if (destX in x..east && y == destY + 1) {
                        return true
                    }
                    if (x == destX - srcSize && y <= destY && north >= destY &&
                        (flags[east, destY, z] and CollisionFlag.REACH_BLOCK_WEST) == 0
                    ) return true
                    if (x == destX + 1 && y <= destY && north >= destY &&
                        (flags[x, destY, z] and CollisionFlag.REACH_BLOCK_EAST) == 0
                    ) return true
                }

                2 -> {
                    if (x == destX + 1 && y <= destY && north >= destY) {
                        return true
                    }
                    if (destX in x..east && y == destY + 1 &&
                        (flags[destX, y, z] and CollisionFlag.REACH_BLOCK_NORTH) == 0
                    ) return true
                    if (destX in x..east && y == destY - srcSize &&
                        (flags[destX, north, z] and CollisionFlag.REACH_BLOCK_SOUTH) == 0
                    ) return true
                }

                3 -> {
                    if (destX in x..east && y == destY - srcSize) {
                        return true
                    }
                    if (x == destX - srcSize && y <= destY && north >= destY &&
                        (flags[east, destY, z] and CollisionFlag.REACH_BLOCK_WEST) == 0
                    ) return true
                    if (x == destX + 1 && y <= destY && north >= destY &&
                        (flags[x, destY, z] and CollisionFlag.REACH_BLOCK_EAST) == 0
                    ) return true
                }
            }
        }

        2 -> {
            when (rot) {
                0 -> {
                    if (x == destX - srcSize && y <= destY && north >= destY) {
                        return true
                    }
                    if (destX in x..east && y == destY + 1) {
                        return true
                    }
                    if (x == destX + 1 && y <= destY && north >= destY &&
                        (flags[x, destY, z] and CollisionFlag.REACH_BLOCK_EAST) == 0
                    ) return true
                    if (destX in x..east && y == destY - srcSize &&
                        (flags[destX, north, z] and CollisionFlag.REACH_BLOCK_SOUTH) == 0
                    ) return true
                }

                1 -> {
                    if (x == destX - srcSize && y <= destY && north >= destY &&
                        (flags[east, destY, z] and CollisionFlag.REACH_BLOCK_WEST) == 0
                    ) return true
                    if (destX in x..east && y == destY + 1) {
                        return true
                    }
                    if (x == destX + 1 && y <= destY && north >= destY) {
                        return true
                    }
                    if (destX in x..east && y == destY - srcSize &&
                        (flags[destX, north, z] and CollisionFlag.REACH_BLOCK_SOUTH) == 0
                    ) return true
                }

                2 -> {
                    if (x == destX - srcSize && y <= destY && north >= destY &&
                        (flags[east, destY, z] and CollisionFlag.REACH_BLOCK_WEST) == 0
                    ) return true
                    if (destX in x..east && y == destY + 1 &&
                        (flags[destX, y, z] and CollisionFlag.REACH_BLOCK_NORTH) == 0
                    ) return true
                    if (x == destX + 1 && y <= destY && north >= destY) {
                        return true
                    }
                    if (destX in x..east && y == destY - srcSize) {
                        return true
                    }
                }

                3 -> {
                    if (x == destX - srcSize && y <= destY && north >= destY) {
                        return true
                    }
                    if (destX in x..east && y == destY + 1 &&
                        (flags[destX, y, z] and CollisionFlag.REACH_BLOCK_NORTH) == 0
                    ) return true
                    if (x == destX + 1 && y <= destY && north >= destY &&
                        (flags[x, destY, z] and CollisionFlag.REACH_BLOCK_EAST) == 0
                    ) return true
                    if (destX in x..east && y == destY - srcSize) {
                        return true
                    }
                }
            }
        }

        9 -> {
            if (destX in x..east && y == destY + 1 &&
                (flags[destX, y, z] and CollisionFlag.REACH_BLOCK_NORTH) == 0
            ) return true
            if (destX in x..east && y == destY - srcSize &&
                (flags[destX, north, z] and CollisionFlag.REACH_BLOCK_SOUTH) == 0
            ) return true
            if (x == destX - srcSize && y <= destY && north >= destY &&
                (flags[east, destY, z] and CollisionFlag.REACH_BLOCK_WEST) == 0
            ) return true

            return x == destX + 1 && y <= destY && north >= destY &&
                    (flags[x, destY, z] and CollisionFlag.REACH_BLOCK_EAST) == 0
        }
    }
    return false
}

@Suppress("NOTHING_TO_INLINE")
private inline operator fun ClipMaskSupplier.get(
    x: Int,
    y: Int,
    z: Int
): Int {
    return getClippingFlag(z, x, y)
}
