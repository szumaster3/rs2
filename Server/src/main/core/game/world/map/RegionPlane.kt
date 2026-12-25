package core.game.world.map

import core.game.node.Node
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.GroundItem
import core.game.node.scenery.Scenery
import core.game.world.map.build.DynamicRegion
import core.game.world.map.build.RegionFlags
import core.game.world.update.flag.chunk.ItemUpdateFlag
import core.net.packet.PacketRepository.send
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.BuildItemContext
import java.util.*
import java.util.concurrent.CopyOnWriteArrayList


/**
 * Represents one of the 4 planes of a region.
 *
 * @author Emperor
 */
class RegionPlane(
    /**
     * The region.
     */
    val region: Region,
    /**
     * The plane.
     */
    val plane: Int
) {

    /**
     * The region flags.
     */
    val flags: RegionFlags

    /**
     * The region projectile flags.
     */
    val projectileFlags: RegionFlags

    /**
     * The region chunks.
     */
    var chunks: Array<Array<RegionChunk?>>

    /**
     * The list of NPCs in this region.
     */
    internal val npcs: MutableList<NPC> = CopyOnWriteArrayList()

    /**
     * The list of players in this region.
     */
    internal val players: MutableList<Player> = CopyOnWriteArrayList()

    /**
     * The scenerys.
     */
    private var staticObjects: Array<Array<Scenery?>>? = null
    private var staticStorageAvailable = true

    /**
     * Legacy mutable grid access. Explicit access materializes the grid.
     */
    val objects: Array<Array<Scenery?>>?
        get() {
            if (!staticStorageAvailable) return null
            return staticObjects ?: Array(REGION_SIZE) { arrayOfNulls<Scenery>(REGION_SIZE) }
                .also { staticObjects = it }
        }

    /**
     * Read the original scenery without allocating an empty grid.
     */
    fun getStaticObject(x: Int, y: Int): Scenery? = staticObjects?.get(x)?.get(y)

    fun hasStaticStorage(): Boolean = staticStorageAvailable

    /**
     * Clearing an empty slot must not materialize the grid.
     */
    fun clearStaticObject(x: Int, y: Int) {
        staticObjects?.get(x)?.set(y, null)
    }

    /**
     * Constructs a new `RegionPlane` `Object`.
     *
     * @param region The region.
     * @param plane  The plane.
     */
    init {
        val base = region.baseLocation
        this.flags = RegionFlags(plane, base.x, base.y, false)
        this.projectileFlags = RegionFlags(plane, base.x, base.y, true)
        this.chunks = Array(CHUNK_SIZE) { arrayOfNulls(CHUNK_SIZE) }
    }

    /**
     * Called at the end of the update sequence, if the region is active.
     */
    fun pulse() {
        chunks?.forEach { regionChunks ->
            regionChunks?.forEach { chunk ->
                chunk?.resetFlags()
            }
        }
    }

    /**
     * Adds a scenery.
     *
     * @param object    The object to add.
     * @param x         The x-coordinate.
     * @param y         The y-coordinate.
     * @param landscape If this object is added through landscape parsing.
     */
    fun add(`object`: Scenery?, x: Int, y: Int, landscape: Boolean) {
        setChunkObject(x, y, `object`)
        if (landscape) {
            val previous = getStaticObject(x, y)
            if (previous == null || `object` == null || RegionChunk.sceneryLayer(previous.type) == RegionChunk.sceneryLayer(`object`.type)) {
                if (`object` == null) clearStaticObject(x, y)
                else objects!![x][y] = `object`
            }
        }
        if (`object` != null) {
            `object`.isRenderable = true
        }
    }

    /**
     * Gets the region chunk.
     *
     * @param chunkX The chunk base x-coordinate.
     * @param chunkY The chunk base y-coordinate.
     * @return The region chunk.
     */
    fun getRegionChunk(chunkX: Int, chunkY: Int): RegionChunk {
        val r = chunks[chunkX][chunkY]
        if (r != null) {
            return r
        }
        if (region.isBuild) {
            return BuildRegionChunk(
                region.baseLocation.transform(chunkX shl 3, chunkY shl 3, plane),
                0,
                this
            ).also { chunks[chunkX][chunkY] = it }
        }
        return RegionChunk(
            region.baseLocation.transform(chunkX shl 3, chunkY shl 3, plane),
            0,
            this
        ).also { chunks[chunkX][chunkY] = it }
    }

    fun setRegionChunk(chunkX: Int, chunkY: Int, chunk: RegionChunk) {
        chunks[chunkX][chunkY] = chunk
    }

    /**
     * Removes a scenery.
     *
     * @param x The x-coordinate.
     * @param y The y-coordinate.
     */
    @JvmOverloads
    fun remove(x: Int, y: Int, objectId: Int = -1) {
        if (x !in 0 until REGION_SIZE || y !in 0 until REGION_SIZE) return
        val chunk = chunks[x / CHUNK_SIZE][y / CHUNK_SIZE]
        val offsetX = x % CHUNK_SIZE
        val offsetY = y % CHUNK_SIZE
        if (region.isBuild || chunk is BuildRegionChunk) {
            val objectToRemove = getChunkObject(x, y, objectId) ?: return
            val owner = findExternalOwner(objectToRemove) ?: chunk as? BuildRegionChunk
            owner?.remove(objectToRemove)
            return
        }
        if (chunk == null) return
        val oldObject = chunk.findLayered(offsetX, offsetY, objectId) ?: return
        val remove = Scenery(
            0, region.baseLocation.transform(
                x, y,
                plane
            ), oldObject.type, oldObject.rotation
        )
        remove.isRenderable = false

        chunk.storeLayer(offsetX, offsetY, remove)
    }

    /**
     * Sets an object on a chunk.
     *
     * @param x      The regional x-coordinate.
     * @param y      The regional y-coordinate.
     * @param object The object to set.
     */
    private fun setChunkObject(x: Int, y: Int, `object`: Scenery?) {
        val chunkX = x / CHUNK_SIZE
        val chunkY = y / CHUNK_SIZE
        val offsetX = x - chunkX * CHUNK_SIZE
        val offsetY = y - chunkY * CHUNK_SIZE
        val r = getRegionChunk(chunkX, chunkY)
        if (r is BuildRegionChunk) {
            if (`object` != null) r.store(`object`)
            return
        }
        if (`object` != null) r.storeLayer(offsetX, offsetY, `object`)
        else r.clearLayers(offsetX, offsetY)
    }

    val objectList: List<Scenery?>
        get() {
            val list: ArrayList<Scenery?> = ArrayList<Scenery?>()
            val grid = staticObjects ?: return list
            for (column in grid) {
                for (obj in column) if (obj != null) list.add(obj)
            }
            return list
        }

    fun resetMap() {
        chunks = Array(CHUNK_SIZE) { arrayOfNulls(CHUNK_SIZE) }
        staticObjects = null
        staticStorageAvailable = true
    }

    /**
     * Clears this region plane.
     */
    fun clear() {
        val dynamic = region is DynamicRegion
        for (column in chunks) {
            for (y in column.indices) {
                column[y]?.clear()
                if (dynamic) column[y] = null
            }
        }
        if (dynamic) {
            staticObjects = null
            staticStorageAvailable = false
        }
    }

    /**
     * Adds an NPC to this region.
     *
     * @param npc The NPC to add.
     */
    fun add(npc: NPC) {
        npcs.add(npc)
    }

    /**
     * Adds a player to this region.
     *
     * @param player The player.
     */
    fun add(player: Player) {
        players.add(player)
    }

    /**
     * Adds an item to this region.
     *
     * @param item The item.
     */
    fun add(item: GroundItem) {
        val l = item.location
        val c = getRegionChunk(l.localX / RegionChunk.SIZE, l.localY / RegionChunk.SIZE)
        if (!c.getItems().add(item)) {
            return
        }
        val g = item
        if (g.isPrivate) {
            val dropper = g.dropper
            if (dropper != null) {
                send(Encoders578.CONSTRUCT_GROUND_ITEM, BuildItemContext(dropper, item))
            }
            return
        }
        c.flag(ItemUpdateFlag(g, ItemUpdateFlag.CONSTRUCT_TYPE))
    }

    /**
     * Removes an NPC from this region.
     *
     * @param npc The NPC.
     */
    fun remove(npc: NPC) {
        npcs.remove(npc)
    }

    /**
     * Removes a player from this region.
     *
     * @param player The player.
     */
    fun remove(player: Player) {
        players.remove(player)
    }

    /**
     * Removes an item from this region.
     *
     * @param item The ground item.
     */
    fun remove(item: GroundItem) {
        val l = item.location
        val c = getRegionChunk(l.localX / RegionChunk.SIZE, l.localY / RegionChunk.SIZE)
        if (!c.getItems().remove(item)) {
            return
        }
        if (item.isPrivate) {
            // https://runescape.wiki/w/Drops
            val dropper = item.dropper
            if (dropper != null && dropper.isPlaying && dropper.location.withinDistance(l)) {
                send(Encoders578.CLEAR_GROUND_ITEM, BuildItemContext(dropper, item))
            }
            return
        }
        c.flag(ItemUpdateFlag(item, ItemUpdateFlag.REMOVE_TYPE))
    }

    /**
     * Gets the npcs.
     *
     * @return The npcs.
     */
    fun getNpcs(): List<NPC> {
        return npcs
    }

    val entities: List<Node>
        get() {
            val entities = ArrayList<Node>(npcs)
            staticObjects?.forEach { row ->
                for (obj in row) if (obj != null) entities.add(obj)
            }
            return entities
        }

    /**
     * Gets the players.
     *
     * @return The players.
     */
    fun getPlayers(): List<Player> {
        return players
    }

    /**
     * Gets an object from a region chunk.
     *
     * @param x The region x-coordinate.
     * @param y The region y-coordinate.
     * @return The scenery.
     */
    fun getChunkObject(x: Int, y: Int): Scenery? {
        return getChunkObject(x, y, -1)
    }

    /**
     * Gets an object from a region chunk.
     *
     * @param x        The region x-coordinate.
     * @param y        The region y-coordinate.
     * @param objectId The object id.
     * @return The scenery.
     */
    fun getChunkObject(x: Int, y: Int, objectId: Int): Scenery? {
        if (x !in 0 until REGION_SIZE || y !in 0 until REGION_SIZE) return null
        val chunk = chunks[x / CHUNK_SIZE][y / CHUNK_SIZE]
        val offsetX = x % CHUNK_SIZE
        val offsetY = y % CHUNK_SIZE
        val local = when (chunk) {
            is BuildRegionChunk -> chunk.find(offsetX, offsetY, objectId)
            null -> null
            else -> chunk.findLayered(offsetX, offsetY, objectId)
        }
        return local ?: findExternalOwner(x, y, objectId)?.findExternal(
            region.baseLocation.x + x, region.baseLocation.y + y, objectId
        )
    }

    /**
     * Gets an object from a region chunk.
     *
     * @param x The region x-coordinate.
     * @param y The region y-coordinate.
     * @return The scenery.
     */
    fun getChunkItems(x: Int, y: Int): List<GroundItem> {
        val chunkX = x / CHUNK_SIZE
        val chunkY = y / CHUNK_SIZE
        return getRegionChunk(chunkX, chunkY).getItems()
    }

    /**
     * Gets a ground item from this plane.
     *
     * @param itemId The item id.
     * @param l      The location.
     * @param player The player.
     * @return The item.
     */
    fun getItem(itemId: Int, l: Location, player: Player?): GroundItem? {
        var groundItem: GroundItem? = null
        for (item in getChunkItems(l.localX, l.localY)) {
            val g = item
            if (g.id == itemId && l == g.location && !g.isRemoved && g.isActive) {
                if (groundItem != null && (!g.isPrivate || player == null)) {
                    continue
                }
                if ((!g.isPrivate || player == null || g.droppedBy(player))) {
                    groundItem = g
                }
            }
        }
        return groundItem
    }

    /**
     * Regions created by DynamicRegion.create are instances without the build flag.
     */
    private val isInstance: Boolean
        get() = region is DynamicRegion || region.isBuild

    /**
     * Visits existing dynamic owner planes, local first, without loading regions.
     * Rotation only moves anchors west or south of their chunk, so owners of an anchor
     * can only be in this region or in the ones east and north of it.
     */
    private inline fun findOwner(search: (RegionPlane) -> BuildRegionChunk?): BuildRegionChunk? {
        if (!isInstance) return null
        search(this)?.let { return it }
        val base = region.baseLocation
        for (dx in 0..1) {
            for (dy in 0..1) {
                if (dx == 0 && dy == 0) continue
                val neighbour = RegionManager.peekRegion((base.x shr 6) + dx, (base.y shr 6) + dy)
                    ?: continue
                if (!neighbour.isBuild && neighbour !is DynamicRegion) continue
                search(neighbour.planes[plane])?.let { return it }
            }
        }
        return null
    }

    /**
     * Resolves external anchors in the local and adjacent dynamic regions.
     */
    fun findExternalOwner(x: Int, y: Int, objectId: Int): BuildRegionChunk? {
        if (x !in 0 until REGION_SIZE || y !in 0 until REGION_SIZE) return null
        val worldX = region.baseLocation.x + x
        val worldY = region.baseLocation.y + y
        return findOwner { ownerPlane ->
            ownerPlane.findLocalExternalOwner(worldX, worldY, objectId)
        }
    }

    private fun findLocalExternalOwner(worldX: Int, worldY: Int, objectId: Int): BuildRegionChunk? {
        for (column in chunks) {
            for (candidate in column) {
                if (candidate is BuildRegionChunk && candidate.findExternal(worldX, worldY, objectId) != null) return candidate
            }
        }
        return null
    }

    /**
     * Resolves ownership by identity, including hidden original scenery.
     */
    fun findExternalOwner(objectToFind: Scenery): BuildRegionChunk? {
        return findOwner { it.findLocalExternalOwner(objectToFind) }
    }

    /**
     * Resolves the owner of an external anchor for a caller which may hold an equal copy.
     * A visible object stored in the destination chunk takes priority over an equal external one.
     */
    fun resolveExternalOwner(objectToFind: Scenery): BuildRegionChunk? {
        findExternalOwner(objectToFind)?.let { return it }
        if (!isInstance) return null
        val x = objectToFind.location.localX
        val y = objectToFind.location.localY
        val local = chunks[x / CHUNK_SIZE][y / CHUNK_SIZE] as? BuildRegionChunk
        if (local != null) {
            for (candidate in local.getObjects(x % CHUNK_SIZE, y % CHUNK_SIZE)) {
                if (candidate != null && candidate.isRenderable && candidate == objectToFind) return null
            }
        }
        return findOwner { ownerPlane -> ownerPlane.findLocalEquivalentOwner(objectToFind) }
    }

    private fun findLocalEquivalentOwner(objectToFind: Scenery): BuildRegionChunk? {
        for (column in chunks) {
            for (candidate in column) {
                if (candidate is BuildRegionChunk && candidate.findEquivalentExternal(objectToFind) != null) return candidate
            }
        }
        return null
    }

    private fun findLocalExternalOwner(objectToFind: Scenery): BuildRegionChunk? {
        for (column in chunks) {
            for (candidate in column) {
                if (candidate is BuildRegionChunk && candidate.ownsExternal(objectToFind)) return candidate
            }
        }
        return null
    }

    companion object {
        /**
         * The region size.
         */
        const val REGION_SIZE: Int = 64

        /**
         * The amount of chunks in this plane.
         */
        const val CHUNK_SIZE: Int = REGION_SIZE shr 3

        /**
         * Represents a removed scenery.
         */
        val NULL_OBJECT: Scenery = Scenery(0, Location.create(0, 0, 0))
    }
}
