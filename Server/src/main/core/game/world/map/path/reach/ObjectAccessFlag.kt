/*
 * Based on rsmod pathfinder (c) 2020 RS Mod, ISC License.
 * Permission to use, copy, modify, and/or distribute this software for any purpose
 * with or without fee is hereby granted, provided that the above copyright notice
 * and this permission notice appear in all copies.
 */
package core.game.world.map.path.reach

/**
 * @author Kris | 15/01/2022
 */
public object ObjectAccessFlag {
    public const val BLOCK_NORTH: Int = 0x1
    public const val BLOCK_EAST: Int = 0x2
    public const val BLOCK_SOUTH: Int = 0x4
    public const val BLOCK_WEST: Int = 0x8

    /**
     * Rotates the scenery access mask using the revision 578 client rule.
     */
    public fun rotate(mask: Int, rotation: Int): Int =
        if (rotation == 0) mask else ((mask shl rotation) and 0xF) + (mask shr (4 - rotation))
}
