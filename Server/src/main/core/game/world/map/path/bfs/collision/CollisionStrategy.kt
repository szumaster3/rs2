/*
 * Based on rsmod pathfinder (c) 2020 RS Mod, ISC License.
 * Permission to use, copy, modify, and/or distribute this software for any purpose
 * with or without fee is hereby granted, provided that the above copyright notice
 * and this permission notice appear in all copies.
 */
package core.game.world.map.path.bfs.collision

public interface CollisionStrategy {
    public fun canMove(tileFlag: Int, blockFlag: Int): Boolean
}

public class NormalBlockFlagCollision : CollisionStrategy {
    override fun canMove(tileFlag: Int, blockFlag: Int): Boolean {
        return (tileFlag and blockFlag) == 0
    }
}
