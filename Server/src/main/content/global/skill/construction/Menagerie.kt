package content.global.skill.construction

import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.world.map.Region
import core.game.world.map.RegionChunk
import core.game.world.map.RegionManager

/**
 * Menagerie room and furniture rules.
 */
object Menagerie {
    private const val TEMPLATE_REGION = 7503
    private const val FIRST_PASSIVE_DOOR = 44912
    private const val LAST_PASSIVE_DOOR = 44924
    private const val FIRST_BUILD_DOOR = 15305
    private val firstPlant = intArrayOf(44562, 44628, 44694, 44760, 44826)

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

    private fun habitatIndex(decoration: Decoration): Int = BuildHotspot.HABITAT_1.getDecorationIndex(decoration)

    @JvmStatic
    fun habitatObject(decoration: Decoration, type: BuildHotspot): Int =
        firstPlant[habitatIndex(decoration)] + if (type == BuildHotspot.HABITAT_2) 1 else 0

    @JvmStatic
    fun buildError(room: Room, hotspot: Hotspot, decoration: Decoration): String? {
        if (room.properties != RoomProperties.MENAGERIE) return null
        val type = hotspot.hotspot
        val target = type.getDecorationIndex(decoration)
        val current = hotspot.decorationIndex
        if (target < 0 || target == current) return "You cannot build that here."
        if (isHabitat(type)) {
            return "This habitat is not available."
        }
        if (type == BuildHotspot.PET_FEEDER || type == BuildHotspot.PET_HOUSE) {
            val previous = if (target >= 3) 2 else target - 1
            if (current != previous) return "You must build the previous model first."
            if (type == BuildHotspot.PET_HOUSE && (room.getHotspot(BuildHotspot.PET_FEEDER)?.decorationIndex ?: -1) < minOf(target, 2)) {
                return "You must build the corresponding pet feeder first."
            }
        }
        return null
    }

    @JvmStatic
    fun builtHotspot(player: Player, scenery: Scenery): Hotspot? {
        val house = player.houseManager
        if (!house.isInHouse(player) || !scenery.isActive || scenery.location.regionId != house.houseRegion?.id) return null
        val room = house.getRoom(scenery.location) ?: return null
        if (room.properties != RoomProperties.MENAGERIE) return null
        return room.hotspots.firstOrNull {
            it.currentX == scenery.location.chunkOffsetX && it.currentY == scenery.location.chunkOffsetY &&
                it.getDecoration()?.getObjectId(house, it.hotspot) == scenery.id
        }
    }
}
