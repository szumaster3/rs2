package content.activity.wise_old_man_tasks

import TestUtils
import content.global.activity.wise_old_man_tasks.WomAssignments
import content.global.activity.wise_old_man_tasks.WomDeliveryTasks
import content.global.activity.wise_old_man_tasks.WomTaskReward
import core.api.addItem
import core.api.amountInInventory
import core.api.getAttribute
import core.api.itemDefinition
import core.api.removeItem
import core.game.node.entity.skill.Skills
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import shared.consts.Items
import shared.consts.NPCs

class WomDeliveryTests {
    init {
        TestUtils.preTestSetup()
    }

    @Test fun onlyLettersShouldGoToOtherNpcs() {
        val tasks = WomDeliveryTasks.values()
        assertEquals(7, tasks.filter { it.isLetter }.map { it.npcId }.distinct().size)
        val fetch = tasks.filterNot { it.isLetter }
        assertEquals(34, fetch.count { !it.hard })
        assertEquals(17, fetch.count { it.hard })
        assertTrue(fetch.all { it.npcId == NPCs.WISE_OLD_MAN_2253 && it.minAmount in 3..it.maxAmount && it.maxAmount <= 15 })
        assertTrue(WomDeliveryTasks.RELDO_MESSAGE.addressedTo(NPCs.RELDO_NORMAL_2661))
    }

    @Test fun partialLoadsShouldOnlyConsumeOutstandingItems() {
        TestUtils.getMockPlayer("wom-logs").use { p ->
            p.inventory.clear()
            WomAssignments.assign(p, WomDeliveryTasks.HIGH_PRIEST_LOGS)
            repeat(2) { addItem(p, Items.LOGS_1511) }
            WomAssignments.request(p)
            assertEquals(3, getAttribute(p, "wom-amount", 0))
            assertEquals(0, amountInInventory(p, Items.LOGS_1511))
            repeat(4) { addItem(p, Items.LOGS_1511) }
            WomAssignments.request(p)
            assertNull(WomDeliveryTasks.current(p))
            assertEquals(1, amountInInventory(p, Items.LOGS_1511))
        }
    }

    @Test fun bankNotesShouldNotCountTowardsDelivery() {
        TestUtils.getMockPlayer("wom-notes").use { p ->
            p.inventory.clear()
            val notes = itemDefinition(Items.LOGS_1511).noteId
            WomAssignments.assign(p, WomDeliveryTasks.HIGH_PRIEST_LOGS)
            addItem(p, notes, 5)
            WomAssignments.request(p)
            addItem(p, Items.LOGS_1511)
            WomAssignments.offer(p, notes)
            assertEquals(1, amountInInventory(p, Items.LOGS_1511))
            assertEquals(5, amountInInventory(p, notes))
            assertEquals(5, getAttribute(p, "wom-amount", 0))
        }
    }

    @Test fun lettersShouldOnlyBeRedeemableOnceByTheirRecipient() {
        TestUtils.getMockPlayer("wom-letter").use { p ->
            p.inventory.clear()
            WomAssignments.assign(p, WomDeliveryTasks.THURGO_MESSAGE)
            repeat(2) { WomAssignments.request(p) }
            assertFalse(WomAssignments.deliverLetter(p, NPCs.ORACLE_746))
            assertEquals(1, amountInInventory(p, Items.OLD_MANS_MESSAGE_5506))
            assertTrue(WomAssignments.deliverLetter(p, NPCs.THURGO_604))
            assertNull(WomDeliveryTasks.current(p))
            assertEquals(0, amountInInventory(p, Items.OLD_MANS_MESSAGE_5506))
            assertFalse(WomAssignments.deliverLetter(p, NPCs.THURGO_604))
        }
    }

    @Test fun fullBackpackAndLostLetterShouldPreserveTheSameAssignment() {
        TestUtils.getMockPlayer("wom-replace").use { p ->
            p.inventory.clear()
            repeat(28) { addItem(p, Items.LOGS_1511) }
            WomAssignments.assign(p, WomDeliveryTasks.HIGH_PRIEST_MESSAGE)
            WomAssignments.request(p)
            assertFalse(WomAssignments.deliverLetter(p, NPCs.HIGH_PRIEST_OF_ENTRANA_216))
            p.inventory.clear()
            WomAssignments.request(p)
            assertTrue(removeItem(p, Items.OLD_MANS_MESSAGE_5506))
            WomAssignments.request(p)
            assertEquals(WomDeliveryTasks.HIGH_PRIEST_MESSAGE, WomDeliveryTasks.current(p))
            assertTrue(WomAssignments.deliverLetter(p, NPCs.HIGH_PRIEST_OF_ENTRANA_216))
        }
    }

    @Test fun anchoviesShouldRequireFishingLevelFifteen() {
        TestUtils.getMockPlayer("wom-fishing").use { p ->
            p.skills.setStaticLevel(Skills.FISHING, 14)
            assertFalse(WomDeliveryTasks.ANCHOVIES.eligible(p))
            p.skills.setStaticLevel(Skills.FISHING, 15)
            assertTrue(WomDeliveryTasks.ANCHOVIES.eligible(p))
        }
    }

    @Test fun rewardsShouldUseValidItemIdsAndRespectDifficulty() {
        for (hard in listOf(false, true)) {
            for (roll in 1..9) {
                val rewards = WomTaskReward.items(roll, hard)
                assertTrue(rewards.isNotEmpty())
                assertTrue(rewards.all { (id, count) -> id > 0 && count > 0 })
                if (roll in 4..5) assertTrue(rewards.keys.all { !itemDefinition(it).isUnnoted })
                if (roll in 8..9) {
                    val coins = rewards.getValue(Items.COINS_995)
                    assertTrue(coins in (if (hard) 990..1020 else 185..215))
                }
            }
        }
    }
}
