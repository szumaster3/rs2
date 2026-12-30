package core.game.world.map

import core.api.log
import core.cache.Cache
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.music.MusicZone
import core.game.system.communication.CommunicationInfo
import core.game.system.config.XteaParser
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.build.DynamicRegion
import core.game.world.map.build.LandscapeParser
import core.game.world.map.build.MapscapeParser
import core.game.world.map.zone.RegionZone
import core.game.world.repository.Repository
import core.tools.Log
import java.nio.ByteBuffer
import java.util.concurrent.TimeUnit

/**
 * Tracks players, NPCs and map data on the four planes of a 64x64 region.
 * Nearby players keep the region active until its last viewer leaves.
 *
 * @author Emperor
 */
open class Region(open val x: Int, open val y: Int) {
    /**
     * World region id at the current map coordinates.
     */
    open val id: Int get() = (x shl 8) or y

    /**
     * Source id used when loading terrain for an instance.
     */
    open val regionId: Int get() = id
    open val baseLocation: Location get() = Location.create(x shl 6, y shl 6, 0)
    open val regionZones: MutableList<RegionZone> = ArrayList(20)
    open var music = -1
    open val musicZones: MutableList<MusicZone> = ArrayList(20)
    private val tolerances = HashMap<String, Long>()
    private var active = false
    private var viewAmount = 0
    open var objectCount = 0
    open var isHasFlags = false
    open var isLoaded = false
    open var isBuild = false
    open var isUpdateAllPlanes = false
    open val planes = Array(4) { RegionPlane(this, it) }

    private val activityPulse = object : Pulse(50) {
        override fun pulse(): Boolean {
            flagInactive()
            return true
        }
    }.also { it.stop() }

    @set:Deprecated("Use flagInactive(), flagActive() or checkInactive() to change activity safely.")
    open var isActive: Boolean
        get() = active
        set(value) { active = value }

    /**
     * Registers a zone and checks entities already inside its borders.
     */
    open fun add(zone: RegionZone) {
        regionZones.add(zone)
        updateZones()
    }

    /**
     * Unregisters a zone and rechecks the entities on each plane.
     */
    open fun remove(zone: RegionZone) {
        regionZones.remove(zone)
        updateZones()
    }

    /**
     * Runs zone checks at the current tile, NPCs before players on each plane.
     */
    private fun updateZones() {
        for (plane in planes) {
            for (npc in plane.getNpcs()) npc.zoneMonitor.updateLocation(npc.location)
            for (player in plane.getPlayers()) player.zoneMonitor.updateLocation(player.location)
        }
    }

    /**
     * Starts the players aggression tolerance timer and activates the region.
     */
    open fun add(player: Player) {
        planes[player.location.z].add(player)
        tolerances[player.username] = System.currentTimeMillis()
        flagActive()
    }

    /**
     * Registers the NPC on its current plane without activating the region.
     */
    open fun add(npc: NPC) {
        planes[npc.location.z].add(npc)
    }

    /**
     * Removes the NPC from its previous plane even after its coordinates change.
     */
    open fun remove(npc: NPC?) {
        val plane = npc!!.viewport.currentPlane ?: planes[npc.location.z]
        plane.remove(npc)
    }

    /**
     * Clears the players tolerance and checks whether the region can unload.
     */
    open fun remove(player: Player) {
        player.viewport.currentPlane!!.remove(player)
        tolerances.remove(player.username)
        checkInactive()
    }

    /**
     * Returns true after more than ten minutes in this region.
     */
    open fun isTolerated(player: Player): Boolean =
        System.currentTimeMillis() - tolerances.getOrDefault(player.username, System.currentTimeMillis()) >
            TimeUnit.MINUTES.toMillis(10)

    /**
     * Schedules deactivation if no players occupy or view the region.
     */
    open fun checkInactive(): Boolean = isInactive(true)

    /**
     * Checks occupancy without scheduling a pulse when [runPulse] is false.
     */
    open fun isInactive(runPulse: Boolean): Boolean {
        if (isViewed) return false
        for (plane in planes) if (plane.getPlayers().isNotEmpty()) return false
        if (runPulse && !activityPulse.isRunning) {
            activityPulse.restart()
            activityPulse.start()
            GameWorld.Pulser.submit(activityPulse)
        }
        return true
    }

    /**
     * Sets the delay in game ticks before an unused region deactivates.
     */
    open fun setRegionTimeOut(ticks: Int) {
        activityPulse.setDelay(ticks)
    }

    /**
     * Cancels deactivation and registers active NPCs when the region wakes up.
     */
    open fun flagActive() {
        activityPulse.stop()
        if (active) return
        active = true
        load(this)
        for (plane in planes) {
            for (npc in plane.getNpcs()) if (npc.isActive) Repository.addRenderableNPC(npc)
        }
    }

    /**
     * Deactivates the region after unloading succeeds. [force] bypasses occupancy checks.
     */
    open fun flagInactive(force: Boolean): Boolean {
        if (!unload(this, force)) return false
        active = false
        return true
    }

    /**
     * Attempts to deactivate the region while respecting nearby viewers.
     */
    open fun flagInactive(): Boolean = flagInactive(false)

    open val isViewed: Boolean get() = synchronized(this) { viewAmount > 0 }

    /**
     * Counts a player whose viewport now includes this region.
     */
    open fun incrementViewAmount(): Int = synchronized(this) { ++viewAmount }

    /**
     * Releases a view when the player leaves or changes planes.
     */
    open fun decrementViewAmount(): Int = synchronized(this) {
        if (viewAmount > 0) viewAmount--
        viewAmount
    }

    companion object {
        const val SIZE = 64

        /**
         * Loads the region in its current build mode.
         */
        @JvmStatic
        fun load(region: Region) = load(region, region.isBuild)

        /**
         * Loads terrain before scenery and resets clipping when build mode changes.
         */
        @JvmStatic
        fun load(region: Region, build: Boolean) {
            try {
                if (region.isLoaded && region.isBuild == build) return
                if (region.isBuild != build) {
                    for (plane in region.planes) plane.resetMap()
                    RegionManager.resetFlags(region.id)
                    region.objectCount = 0
                }
                region.isBuild = build
                val dynamic = region is DynamicRegion
                val regionId = if (dynamic) region.regionId else region.id
                val regionX = (regionId shr 8) and 0xff
                val regionY = regionId and 0xff
                val mapscapeId = if (regionId < 0) -1 else Cache.getIndexes()[5]!!.getArchiveId("m${regionX}_$regionY")
                val mapscapeData = Array(4) { Array(SIZE) { ByteArray(SIZE) } }
                for (plane in region.planes) plane.flags.landscape = Array(SIZE) { BooleanArray(SIZE) }
                if (mapscapeId >= 0) {
                    val mapscape = Cache.getIndexes()[5]!!.cacheFile.getContainerUnpackedData(mapscapeId)
                    MapscapeParser.parse(region, mapscapeData, ByteBuffer.wrap(mapscape))
                }
                region.isHasFlags = dynamic
                region.isLoaded = true
                if (mapscapeId < 0 && !dynamic) return
                MapscapeParser.clipMapscape(region, mapscapeData)
                val landscapeId = if (regionId < 0) -1 else Cache.getIndexes()[5]!!.getArchiveId("l${regionX}_$regionY")
                if (landscapeId < 0) return
                val landscape = Cache.getIndexes()[5]!!.getFileData(landscapeId, 0, XteaParser.getRegionXTEA(regionId))
                if (landscape == null) {
                    val keyPresent = XteaParser.REGION_XTEA.containsKey(regionId)
                    log(Region::class.java, Log.ERR, "Cannot unpack landscape for region $regionId, group $landscapeId, XTEA entry present=$keyPresent")
                    return
                }
                if (landscape.size < 4) return
                region.isHasFlags = true
                try {
                    LandscapeParser.parse(region, mapscapeData, ByteBuffer.wrap(landscape), build)
                } catch (t: Throwable) {
                    Throwable("Failed parsing region $regionId!", t).printStackTrace()
                }
            } catch (e: Throwable) {
                e.printStackTrace()
            }
        }

        /**
         * Clears all planes before releasing dynamic chunk references.
         */
        @JvmStatic
        fun unload(region: Region, force: Boolean): Boolean {
            if (!force && region.isViewed) {
                log(CommunicationInfo::class.java, Log.ERR, "Players viewing region!")
                region.flagActive()
                return false
            }
            for (plane in region.planes) {
                if (!force && plane.getPlayers().isNotEmpty()) {
                    log(CommunicationInfo::class.java, Log.ERR, "Players still in region!")
                    region.flagActive()
                    return false
                }
            }
            for (plane in region.planes) {
                plane.clear()
                if (region !is DynamicRegion) {
                    for (npc in plane.getNpcs()) npc.onRegionInactivity()
                }
            }
            if (region is DynamicRegion) region.clearChunkReferences()
            if (region.isBuild) {
                region.isLoaded = false
                region.objectCount = 0
                RegionManager.resetFlags(region.id)
            }
            region.activityPulse.stop()
            return true
        }
    }
}
