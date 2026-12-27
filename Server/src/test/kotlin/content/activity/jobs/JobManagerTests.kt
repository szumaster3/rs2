package content.activity.jobs

import TestUtils
import content.data.items.LampItem
import content.global.activity.jobs.impl.BoneBuryingJobs
import content.global.activity.jobs.impl.CombatJobs
import core.game.event.BoneBuryEvent
import core.game.event.NPCKillEvent
import core.game.ge.GEDB
import core.game.ge.GrandExchange
import core.game.world.map.Location
import shared.consts.NPCs
import content.global.activity.jobs.JobManager
import content.global.activity.jobs.impl.Employers
import content.global.activity.jobs.impl.ProductionJobs
import core.api.addItem
import core.api.amountInInventory
import core.game.node.entity.npc.NPC
import core.game.node.item.Item
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import shared.consts.Items

class JobManagerTests {
    companion object {
        init {
            TestUtils.preTestSetup()
            GEDB.init("ge_test.db")
        }
    }

    @Test fun catalogueHasUniqueKeysAndAccessibleEmployers() {
        val jobs = ProductionJobs.values().toList() + CombatJobs.values() + BoneBuryingJobs.values()
        for (employer in jobs.flatMap { it.employers }.distinct()) {
            assertTrue(core.cache.def.impl.NPCDefinition.forId(employer.npcId).hasAction("Work-for"), employer.name)
        }
        assertEquals(jobs.size, jobs.map { it.saveKey }.distinct().size)
        assertEquals(76, ProductionJobs.values().size)
        assertEquals(6, CombatJobs.values().size)
        assertEquals(3, BoneBuryingJobs.values().size)
        assertEquals(76, ProductionJobs.values().map { it.itemId }.distinct().size)
        for (task in ProductionJobs.values()) {
            assertTrue(task.getAmount() in task.lower..task.upper)
            assertTrue(task.lower > 0 && task.upper <= 28)
        }
        assertEquals(8, ProductionJobs.STEEL_BATTLEAXE.getAmount())
        assertEquals(9, ProductionJobs.STEEL_WARHAMMER.getAmount())
        assertEquals(24, ProductionJobs.AIR_RUNE.getAmount())
    }

    @Test fun levelOneSmithCanOnlyReceiveBronzeDaggersOrBars() {
        TestUtils.getMockPlayer("jobs-skill").use { player ->
            val manager = JobManager.getInstance(player)
            repeat(6) {
                assertTrue(manager.generate(NPC(Employers.SMELTING_TUTOR.npcId)))
                assertTrue(manager.job == ProductionJobs.BRONZE_DAGGER || manager.job == ProductionJobs.BRONZE_BAR)
            }
        }
    }

    @Test fun assignmentsExpireIndividuallyAfterAnHourOnline() {
        TestUtils.getMockPlayer("jobs-limit").use { player ->
            val manager = JobManager.getInstance(player)
            val tutor = NPC(Employers.GEE.npcId)
            assertFalse(manager.generate(NPC(1)))
            assertTrue(manager.generate(tutor))
            player.setAttribute("/save:adventurers-log:play-time-millis", 60_000L)
            repeat(5) { assertTrue(manager.generate(tutor)) }
            assertTrue(manager.hasReachedJobLimit())
            assertEquals(Employers.GEE, manager.employer)
            val previous = manager.job
            assertFalse(manager.generate(NPC(Employers.PRAYER_TUTOR.npcId)))
            assertSame(previous, manager.job)
            player.relog()
            val restored = JobManager.getInstance(player)
            assertSame(previous, restored.job)
            assertEquals(Employers.GEE, restored.employer)
            assertEquals(manager.jobAmount, restored.jobAmount)
            player.setAttribute("/save:adventurers-log:play-time-millis", 3_599_999L)
            assertTrue(restored.hasReachedJobLimit())
            player.setAttribute("/save:adventurers-log:play-time-millis", 3_600_000L)
            assertTrue(restored.generate(tutor))
            assertTrue(restored.hasReachedJobLimit())
            player.setAttribute("/save:adventurers-log:play-time-millis", 3_660_000L)
            assertFalse(restored.hasReachedJobLimit())
        }
    }

    @Test fun onlyCompletedJobsPayOnceAndEveryFifteenthGrantsALamp() {
        TestUtils.getMockPlayer("jobs-rewards").use { player ->
            val tutor = NPC(Employers.GEE.npcId)
            var coins = 0
            for (count in 1..30) {
                if (count == 15) {
                    player.relog()
                    assertFalse(JobManager.getInstance(player).hasJob())
                }
                player.setAttribute("/save:adventurers-log:play-time-millis", count * 3_600_000L)
                val manager = JobManager.getInstance(player)
                assertTrue(manager.generate(tutor))
                manager.job = CombatJobs.GIANT_RATS
                manager.rewardPlayer(tutor.id)
                assertTrue(manager.hasJob())
                coins += manager.jobOriginalAmount * 250
                manager.jobAmount = 0
                manager.rewardPlayer(tutor.id)
                manager.rewardPlayer(tutor.id)
                assertFalse(manager.hasJob())
                assertEquals(coins, amountInInventory(player, Items.COINS_995))
                assertEquals(count / 15, amountInInventory(player, Items.ANTIQUE_LAMP_13463))
            }
        }
    }

    @Test fun partialDeliveryDoesNotEarnCredit() {
        TestUtils.getMockPlayer("jobs-items").use { player ->
            val manager = JobManager.getInstance(player)
            val tutor = NPC(Employers.IAIN.npcId)
            manager.job = ProductionJobs.AIR_RUNE
            manager.jobOriginalAmount = 24
            manager.jobAmount = 24
            assertTrue(addItem(player, Items.AIR_RUNE_556, 23))
            assertEquals(23, manager.deliveryAmount())
            manager.turnInItems(tutor.id)
            manager.rewardPlayer(tutor.id)
            assertEquals(1, manager.jobAmount)
            assertEquals(0, player.getAttribute("jobs:completed", 0))
            assertTrue(addItem(player, Items.AIR_RUNE_556))
            manager.turnInItems(tutor.id)
            manager.rewardPlayer(tutor.id)
            assertEquals(1, player.getAttribute("jobs:completed", 0))
            val price = (GrandExchange.getRecommendedPrice(Items.AIR_RUNE_556) * 0.95).toInt().coerceAtLeast(1)
            assertEquals(24 * price, amountInInventory(player, Items.COINS_995))
        }
    }

    @Test fun deliveryAcceptsNotesAndLeavesExcessInInventory() {
        TestUtils.getMockPlayer("jobs-notes").use { player ->
            val manager = JobManager.getInstance(player)
            val tutor = NPC(Employers.CRAFTING_TUTOR.npcId)
            manager.job = ProductionJobs.WOOL
            manager.jobOriginalAmount = 22
            manager.jobAmount = 22
            val note = Item(Items.WOOL_1737).noteChange
            assertNotEquals(Items.WOOL_1737, note)
            assertTrue(addItem(player, Items.WOOL_1737))
            assertTrue(addItem(player, note, 24))
            assertEquals(25, manager.deliveryAmount())
            manager.turnInItems(tutor.id)
            assertEquals(0, manager.jobAmount)
            assertEquals(3, amountInInventory(player, note))
        }
    }

    @Test fun newJobsCountOnlyMatchingEvents() {
        TestUtils.getMockPlayer("jobs-events").use { player ->
            JobManager().login(player)
            val manager = JobManager.getInstance(player)
            manager.job = CombatJobs.GIANT_RATS
            manager.jobAmount = 22
            player.dispatch(NPCKillEvent(NPC(NPCs.COW_81)))
            player.dispatch(NPCKillEvent(NPC(NPCs.GIANTRAT_86)))
            assertEquals(21, manager.jobAmount)
            manager.job = BoneBuryingJobs.BURY_CABBAGE_FIELD
            manager.jobAmount = 22
            manager.jobOriginalAmount = 22
            player.location = Location.create(3222, 3218, 0)
            player.dispatch(BoneBuryEvent(Items.BONES_526))
            assertEquals(22, manager.jobAmount)
            player.location = Location.create(3200, 3292, 0)
            repeat(22) { player.dispatch(BoneBuryEvent(Items.BONES_526)) }
            assertEquals(0, manager.jobAmount)
            manager.rewardPlayer(Employers.PRAYER_TUTOR.npcId)
            val price = (GrandExchange.getRecommendedPrice(Items.BONES_526) * 0.95).toInt().coerceAtLeast(1)
            assertEquals(22 * price, amountInInventory(player, Items.COINS_995))
        }
    }

    @Test fun sharedJobOnlyAcceptsDeliveryAndPaysAtTheAssigningEmployer() {
        val wool = ProductionJobs.BALL_OF_WOOL
        assertEquals(setOf(Employers.IAIN, Employers.CRAFTING_TUTOR), wool.employers)
        for (owner in wool.employers) {
            val other = wool.employers.single { it != owner }
            TestUtils.getMockPlayer("jobs-owner-${owner.npcId}").use { player ->
                player.setAttribute("/save:jobs:key", wool.saveKey)
                player.setAttribute("/save:jobs:employer", owner.npcId)
                player.setAttribute("/save:jobs:amount", 22)
                player.setAttribute("/save:jobs:original_amount", 22)
                val manager = JobManager.getInstance(player)
                assertSame(wool, manager.job)
                assertEquals(owner, manager.employer)
                val note = Item(wool.itemId).noteChange
                assertTrue(addItem(player, note, 22))
                manager.turnInItems(other.npcId)
                assertEquals(22, amountInInventory(player, note))
                assertEquals(22, manager.jobAmount)
                manager.turnInItems(owner.npcId)
                assertEquals(0, manager.jobAmount)
                manager.rewardPlayer(other.npcId)
                assertEquals(0, amountInInventory(player, Items.COINS_995))
                assertSame(wool, manager.job)
                manager.rewardPlayer(owner.npcId)
                assertTrue(amountInInventory(player, Items.COINS_995) > 0)
                assertNull(manager.employer)
                assertEquals(-1, player.getAttribute("jobs:employer", -2))
            }
        }
    }

    @Test fun missingOrUnrelatedEmployerCannotClaimSharedJob() {
        TestUtils.getMockPlayer("jobs-invalid").use { player ->
            player.setAttribute("/save:jobs:key", ProductionJobs.BALL_OF_WOOL.saveKey)
            assertFalse(JobManager.getInstance(player).hasJob())
            player.setAttribute("/save:jobs:employer", Employers.GEE.npcId)
            player.relog()
            assertFalse(JobManager.getInstance(player).hasJob())
        }
    }

    @Test fun savedEmployerSurvivesRelogAndChangesWithNewAssignment() {
        TestUtils.getMockPlayer("jobs-owner").use { player ->
            player.setAttribute("/save:jobs:key", ProductionJobs.BALL_OF_WOOL.saveKey)
            player.setAttribute("/save:jobs:employer", Employers.CRAFTING_TUTOR.npcId)
            player.relog()
            val manager = JobManager.getInstance(player)
            assertSame(ProductionJobs.BALL_OF_WOOL, manager.job)
            assertEquals(Employers.CRAFTING_TUTOR, manager.employer)
            assertTrue(manager.generate(NPC(Employers.IAIN.npcId)))
            assertEquals(Employers.IAIN.npcId, player.getAttribute("jobs:employer", -1))
            player.relog()
            assertEquals(Employers.IAIN, JobManager.getInstance(player).employer)
        }
    }

    @Test fun jobsLampScalesWithChosenLevel() {
        val lamp = requireNotNull(LampItem.forItem(Item(Items.ANTIQUE_LAMP_13463)))
        assertTrue(lamp.requiredLevel <= 1)
        assertEquals(25, lamp.experienceForLevel(1))
        assertEquals(1250, lamp.experienceForLevel(50))
        assertEquals(2475, lamp.experienceForLevel(99))
        assertEquals(500, LampItem.STRONGHOLD_LAMP.experienceForLevel(50))
        assertEquals(100, LampItem.RANDOM_EVENT_LAMP_0.experienceForLevel(10))
    }
}
