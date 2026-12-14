package content.skill.construction

import TestUtils
import com.google.gson.JsonObject
import content.global.skill.construction.BuildHotspot
import content.global.skill.construction.HouseManager
import content.global.skill.construction.HousingStyle
import content.global.skill.construction.Menagerie
import content.global.skill.construction.Room
import content.global.skill.construction.RoomProperties
import core.game.node.entity.player.info.login.PlayerSaver
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class MenagerieTests {
    init {
        TestUtils.preTestSetup()
    }

    @Test fun roomSelectionShouldFindAllFiveHotspotsForEveryHouseStyle() {
        assertEquals(5, RoomProperties.MENAGERIE.hotspots.size)
        for (style in HousingStyle.values()) {
            assertTrue(Menagerie.available(style), style.name)
        }
    }

    @Test fun emptyMenagerieShouldSurviveSavingAndKeepFurnitureSeparateBetweenHouses() {
        TestUtils.getMockPlayer("poh-menagerie").use { player ->
            val room = Room(RoomProperties.MENAGERIE)
            player.houseManager.rooms[0][4][4] = room
            fun reload(): Room {
                val root = JsonObject()
                PlayerSaver(player).saveHouseData(root)
                val house = HouseManager()
                house.parse(root.getAsJsonObject("houseData"))
                return checkNotNull(house.rooms[0][4][4])
            }

            assertEquals(27, room.properties.ordinal)
            val empty = reload()
            assertEquals(RoomProperties.MENAGERIE, empty.properties)
            assertTrue(empty.hotspots.all { it.decorationIndex == -1 })
            room.getHotspot(BuildHotspot.PET_FEEDER).decorationIndex = 0
            assertEquals(0, reload().getHotspot(BuildHotspot.PET_FEEDER).decorationIndex)
            assertEquals(-1, empty.getHotspot(BuildHotspot.PET_FEEDER).decorationIndex)
        }
    }
}
