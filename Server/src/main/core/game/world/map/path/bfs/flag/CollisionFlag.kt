/*
 * Based on rsmod pathfinder (c) 2020 RS Mod, ISC License.
 * Permission to use, copy, modify, and/or distribute this software for any purpose
 * with or without fee is hereby granted, provided that the above copyright notice
 * and this permission notice appear in all copies.
 */
@file:Suppress("MemberVisibilityCanBePrivate", "unused")

package core.game.world.map.path.bfs.flag

public object CollisionFlag {

    public const val WALL_NORTH_WEST: Int = 0x1
    public const val WALL_NORTH: Int = 0x2
    public const val WALL_NORTH_EAST: Int = 0x4
    public const val WALL_EAST: Int = 0x8
    public const val WALL_SOUTH_EAST: Int = 0x10
    public const val WALL_SOUTH: Int = 0x20
    public const val WALL_SOUTH_WEST: Int = 0x40
    public const val WALL_WEST: Int = 0x80
    public const val OBJECT: Int = 0x100
    public const val WALL_NORTH_WEST_PROJECTILE_BLOCKER: Int = 0x200
    public const val WALL_NORTH_PROJECTILE_BLOCKER: Int = 0x400
    public const val WALL_NORTH_EAST_PROJECTILE_BLOCKER: Int = 0x800
    public const val WALL_EAST_PROJECTILE_BLOCKER: Int = 0x1000
    public const val WALL_SOUTH_EAST_PROJECTILE_BLOCKER: Int = 0x2000
    public const val WALL_SOUTH_PROJECTILE_BLOCKER: Int = 0x4000
    public const val WALL_SOUTH_WEST_PROJECTILE_BLOCKER: Int = 0x8000
    public const val WALL_WEST_PROJECTILE_BLOCKER: Int = 0x10000
    public const val OBJECT_PROJECTILE_BLOCKER: Int = 0x20000
    public const val FLOOR_DECORATION: Int = 0x40000

    public const val FLOOR: Int = 0x200000

    private const val ROUTE_FLAG_SHIFT = 22
    private const val FLOOR_BLOCKED = FLOOR or FLOOR_DECORATION

    private const val ROUTE_BLOCK_WEST = 0x42240000
    private const val ROUTE_BLOCK_EAST = 0x60240000
    private const val ROUTE_BLOCK_SOUTH = 0x40A40000
    private const val ROUTE_BLOCK_NORTH = 0x48240000
    private const val ROUTE_BLOCK_SOUTH_WEST = 0x43A40000
    private const val ROUTE_BLOCK_SOUTH_EAST = 0x60E40000
    private const val ROUTE_BLOCK_NORTH_WEST = 0x4E240000
    private const val ROUTE_BLOCK_NORTH_EAST = 0x78240000
    private const val ROUTE_BLOCK_NORTH_AND_SOUTH_EAST = 0x4FA40000
    private const val ROUTE_BLOCK_NORTH_AND_SOUTH_WEST = 0x78E40000
    private const val ROUTE_BLOCK_NORTH_EAST_AND_WEST = 0x63E40000
    private const val ROUTE_BLOCK_SOUTH_EAST_AND_WEST = 0x7E240000

    public const val BLOCK_WEST: Int = (ROUTE_BLOCK_WEST ushr ROUTE_FLAG_SHIFT) or FLOOR_BLOCKED
    public const val BLOCK_EAST: Int = (ROUTE_BLOCK_EAST ushr ROUTE_FLAG_SHIFT) or FLOOR_BLOCKED
    public const val BLOCK_SOUTH: Int = (ROUTE_BLOCK_SOUTH ushr ROUTE_FLAG_SHIFT) or FLOOR_BLOCKED
    public const val BLOCK_NORTH: Int = (ROUTE_BLOCK_NORTH ushr ROUTE_FLAG_SHIFT) or FLOOR_BLOCKED
    public const val BLOCK_SOUTH_WEST: Int = (ROUTE_BLOCK_SOUTH_WEST ushr ROUTE_FLAG_SHIFT) or FLOOR_BLOCKED
    public const val BLOCK_SOUTH_EAST: Int = (ROUTE_BLOCK_SOUTH_EAST ushr ROUTE_FLAG_SHIFT) or FLOOR_BLOCKED
    public const val BLOCK_NORTH_WEST: Int = (ROUTE_BLOCK_NORTH_WEST ushr ROUTE_FLAG_SHIFT) or FLOOR_BLOCKED
    public const val BLOCK_NORTH_EAST: Int = (ROUTE_BLOCK_NORTH_EAST ushr ROUTE_FLAG_SHIFT) or FLOOR_BLOCKED
    public const val BLOCK_NORTH_AND_SOUTH_EAST: Int =
        (ROUTE_BLOCK_NORTH_AND_SOUTH_EAST ushr ROUTE_FLAG_SHIFT) or FLOOR_BLOCKED
    public const val BLOCK_NORTH_AND_SOUTH_WEST: Int =
        (ROUTE_BLOCK_NORTH_AND_SOUTH_WEST ushr ROUTE_FLAG_SHIFT) or FLOOR_BLOCKED
    public const val BLOCK_NORTH_EAST_AND_WEST: Int =
        (ROUTE_BLOCK_NORTH_EAST_AND_WEST ushr ROUTE_FLAG_SHIFT) or FLOOR_BLOCKED
    public const val BLOCK_SOUTH_EAST_AND_WEST: Int =
        (ROUTE_BLOCK_SOUTH_EAST_AND_WEST ushr ROUTE_FLAG_SHIFT) or FLOOR_BLOCKED

    /**
     * Wall reach uses low clipping flags, including bit 19, in CollisionMap.method1629.
     */
    private const val REACH_EXTRA_BLOCKER = 0x80000
    public const val REACH_BLOCK_WEST: Int = BLOCK_WEST or REACH_EXTRA_BLOCKER
    public const val REACH_BLOCK_EAST: Int = BLOCK_EAST or REACH_EXTRA_BLOCKER
    public const val REACH_BLOCK_SOUTH: Int = BLOCK_SOUTH or REACH_EXTRA_BLOCKER
    public const val REACH_BLOCK_NORTH: Int = BLOCK_NORTH or REACH_EXTRA_BLOCKER

    /**
     * Additional blockers in the existing server projectile traversal masks.
     * Projectile tracing uses its own grid rather than the client route flags.
     */
    internal const val PROJECTILE_TRAVERSAL_EXTRA: Int = OBJECT_PROJECTILE_BLOCKER or 0x1080000
}
