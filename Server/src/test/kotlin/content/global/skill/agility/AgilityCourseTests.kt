package content.global.skill.agility

import TestUtils
import content.global.skill.agility.courses.AgileReward
import content.global.skill.agility.courses.ApeAtollCourse
import content.global.skill.agility.courses.GnomeStrongholdCourse
import content.global.skill.agility.courses.WildernessCourse
import content.global.skill.agility.courses.advancedbarbarian.AdvancedBarbarianCourse
import content.global.skill.agility.courses.advancedgnome.AdvancedGnomeCourse
import content.global.skill.agility.courses.barbarian.BarbarianOutpostCourse
import content.global.skill.agility.courses.penguin.PenguinCourse
import content.global.skill.agility.courses.skullball.SkullballCourse
import content.global.skill.agility.shortcuts.MeiyerditchJuttingWallShortcut
import content.global.skill.agility.shortcuts.YanilleClimbingRocksShortcut
import core.game.event.SelfDeathEvent
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import shared.consts.Items
import shared.consts.Scenery as Locs

class AgilityCourseTests {
    init {
        TestUtils.preTestSetup()
    }

    @Test
    fun wildernessRequiresAllFiveObstaclesInOrderAndPaysOnce() {
        TestUtils.getMockPlayer("wildlap").use { player ->
            val course = WildernessCourse().getCourse(player)
            val before = player.skills.getExperience(Skills.AGILITY)
            for (index in listOf(0, 2, 1, 3, 4)) course.flag(index)
            for (index in listOf(0, 1, 1, 2, 3, 4)) course.flag(index)
            for (index in listOf(0, 1, 2, 0, 3, 4)) course.flag(index)
            assertEquals(before, player.skills.getExperience(Skills.AGILITY))
            repeat(5) { course.flag(it) }
            course.flag(4)
            assertEquals(before + 499.0, player.skills.getExperience(Skills.AGILITY))
        }
    }

    @Test
    fun apeAtollBonusBelongsToThePlayerWhoCompletedTheLap() {
        TestUtils.getMockPlayer("apeone").use { first ->
            TestUtils.getMockPlayer("apetwo").use { second ->
                val handler = ApeAtollCourse()
                val a = handler.getCourse(first)
                val b = handler.getCourse(second)
                val before = first.skills.getExperience(Skills.AGILITY)
                val other = second.skills.getExperience(Skills.AGILITY)
                repeat(5) { a.flag(it) }
                b.flag(5)
                assertEquals(other, second.skills.getExperience(Skills.AGILITY))
                assertEquals(before, first.skills.getExperience(Skills.AGILITY))
                a.flag(5)
                assertEquals(before + 300.0, first.skills.getExperience(Skills.AGILITY))
            }
        }
    }

    @Test
    fun deathAndLogoutDiscardPartialLaps() {
        TestUtils.getMockPlayer("lapreset").use { player ->
            val course = GnomeStrongholdCourse().getCourse(player)
            val before = player.skills.getExperience(Skills.AGILITY)
            repeat(6) { course.flag(it) }
            player.dispatch(SelfDeathEvent(player))
            course.flag(6)
            repeat(6) { course.flag(it) }
            player.logoutListeners.getValue("agility-course").invoke(player)
            course.flag(6)
            assertEquals(before, player.skills.getExperience(Skills.AGILITY))
            repeat(7) { course.flag(it) }
            assertEquals(before + 39.0, player.skills.getExperience(Skills.AGILITY))
        }
    }

    @Test
    fun failedRopeWithoutAnimationStillLandsInThePit() {
        TestUtils.getMockPlayer("ropefall").use { player ->
            player.location = Location(3005, 3953, 0)
            val pit = Location(3005, 10357, 0)
            val before = player.skills.getExperience(Skills.AGILITY)
            AgilityHandler.fail(player, 0, pit, null, 0, null)
            assertEquals(pit, player.properties.teleportLocation)
            assertEquals(before, player.skills.getExperience(Skills.AGILITY))
        }
    }

    @Test
    fun advancedEntryUsesBoostedLevelOnlyAtTheFork() {
        val gnome = AdvancedGnomeCourse()
        assertFalse(gnome.allowed(Locs.TREE_43528, 84))
        assertTrue(gnome.allowed(Locs.TREE_43528, 85))
        assertTrue(gnome.allowed(Locs.SIGNPOST_43581, 84))
        val barbarian = AdvancedBarbarianCourse()
        assertFalse(barbarian.allowed(Locs.WALL_43533, 89))
        assertTrue(barbarian.allowed(Locs.WALL_43533, 90))
        assertTrue(barbarian.allowed(Locs.ROOF_43532, 89))
    }

    @Test
    fun gnomeSignpostFailureCompletesTheRouteButDoesNotCountForLegs() {
        TestUtils.getMockPlayer("gnomelap").use { player ->
            val before = player.skills.getExperience(Skills.AGILITY)
            fun lap(failed: Boolean) {
                val basic = GnomeStrongholdCourse().getCourse(player)
                repeat(3) { basic.flag(it) }
                val advanced = AdvancedGnomeCourse().getCourse(player)
                for (index in 3..6) advanced.flag(index, failed && index == 4)
            }
            lap(true)
            assertEquals(0, AgileReward.LEGS.laps(player))
            assertEquals(before + 630.0, player.skills.getExperience(Skills.AGILITY))
            lap(false)
            assertEquals(1, AgileReward.LEGS.laps(player))
            assertEquals(before + 1260.0, player.skills.getExperience(Skills.AGILITY))
        }
    }

    @Test
    fun advancedBarbarianAcceptsOnlyTheMatchingSharedStart() {
        TestUtils.getMockPlayer("barblap").use { player ->
            val before = player.skills.getExperience(Skills.AGILITY)
            for (basic in listOf(GnomeStrongholdCourse(), BarbarianOutpostCourse())) {
                val start = basic.getCourse(player)
                repeat(2) { start.flag(it) }
                val route = AdvancedBarbarianCourse().getCourse(player)
                for (index in 2..7) route.flag(index)
                if (basic is GnomeStrongholdCourse) assertEquals(before, player.skills.getExperience(Skills.AGILITY))
            }
            assertEquals(before + 615.0, player.skills.getExperience(Skills.AGILITY))
            assertEquals(1, AgileReward.TOP.laps(player))
            assertEquals(0, AgileReward.LEGS.laps(player))
        }
    }

    @Test
    fun rewardRequires250PerfectLapsAndCannotBeDuplicated() {
        TestUtils.getMockPlayer("agilelegs").use { player ->
            val legs = AgileReward.LEGS
            repeat(249) { legs.complete(player) }
            legs.claim(player)
            assertFalse(player.inventory.contains(Items.AGILE_LEGS_14938, 1))
            legs.complete(player)
            legs.claim(player)
            legs.claim(player)
            assertTrue(player.inventory.contains(Items.AGILE_LEGS_14938, 1))
            assertFalse(player.inventory.contains(Items.AGILE_LEGS_14938, 2))
        }
    }

    @Test
    fun penguinPaysOnceForAllJumpsAndOncePerIciclePair() {
        val course = PenguinCourse()
        assertEquals(7, PenguinCourse.stones.size)
        assertEquals(4, PenguinCourse.icicles.size)
        assertTrue(PenguinCourse.icicles.all { it.size == 2 })
        assertEquals(55.0, PenguinCourse.experience(0))
        for (index in 1..6) assertEquals(0.0, PenguinCourse.experience(index))
        assertEquals(80.0, PenguinCourse.experience(7))
        for (index in 8..11) assertEquals(40.0, PenguinCourse.experience(index))
        assertEquals(180.0, PenguinCourse.experience(12))
        assertEquals(540.0, (0..13).sumOf { PenguinCourse.experience(it) } + course.completionExperience)
    }

    @Test
    fun penguinExitIsAvailableBelowLevelThirtyWithoutFreeBonus() {
        TestUtils.getMockPlayer("pengexit").use { player ->
            player.skills.setLevel(Skills.AGILITY, 29)
            val gate = Scenery(Locs.GATE_21172, 2652, 4039, 1)
            player.location = gate.location
            val before = player.skills.getExperience(Skills.AGILITY)
            assertFalse(PenguinCourse.canTrain(player))
            assertTrue(PenguinCourse().handle(player, gate, "open"))
            assertEquals(before, player.skills.getExperience(Skills.AGILITY))
        }
    }

    @Test
    fun skullballUsesTenGoalsAndAFinalGoalWithTimedExperience() {
        assertEquals(11, SkullballCourse.goals.distinct().size)
        assertEquals(mapOf("tap" to 1, "kick" to 5, "shoot" to 10), SkullballCourse.distances)
        assertEquals(750L, SkullballCourse.experience(239))
        assertEquals(750L, SkullballCourse.experience(240))
        assertEquals(749L, SkullballCourse.experience(243))
        assertEquals(0L, SkullballCourse.experience(3000))
    }

    @Test
    fun shortcutsEnforceLevelsAndApproachFromTheCorrectSide() {
        TestUtils.getMockPlayer("wallclimb").use { player ->
            val rocks = YanilleClimbingRocksShortcut()
            player.skills.setLevel(Skills.AGILITY, 4)
            assertFalse(rocks.checkRequirements(player))
            player.skills.setLevel(Skills.AGILITY, 5)
            assertTrue(rocks.checkRequirements(player))
            assertEquals(25.0, rocks.experience)
            val wall = MeiyerditchJuttingWallShortcut()
            val middle = Scenery(Locs.JUTTING_WALL_30555, 3547, 9826, 0)
            player.skills.setLevel(Skills.AGILITY, 64)
            assertFalse(wall.checkRequirements(player))
            player.skills.setLevel(Skills.AGILITY, 65)
            assertTrue(wall.checkRequirements(player))
            player.location = Location(3544, 9826, 0)
            assertEquals(Location(3545, 9826, 0), wall.getDestination(player, middle))
            player.location = Location(3550, 9826, 0)
            assertEquals(Location(3549, 9826, 0), wall.getDestination(player, middle))
        }
    }
}
