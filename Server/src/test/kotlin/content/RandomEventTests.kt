package content

import TestUtils
import content.global.random.RandomEvents
import core.api.*
import core.game.system.timer.impl.AntiMacro
import core.game.world.map.Location
import core.game.world.map.zone.impl.WildernessZone
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import shared.consts.Items
import shared.consts.NPCs

class RandomEventTests {
    init {
        TestUtils.preTestSetup()
    }

    @Test fun loginShouldRegisterRandomEventTimer() {
        TestUtils.getMockPlayer("antimacroAutoRegister").use { p ->
            Assertions.assertNotNull(getTimer<AntiMacro>(p))
        }
    }

    @Test fun loginShouldSetNextSpawn() {
        TestUtils.getMockPlayer("antimacroautosetsnextspawnifunset").use { p ->
            val timer = getTimer<AntiMacro>(p) ?: Assertions.fail("AntiMacro timer is null.")
            Assertions.assertNotEquals(getWorldTicks(), timer.nextExecution)
            Assertions.assertEquals(true, timer.nextExecution - getWorldTicks() >= AntiMacro.MIN_DELAY_TICKS)
            Assertions.assertEquals(true, timer.nextExecution - getWorldTicks() <= AntiMacro.MAX_DELAY_TICKS)
        }
    }

    @Test fun remainingDelayShouldPersistRelog() {
        TestUtils.getMockPlayer("antimacrotimeremainingpersists").use { p ->
            val timer = getTimer<AntiMacro>(p) ?: Assertions.fail("AntiMacro timer is null.")
            timer.nextExecution = getWorldTicks() + 666
            p.relog(ticksToWait = 100)
            Assertions.assertEquals(getWorldTicks() + 666, getTimer<AntiMacro>(p)!!.nextExecution)
        }
    }

    @Test fun delayShouldBeRestartedOnceDepleted() {
        TestUtils.getMockPlayer("delayrestartoncedepleted").use { p ->
            val timer = getTimer<AntiMacro>(p) ?: Assertions.fail("AntiMacro timer is null.")
            TestUtils.advanceTicks(2, false)
            val scheduledTick = getWorldTicks() + 5
            timer.nextExecution = scheduledTick
            TestUtils.advanceTicks(6, false)
            Assertions.assertTrue(timer.nextExecution - scheduledTick in AntiMacro.MIN_DELAY_TICKS..AntiMacro.MAX_DELAY_TICKS)
        }
    }

    @Test fun shouldSpawnRandomEventGivenNoRestrictions() {
        TestUtils.getMockPlayer("antimacroshouldspawnrandom").use { p ->
            val timer = getTimer<AntiMacro>(p) ?: Assertions.fail("AntiMacro timer is null!")
            TestUtils.advanceTicks(5, false)
            AntiMacro.unpause(p)
            timer.nextRandom = RandomEvents.GENIE
            timer.nextExecution = getWorldTicks() + 5
            TestUtils.advanceTicks(12, false)
            Assertions.assertEquals(1, amountInInventory(p, Items.LAMP_2528), "Scheduled Genie did not deliver its lamp.")
            Assertions.assertNull(AntiMacro.getEventNpc(p), "Genie should disappear after delivering the lamp.")
            Assertions.assertNull(timer.nextRandom)
            Assertions.assertTrue(timer.nextExecution > getWorldTicks())
        }
    }

    @Test fun shouldNotSpawnForArtificialPlayer() {
        TestUtils.getMockPlayer("antimacroshouldspawnrandom", isBot = true).use { p ->
            val timer = getTimer<AntiMacro>(p)
            Assertions.assertEquals(null, timer)
        }
    }

    @Test fun teleportAndNotePunishmentShouldNotAffectAlreadyNotedItems() {
        TestUtils.getMockPlayer("teleportpunishment1").use { p ->
            val event = content.global.random.event.genie.GenieNPC().apply { player = p }

            addItem(p, Items.RAW_SHARK_384, 1000)
            event.noteAndTeleport()

            Assertions.assertEquals(1000, amountInInventory(p, Items.RAW_SHARK_384))
        }
    }

    @Test fun teleportAndNotePunishmentShouldNoteNotableUnnotedItems() {
        TestUtils.getMockPlayer("teleportpunishment2").use { p ->
            val event = content.global.random.event.genie.GenieNPC().apply { player = p }

            addItem(p, Items.ABYSSAL_WHIP_4151, 5)
            event.noteAndTeleport()

            Assertions.assertEquals(5, amountInInventory(p, Items.ABYSSAL_WHIP_4152))
            Assertions.assertEquals(0, amountInInventory(p, Items.ABYSSAL_WHIP_4151))
        }
    }

    @Test fun teleportAndNotePunishmentShouldNotAffectUnnotableItems() {
        TestUtils.getMockPlayer("teleportpunishment3").use { p ->
            val event = content.global.random.event.genie.GenieNPC().apply { player = p }

            addItem(p, Items.AIR_RUNE_556, 30)
            event.noteAndTeleport()

            Assertions.assertEquals(30, amountInInventory(p, Items.AIR_RUNE_556))
        }
    }

    @Test fun randomEventShouldNotSpawnInEventRestrictedArea() {
        TestUtils.getMockPlayer("antimacronospawninrestrictedzone").use { p ->
            val timer = getTimer<AntiMacro>(p) ?: Assertions.fail("AntiMacro timer was null!")
            TestUtils.advanceTicks(5, false)

            // Wilderness is Random Event restricted
            WildernessZone.instance.configure()
            val loc = Location.create(3131, 3595)
            p.location = loc

            Assertions.assertEquals(loc, p.location)

            AntiMacro.unpause(p)
            timer.nextRandom = RandomEvents.GENIE
            timer.nextExecution = getWorldTicks() + 5
            TestUtils.advanceTicks(10, false)
            Assertions.assertNull(AntiMacro.getEventNpc(p))
            Assertions.assertEquals(0, amountInInventory(p, Items.LAMP_2528))
            Assertions.assertEquals(RandomEvents.GENIE, timer.nextRandom)
        }
    }

    // FIXME
    // @Test fun randomEventShouldNotSpawnIfOneAlreadyActive() {
    //    TestUtils.getMockPlayer("antimacronospawnifalreadyhas").use { p ->
    //        val timer = getTimer<AntiMacro>(p) ?: Assertions.fail("AntiMacro timer was null!")
    //        TestUtils.advanceTicks(5, false)
    //        timer.nextExecution = getWorldTicks() + 5
    //        TestUtils.advanceTicks(10, false)
    //        Assertions.assertNotNull(AntiMacro.getEventNpc(p))

    //        val previousEvent = AntiMacro.getEventNpc(p)

    //        timer.nextExecution = getWorldTicks() + 5
    //        TestUtils.advanceTicks(10, false)
    //        Assertions.assertNotNull(AntiMacro.getEventNpc(p))
    //        Assertions.assertEquals(previousEvent, AntiMacro.getEventNpc(p))
    //    }
    // }

    // FIXME
    // @Test fun randomEventShouldSpawnIfCurrentOneIsInactive() {
    //    TestUtils.getMockPlayer("antimacrospawnifcurrentinactive").use { p ->
    //        val timer = getTimer<AntiMacro>(p) ?: Assertions.fail("AntiMacro timer was null!")
    //        TestUtils.advanceTicks(5, false)
    //        timer.nextExecution = getWorldTicks() + 5
    //        TestUtils.advanceTicks(10, false)
    //        Assertions.assertNotNull(AntiMacro.getEventNpc(p))

    //        val previousEvent = AntiMacro.getEventNpc(p)
    //        AntiMacro.terminateEventNpc(p)

    //        timer.nextExecution = getWorldTicks() + 5
    //        TestUtils.advanceTicks(10, false)
    //        Assertions.assertNotNull(AntiMacro.getEventNpc(p))
    //        Assertions.assertNotEquals(previousEvent, AntiMacro.getEventNpc(p))
    //    }
    // }

    @Test fun randomEventSystemShouldSupportPauseAndUnpause() {
        TestUtils.getMockPlayer("antimacropause").use { p ->
            val timer = getTimer<AntiMacro>(p) ?: Assertions.fail("AntiMacro timer was null!")
            TestUtils.advanceTicks(5, false)
            timer.nextExecution = getWorldTicks() + 5

            timer.nextRandom = RandomEvents.GENIE
            AntiMacro.pause(p)
            TestUtils.advanceTicks(10, false)
            Assertions.assertTrue(timer.paused)
            Assertions.assertNull(AntiMacro.getEventNpc(p))
            Assertions.assertEquals(0, amountInInventory(p, Items.LAMP_2528))
            Assertions.assertEquals(RandomEvents.GENIE, timer.nextRandom)

            AntiMacro.unpause(p)
            Assertions.assertFalse(timer.paused)
            timer.nextExecution = getWorldTicks() + 5
            TestUtils.advanceTicks(12, false)
            Assertions.assertEquals(1, amountInInventory(p, Items.LAMP_2528))
            Assertions.assertNull(AntiMacro.getEventNpc(p))
            Assertions.assertNull(timer.nextRandom)
            Assertions.assertTrue(timer.nextExecution > getWorldTicks())
        }
    }

    @Test fun shouldBeAbleToForceRandomEvent() {
        TestUtils.getMockPlayer("antimacroforcerand").use { p ->
            TestUtils.advanceTicks(5, false)
            AntiMacro.forceEvent(p)
            TestUtils.advanceTicks(1, false)
            Assertions.assertTrue(
                AntiMacro.getEventNpc(p) != null || amountInInventory(p, Items.LAMP_2528) == 1,
                "Forced random event did not spawn or deliver a lamp.",
            )
        }
    }

    @Test fun shouldBeAbleToForceSpecificRandomEvent() {
        TestUtils.getMockPlayer("antimacroforcespecific").use { p ->
            TestUtils.advanceTicks(5, false)
            AntiMacro.forceEvent(p, RandomEvents.TREE_SPIRIT)
            TestUtils.advanceTicks(1, false)
            Assertions.assertNotNull(AntiMacro.getEventNpc(p))
            Assertions.assertEquals(NPCs.TREE_SPIRIT_4470, AntiMacro.getEventNpc(p)?.originalId)
        }
    }

    @Test fun parseAntiMacroCommandArgsShouldReturnExpectedValues() {
        val testData =
            arrayOf(
                Triple("revent -p test", "test", null),
                Triple("revent -p test ", "test", null),
                Triple("revent -p test -e certer ", "test", RandomEvents.CERTER),
                Triple("revent -p test_user -e Sandwich lady", "test_user", RandomEvents.SANDWICH_LADY),
                Triple("revent -p test user -e sandwich Lady ", "test_user", RandomEvents.SANDWICH_LADY),
                Triple("revent -e sandwich Lady -p test user ", "test_user", RandomEvents.SANDWICH_LADY),
                Triple("revent test", "test", null),
                Triple("revent test -e sAndwich Lady", "test", RandomEvents.SANDWICH_LADY),
            )

        for ((commandStr, expectedUser, expectedEvent) in testData) {
            val (resultUser, resultEvent) = AntiMacro.parseCommandArgs(commandStr, "revent")
            Assertions.assertEquals(expectedUser, resultUser)
            Assertions.assertEquals(expectedEvent, resultEvent)
        }
    }
}
