package content.global.skill.construction

import content.data.GameAttributes
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder
import core.game.world.map.BuildRegionChunk
import core.game.world.map.Region
import core.game.world.map.RegionChunk
import core.game.world.map.RegionManager
import shared.consts.Scenery as Objects

/**
 * Menagerie room and furniture rules.
 */
object Menagerie {
    private const val TEMPLATE_REGION = 7503
    private const val FIRST_PASSIVE_DOOR = Objects.DOOR_HOTSPOT_44912
    private const val LAST_PASSIVE_DOOR = Objects.DOOR_HOTSPOT_44924
    private const val FIRST_BUILD_DOOR = Objects.DOOR_HOTSPOT_15305
    private const val FLOOR_TILES = 64
    private const val FLOOR_TYPE = 22

    /**
     * The four source planes contain the same room with different door styles.
     */
    @JvmStatic
    fun sourceChunk(style: HousingStyle): RegionChunk {
        val region = RegionManager.forId(TEMPLATE_REGION)
        Region.load(region, true)
        val plane = if (style.regionId == TEMPLATE_REGION) style.plane else HousingStyle.BASIC_WOOD.plane
        val props = RoomProperties.MENAGERIE
        return region.planes[plane].getRegionChunk(props.chunkX, props.chunkY)
    }

    @JvmStatic
    fun available(style: HousingStyle): Boolean {
        val chunk = sourceChunk(style)
        val props = RoomProperties.MENAGERIE
        return props.hotspots.all { spot ->
            chunk.getObjects(spot.chunkX, spot.chunkY).any { it?.id == spot.hotspot.objectId }
        } && props.getExits(chunk).any { it }
    }

    @JvmStatic
    fun isPassiveDoor(id: Int): Boolean = id in FIRST_PASSIVE_DOOR..LAST_PASSIVE_DOOR

    @JvmStatic
    fun buildingDoor(id: Int): Int = if (isPassiveDoor(id)) FIRST_BUILD_DOOR + id - FIRST_PASSIVE_DOOR else id

    @JvmStatic
    fun findRoom(house: HouseManager): IntArray? {
        for (x in 0..7) for (y in 0..7) {
            if (house.rooms[0][x][y]?.properties == RoomProperties.MENAGERIE) return intArrayOf(x, y)
        }
        return null
    }

    @JvmStatic
    fun isHabitat(type: BuildHotspot): Boolean = type == BuildHotspot.HABITAT_1 || type == BuildHotspot.HABITAT_2

    /**
     * Each habitat has 64 floor objects followed by the two plant objects.
     */
    @JvmStatic
    fun habitatObject(decoration: Decoration, type: BuildHotspot): Int =
        decoration.objectId + if (type == BuildHotspot.HABITAT_2) 1 else 0

    /**
     * The first two garden tiles occupy reused IDs.
     */
    private fun habitatFloorId(decoration: Decoration, index: Int): Int {
        if (decoration == Decoration.GARDEN_HABITAT && index < 2) return Objects.GARDEN_HABITAT_4497 + index
        return decoration.objectId - FLOOR_TILES + index
    }

    /**
     * Replaces the floor in the rotated instance, including tiles underneath furniture.
     */
    @JvmStatic
    fun loadHabitat(room: Room, chunk: BuildRegionChunk) {
        val decoration = room.getHotspot(BuildHotspot.HABITAT_1)?.getDecoration() ?: return
        for (x in 0..7) for (y in 0..7) {
            val original = RoomProperties.getMenagerieFloorId(x, y)
            val rotation = RoomProperties.getMenagerieFloorRotation(x, y)
            val pos = RegionChunk.getRotatedPosition(x, y, 1, 1, rotation, chunk.rotation)
            val id = habitatFloorId(decoration, y * 8 + x)
            val existing = chunk.find(pos[0], pos[1], original)
            if (existing != null) {
                SceneryBuilder.replace(existing, existing.transform(id))
            } else {
                // The static source chunk keeps only one scenery per tile; furniture can hide its floor.
                SceneryBuilder.add(Scenery(id, chunk.currentBase.transform(pos[0], pos[1], 0), FLOOR_TYPE,
                    (rotation + chunk.rotation) and 3))
            }
        }
    }

    @JvmStatic
    fun buildError(room: Room, hotspot: Hotspot, decoration: Decoration): String? {
        if (room.properties != RoomProperties.MENAGERIE) return null
        val type = hotspot.hotspot
        val target = type.getDecorationIndex(decoration)
        val current = hotspot.decorationIndex
        if (target < 0 || target == current) return "You cannot build that here."
        if (isHabitat(type)) {
            return if (current < 0) null else "You must remove the existing habitat first."
        }
        if (type == BuildHotspot.PET_FEEDER || type == BuildHotspot.PET_HOUSE) {
            val previous = if (target >= 3) 2 else target - 1
            if (current != previous) return "That can only be build by upgrading the previous piece of furniture."
            if (type == BuildHotspot.PET_HOUSE && (room.getHotspot(BuildHotspot.PET_FEEDER)?.decorationIndex ?: -1) < minOf(target, 2)) {
                return "You must build the corresponding pet feeder first."
            }
        }
        return null
    }

    @JvmStatic
    @JvmOverloads
    fun builtHotspot(player: Player, scenery: Scenery, allowGuest: Boolean = false): Hotspot? {
        val house = if (allowGuest) player.getAttribute(GameAttributes.POH_PORTAL, player.houseManager) else player.houseManager
        if (!house.isInHouse(player) || !scenery.isActive || scenery.location.regionId != house.houseRegion?.id) return null
        val room = house.getRoom(scenery.location) ?: return null
        if (room.properties != RoomProperties.MENAGERIE) return null
        return room.hotspots.firstOrNull {
            it.currentX == scenery.location.chunkOffsetX && it.currentY == scenery.location.chunkOffsetY &&
                it.getDecoration()?.getObjectId(house, it.hotspot) == scenery.id
        }
    }
}
