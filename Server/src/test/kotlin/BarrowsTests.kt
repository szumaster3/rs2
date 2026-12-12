import content.minigame.barrows.BarrowsArea
import content.minigame.barrows.BarrowsLayout
import content.minigame.barrows.BarrowsSession
import content.minigame.barrows.CryptDoorway
import core.api.getVarp
import core.api.setVarp
import core.api.log
import core.game.component.Component
import core.game.node.entity.skill.Skills
import core.tools.Log
import shared.consts.Components
import core.game.world.map.Location
import core.game.world.map.Region
import core.game.world.map.RegionManager
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import shared.consts.Vars
import content.minigame.barrows.BarrowsCombat

class BarrowsTests {
    companion object {
        init {
            TestUtils.preTestSetup()
        }
    }

    @Test
    fun dharokMaxHitScalesWithMissingHealth() {
        val dharok = core.game.node.entity.npc.NPC.create(shared.consts.NPCs.BARROWS_DHAROK_2026, Location.create(3554, 9713, 3))
        dharok.init()
        try {
            val cases = listOf(
                Triple(80, 80, 29),
                Triple(80, 40, 38),
                Triple(80, 1, 47),
                Triple(100, 100, 29),
                Triple(100, 50, 43),
                Triple(100, 1, 57),
                Triple(120, 60, 49),
                Triple(120, 1, 64),
            )
            dharok.skills.lifepointsIncrease = 0
            for ((maximum, remaining, expected) in cases) {
                dharok.skills.setStaticLevel(Skills.HITPOINTS, maximum)
                dharok.skills.lifepoints = remaining
                assertEquals(expected, BarrowsCombat.melee.calculateHit(dharok, null, 1.0), "$remaining/$maximum HP")
            }
        } finally {
            dharok.clear()
        }
    }

    @Test
    fun reshufflingKeepsTheRopeAndChangesTheDoorLayout() {
        val player = TestUtils.getMockPlayer("barrows_layout")
        val layoutVarp = Vars.VARP_BARROWS_CATACOMBS_LAYOUT_452
        val entranceMask = 0x3C0
        val entrances = listOf(
            Location.create(3534, 9711, 0), Location.create(3568, 9711, 0),
            Location.create(3534, 9677, 0), Location.create(3568, 9677, 0),
        )
        val centerMask = CryptDoorway.centralDoors.fold(0) { mask, door -> mask or door.mask }

        for ((index, location) in entrances.withIndex()) {
            val entrance = 1 shl (6 + index)
            setVarp(player, layoutVarp, entrance or 55328769)
            assertEquals(location, BarrowsLayout.entrance(player))

            BarrowsLayout.shuffle(player, preserveEntrance = true)

            val shuffled = getVarp(player, layoutVarp)
            assertEquals(entrance, shuffled and entranceMask)
            assertNotEquals(55328769, shuffled and entranceMask.inv())
            assertEquals(3, Integer.bitCount(shuffled and centerMask))
            log(javaClass, Log.INFO, "Rope at $location retained after reshuffle, layout $shuffled.")
        }
    }

    @Test
    fun eachCatacombDoorHasAnAdjacentPairedLeafInThe578Map() {
        val region = RegionManager.forId((3534 / 64 shl 8) or (9711 / 64))
        Region.load(region)
        val doorLeaves = (6716..6731) + (6735..6750)
        val doors = region.planes[0].chunks.flatMap { column ->
            column.filterNotNull().flatMap { chunk ->
                (0 until 8).flatMap { x ->
                    (0 until 8).flatMap { y ->
                        chunk.getObjects(x, y).filterNotNull().filter { it.id in doorLeaves }
                    }
                }
            }
        }
        assertEquals(doorLeaves.toSet(), doors.map { it.id }.toSet())
        for (door in doors) {
            val opposite = requireNotNull(CryptDoorway.forId(door.id)).getOppositeDoorId(door.id)
            assertTrue(doors.any {
                it.id == opposite &&
                    kotlin.math.abs(it.location.x - door.location.x) + kotlin.math.abs(it.location.y - door.location.y) == 1
            }, "Door ${door.id} at ${door.location} has no adjacent leaf $opposite")
        }
        log(javaClass, Log.INFO, "Verified adjacent partners for ${doors.size} Barrows door leaves.")
    }

    @Test
    fun rewardPotentialCapsCombatLevelsBeforeAddingTheBrotherBonus() {
        TestUtils.getMockPlayer("barrows_reward").use { player ->
            player.location = Location.create(3552, 9695, 0)
            assertEquals(0, BarrowsSession.rewardPotential(player))
            player.savedData.activityData.barrowsBrothers.fill(true)
            assertEquals(668, BarrowsSession.rewardPotential(player))
            repeat(8) { BarrowsSession.recordCreatureKill(player, 52) }
            assertEquals(1012, BarrowsSession.rewardPotential(player))
            log(javaClass, Log.INFO, "Six brothers gave 668 potential, reaching 1012 with eight bloodworms.")
        }
    }

    @Test
    fun lootedCryptClosesRestoredOverlay() {
        val player = TestUtils.getMockPlayer("barrows_looted")
        player.location = Location.create(3555, 9697, 3)
        player.setAttribute("/save:barrow:looted", true)
        val area = BarrowsArea()
        area.areaEnter(player)
        try {
            player.interfaceManager.openOverlay(Component(Components.BARROWS_OVERLAY_24))
            assertEquals(Components.BARROWS_OVERLAY_24, player.interfaceManager.overlay?.id)
            area.tick()
            assertNotEquals(Components.BARROWS_OVERLAY_24, player.interfaceManager.overlay?.id)
            log(javaClass, Log.INFO, "Barrows area tick closed restored overlay 24 in the looted crypt.")
        } finally {
            area.areaLeave(player, true)
        }
    }
}
