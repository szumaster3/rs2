package core.game.world.map.build

import core.game.world.map.RegionManager
import core.game.world.map.path.bfs.flag.CollisionFlag
import kotlin.math.max

/**
 * Holds a region's flags like clipping and members.
 * Supports local (0..63) and global flags.
 *
 * @author Emperor
 */
class RegionFlags(
    val plane: Int,
    val baseX: Int,
    val baseY: Int,
    private val projectile: Boolean = false
) {

    /**
     * True if region is members-only.
     */
    var members: Boolean = false

    /**
     * Optional landscape data for the region.
     */
    var landscape: Array<BooleanArray>? = null

    private val regionId = ((baseX shr 6) shl 8) or (baseY shr 6)
    private val planeOffset = plane * 64 * 64

    /**
     * Identifies scenery by its effective clipping plane and placement.
     * Reapplying the same placement must not add another clipping source.
     */
    data class ClipSource(
        val regionId: Int,
        val plane: Int,
        val localX: Int,
        val localY: Int,
        val objectId: Int,
        val type: Int,
        val rotation: Int
    )

    companion object {
        const val TILE_OBJECT = CollisionFlag.FLOOR_DECORATION
        const val EMPTY_TILE = 0
        const val SOLID_TILE = CollisionFlag.FLOOR
        const val OBJ_10_PROJECTILE = CollisionFlag.OBJECT_PROJECTILE_BLOCKER
        const val OBJ_10 = CollisionFlag.OBJECT
        private const val PROJECTILE_WALL_SHIFT = 9
        private const val ROUTE_WALL_SHIFT = 22
    }

    constructor(plane: Int, x: Int, y: Int) : this(plane, x, y, false)

    /**
     * Flag a solid tile.
     */
    fun flagSolidTile(x: Int, y: Int) = flag(x, y, SOLID_TILE)

    /**
     * Flag an empty tile.
     */
    fun flagEmptyTile(x: Int, y: Int) = flag(x, y, EMPTY_TILE)

    /**
     * Flag a tile object (type 22).
     */
    @JvmOverloads
    fun flagTileObject(x: Int, y: Int, source: ClipSource? = null) = flag(x, y, TILE_OBJECT, source)

    /**
     * Unflag a tile object.
     */
    @JvmOverloads
    fun unflagTileObject(x: Int, y: Int, source: ClipSource? = null) = unflag(x, y, TILE_OBJECT, source)

    /**
     * Flag a solid object.
     *
     * @param projectileClipped True if blocks projectiles.
     */
    @JvmOverloads
    fun flagSolidObject(x: Int, y: Int, sizeX: Int, sizeY: Int, projectileClipped: Boolean, source: ClipSource? = null) {
        val clipdata = solidObjectMask(projectileClipped)
        for (i in x until x + sizeX) {
            for (j in y until y + sizeY) {
                flag(i, j, clipdata, source)
            }
        }
    }

    /**
     * Unflag a solid object.
     */
    @JvmOverloads
    fun unflagSolidObject(x: Int, y: Int, sizeX: Int, sizeY: Int, projectileClipped: Boolean, source: ClipSource? = null) {
        val clipdata = solidObjectMask(projectileClipped)
        for (i in x until x + sizeX) {
            for (j in y until y + sizeY) {
                unflag(i, j, clipdata, source)
            }
        }
    }

    /**
     * Add a flag locally or globally if out of bounds.
     */
    @JvmOverloads
    fun flag(x: Int, y: Int, clipdata: Int, source: ClipSource? = null) {
        if (x in 0..63 && y in 0..63) addFlag(x, y, clipdata, source)
        else if (isInstancePlacement(source)) loadedInstanceFlags(x, y)?.addFlag((baseX + x) and 63, (baseY + y) and 63, clipdata, source)
        else RegionManager.addClippingFlag(plane, baseX + x, baseY + y, projectile, clipdata, source)
    }

    /**
     * Remove a flag locally or globally if out of bounds.
     */
    @JvmOverloads
    fun unflag(x: Int, y: Int, clipdata: Int, source: ClipSource? = null) {
        if (x in 0..63 && y in 0..63) removeFlag(x, y, clipdata, source)
        else if (isInstancePlacement(source)) loadedInstanceFlags(x, y)?.removeFlag((baseX + x) and 63, (baseY + y) and 63, clipdata, source)
        else RegionManager.removeClippingFlag(plane, baseX + x, baseY + y, projectile, clipdata, source)
    }

    /**
     * Placements anchored outside an instance must never create or load a region.
     */
    private fun isInstancePlacement(source: ClipSource?): Boolean =
        source != null && (source.localX !in 0..63 || source.localY !in 0..63 ||
            RegionManager.peekRegion(baseX shr 6, baseY shr 6) is DynamicRegion)

    private fun loadedInstanceFlags(x: Int, y: Int): RegionFlags? {
        val region = RegionManager.peekRegion((baseX + x) shr 6, (baseY + y) shr 6)
        if (region !is DynamicRegion || !region.isLoaded) return null
        val target = region.planes[plane]
        return if (projectile) target.projectileFlags else target.flags
    }

    /**
     * Get the tile index within the region's clipping array.
     */
    private fun getFlagIndex(x: Int, y: Int): Int = planeOffset + x * 64 + y

    /**
     * Get flag value for a tile.
     */
    fun getFlag(x: Int, y: Int): Int = RegionManager.readFlag(regionId, projectile, getFlagIndex(x, y))

    /**
     * Add a flag locally.
     */
    @JvmOverloads
    fun addFlag(x: Int, y: Int, clipdata: Int, source: ClipSource? = null) {
        val index = getFlagIndex(x, y)
        if (source != null) {
            RegionManager.addSceneryClipping(regionId, projectile, index, clipdata, source)
            return
        }
        RegionManager.writeFlag(regionId, projectile, index, max(0, RegionManager.readFlag(regionId, projectile, index)) or clipdata)
    }

    /**
     * Remove a flag locally.
     */
    @JvmOverloads
    fun removeFlag(x: Int, y: Int, clipdata: Int, source: ClipSource? = null) {
        val index = getFlagIndex(x, y)
        if (source != null) {
            RegionManager.removeSceneryClipping(regionId, projectile, index, clipdata, source)
            return
        }
        val current = RegionManager.readFlag(regionId, projectile, index)
        if ((current and clipdata) == 0) return
        RegionManager.writeFlag(regionId, projectile, index, max(0, current) and clipdata.inv())
    }

    /**
     * Clear a tile's flags.
     */
    fun clearFlag(x: Int, y: Int) {
        val index = getFlagIndex(x, y)
        RegionManager.clearSceneryClipping(regionId, projectile, index)
        RegionManager.writeFlag(regionId, projectile, index, 0)
    }

    /**
     * Invalidate a tile's flags.
     */
    fun invalidateFlag(x: Int, y: Int) {
        val index = getFlagIndex(x, y)
        RegionManager.writeFlag(regionId, projectile, index, -1)
    }

    fun restoreCopiedTile(x: Int, y: Int) {
        RegionManager.restoreCopiedTile(regionId, projectile, getFlagIndex(x, y))
    }

    /**
     * Flag a door object (0-3 type).
     */
    @JvmOverloads
    fun flagDoorObject(x: Int, y: Int, rotation: Int, type: Int, projectileClipped: Boolean, source: ClipSource? = null) {
        updateDoorObject(x, y, rotation, type, projectileClipped, true, source)
    }

    /**
     * Unflag a door object (0-3 type).
     */
    @JvmOverloads
    fun unflagDoorObject(x: Int, y: Int, rotation: Int, type: Int, projectileClipped: Boolean, source: ClipSource? = null) {
        updateDoorObject(x, y, rotation, type, projectileClipped, false, source)
    }

    /**
     * Update wall and projectile clipping on both sides of a door object.
     */
    private fun updateDoorObject(x: Int, y: Int, rotation: Int, type: Int, projectileClipped: Boolean, add: Boolean, source: ClipSource?) {
        when (type) {
            0 -> when (rotation) {
                0 -> {
                    updateDoorFlag(x, y, CollisionFlag.WALL_WEST, projectileClipped, add, source)
                    updateDoorFlag(x - 1, y, CollisionFlag.WALL_EAST, projectileClipped, add, source)
                }
                1 -> {
                    updateDoorFlag(x, y, CollisionFlag.WALL_NORTH, projectileClipped, add, source)
                    updateDoorFlag(x, y + 1, CollisionFlag.WALL_SOUTH, projectileClipped, add, source)
                }
                2 -> {
                    updateDoorFlag(x, y, CollisionFlag.WALL_EAST, projectileClipped, add, source)
                    updateDoorFlag(x + 1, y, CollisionFlag.WALL_WEST, projectileClipped, add, source)
                }
                3 -> {
                    updateDoorFlag(x, y, CollisionFlag.WALL_SOUTH, projectileClipped, add, source)
                    updateDoorFlag(x, y - 1, CollisionFlag.WALL_NORTH, projectileClipped, add, source)
                }
            }
            1, 3 -> when (rotation) {
                0 -> {
                    updateDoorFlag(x, y, CollisionFlag.WALL_NORTH_WEST, projectileClipped, add, source)
                    updateDoorFlag(x - 1, y + 1, CollisionFlag.WALL_SOUTH_EAST, projectileClipped, add, source)
                }
                1 -> {
                    updateDoorFlag(x, y, CollisionFlag.WALL_NORTH_EAST, projectileClipped, add, source)
                    updateDoorFlag(x + 1, y + 1, CollisionFlag.WALL_SOUTH_WEST, projectileClipped, add, source)
                }
                2 -> {
                    updateDoorFlag(x, y, CollisionFlag.WALL_SOUTH_EAST, projectileClipped, add, source)
                    updateDoorFlag(x + 1, y - 1, CollisionFlag.WALL_NORTH_WEST, projectileClipped, add, source)
                }
                3 -> {
                    updateDoorFlag(x, y, CollisionFlag.WALL_SOUTH_WEST, projectileClipped, add, source)
                    updateDoorFlag(x - 1, y - 1, CollisionFlag.WALL_NORTH_EAST, projectileClipped, add, source)
                }
            }
            2 -> when (rotation) {
                0 -> {
                    updateDoorFlag(x, y, CollisionFlag.WALL_NORTH or CollisionFlag.WALL_WEST, projectileClipped, add, source)
                    updateDoorFlag(x - 1, y, CollisionFlag.WALL_EAST, projectileClipped, add, source)
                    updateDoorFlag(x, y + 1, CollisionFlag.WALL_SOUTH, projectileClipped, add, source)
                }
                1 -> {
                    updateDoorFlag(x, y, CollisionFlag.WALL_NORTH or CollisionFlag.WALL_EAST, projectileClipped, add, source)
                    updateDoorFlag(x, y + 1, CollisionFlag.WALL_SOUTH, projectileClipped, add, source)
                    updateDoorFlag(x + 1, y, CollisionFlag.WALL_WEST, projectileClipped, add, source)
                }
                2 -> {
                    updateDoorFlag(x, y, CollisionFlag.WALL_EAST or CollisionFlag.WALL_SOUTH, projectileClipped, add, source)
                    updateDoorFlag(x + 1, y, CollisionFlag.WALL_WEST, projectileClipped, add, source)
                    updateDoorFlag(x, y - 1, CollisionFlag.WALL_NORTH, projectileClipped, add, source)
                }
                3 -> {
                    updateDoorFlag(x, y, CollisionFlag.WALL_SOUTH or CollisionFlag.WALL_WEST, projectileClipped, add, source)
                    updateDoorFlag(x, y - 1, CollisionFlag.WALL_NORTH, projectileClipped, add, source)
                    updateDoorFlag(x - 1, y, CollisionFlag.WALL_EAST, projectileClipped, add, source)
                }
            }
        }

    }

    private fun solidObjectMask(projectileClipped: Boolean): Int {
        var mask = OBJ_10
        if (projectileClipped) mask = mask or OBJ_10_PROJECTILE
        if (!projectile) mask = mask or CollisionFlag.OBJECT_ROUTE_BLOCKER
        return mask
    }

    private fun updateDoorFlag(x: Int, y: Int, wall: Int, projectileClipped: Boolean, add: Boolean, source: ClipSource?) {
        var mask = wall
        if (projectileClipped) mask = mask or (wall shl PROJECTILE_WALL_SHIFT)
        if (!projectile) mask = mask or (wall shl ROUTE_WALL_SHIFT)
        if (add) flag(x, y, mask, source) else unflag(x, y, mask, source)
    }
}
