package core

import TestUtils
import core.api.ContainerListener
import core.api.InventoryTransaction
import core.api.inventoryTransaction
import core.game.container.Container
import core.game.container.ContainerEvent
import core.game.node.entity.player.Player
import core.game.node.item.Item
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import shared.consts.Items

class InventoryTransactionTests {
    init {
        TestUtils.preTestSetup()
    }

    private val feathers = Items.FEATHER_314
    private val shafts = Items.ARROW_SHAFT_52
    private val arrows = Items.HEADLESS_ARROW_53
    private val knife = Items.SACRED_CLAY_FLETCHING_KNIFE_14111

    private fun withPlayer(test: (Player) -> Unit) {
        TestUtils.getMockPlayer("inv-changes").use { player ->
            player.inventory.clear(false)
            player.inventory.update()
            test(player)
        }
    }
    private fun observe(inventory: Container, callback: (ContainerEvent) -> Unit): ContainerListener {
        val listener = object : ContainerListener {
            override fun update(container: Container?, event: ContainerEvent?) = callback(requireNotNull(event))
            override fun refresh(container: Container?) = Unit
        }
        inventory.register(listener)
        return listener
    }
    @Test fun failedNestedTransactionCancelsTheOuterBatch() = withPlayer { player ->
        val inv = player.inventory
        assertTrue(inv.add(Item(feathers, 5)))
        val original = requireNotNull(inv[0])
        assertFalse(inventoryTransaction(player) {
            removeFromSlot(original, 2)
            inventoryTransaction(player) { removeItem(shafts) }
            true
        })
        assertSame(original, inv[0])
        assertEquals(5, original.amount)
    }

    @Test fun exceptionDiscardsChangesAndReleasesTransaction() = withPlayer { player ->
        assertThrows(IllegalStateException::class.java) {
            inventoryTransaction(player) {
                addItem(feathers)
                error("cancel")
            }
        }
        assertNull(player.inventory[0])
        assertTrue(inventoryTransaction(player) { addItem(shafts) })
        assertEquals(shafts, player.inventory[0]?.id)
    }

    @Test fun partialRemovalPreservesChargeAndRejectsStaleSelection() = withPlayer { player ->
        val inv = player.inventory
        assertTrue(inv.add(Item(feathers, 5, 7)))
        val selected = requireNotNull(inv[0])
        assertTrue(inventoryTransaction(player) { removeFromSlot(selected, 2) })
        val remainder = requireNotNull(inv[0])
        assertEquals(3, remainder.amount)
        assertEquals(7, remainder.charge)
        assertFalse(inventoryTransaction(player) { removeFromSlot(selected) })
        assertSame(remainder, inv[0])
    }

    @Test fun cleaningReplacesOnlyTheSelectedHerb() = withPlayer { player ->
        val inv = player.inventory
        val grimy = Items.GRIMY_GUAM_199
        assertTrue(inv.add(Item(grimy), Item(grimy)))
        val first = inv[0]
        val changes = InventoryTransaction(player)
        assertTrue(changes.replaceItem(requireNotNull(inv[1]), Item(Items.CLEAN_GUAM_249)))
        assertTrue(changes.commit())
        assertSame(first, inv[0])
        assertEquals(Items.CLEAN_GUAM_249, inv[1]?.id)
    }

    @Test fun staleIngredientCancelsTheWholeTeaMix() = withPlayer { player ->
        val inv = player.inventory
        assertTrue(inv.add(Item(Items.CUP_OF_HOT_WATER_4460), Item(Items.CLEAN_GUAM_249)))
        val cup = requireNotNull(inv[0])
        val changes = InventoryTransaction(player)
        assertTrue(changes.replaceItem(cup, Item(Items.HERB_TEA_MIX_4466)))
        assertFalse(changes.replaceItem(Item(Items.CLEAN_GUAM_249), null))
        assertFalse(changes.commit())
        assertSame(cup, inv[0])
        assertEquals(1, inv.getAmount(Items.CLEAN_GUAM_249))
    }

    @Test fun oneCommitPublishesOnlyTheFinishedBatch() = withPlayer { player ->
        val inv = player.inventory
        assertTrue(inv.add(Item(shafts, 15), Item(feathers, 20), Item(Items.KNIFE_946)))
        val tool = inv[2]
        val updates = mutableListOf<List<Int>>()
        observe(inv) {
            updates.add(listOf(inv.getAmount(shafts), inv.getAmount(feathers), inv.getAmount(arrows)))
        }
        val changes = InventoryTransaction(player)
        assertTrue(changes.removeItem(Item(shafts, 15)))
        assertTrue(changes.removeItem(Item(feathers, 15)))
        assertTrue(changes.addItem(Item(arrows, 15)))
        assertEquals(15, inv.getAmount(shafts))
        assertEquals(20, inv.getAmount(feathers))
        assertEquals(0, inv.getAmount(arrows))
        assertTrue(updates.isEmpty())
        assertTrue(changes.commit())
        assertFalse(changes.commit())
        assertFalse(changes.addItem(Item(arrows)))
        assertEquals(listOf(listOf(0, 5, 15)), updates)
        assertSame(tool, inv[2])
    }
    @Test fun missingSecondIngredientLeavesBothStacksInTheirSlots() = withPlayer { player ->
        val inv = player.inventory
        assertTrue(inv.add(Item(shafts, 15), Item(feathers, 14)))
        val before = inv.toArray().copyOf()
        var updates = 0
        observe(inv) { updates++ }
        val changes = InventoryTransaction(player)
        assertTrue(changes.removeItem(Item(shafts, 15)))
        assertFalse(changes.removeItem(Item(feathers, 15)))
        assertFalse(changes.addItem(Item(arrows, 15)))
        assertFalse(changes.commit())
        before.indices.forEach { assertSame(before[it], inv[it]) }
        assertEquals(15, inv.getAmount(shafts))
        assertEquals(14, inv.getAmount(feathers))
        assertEquals(0, updates)
    }
    @Test fun splitStacksAreConsumedExactlyOnce() = withPlayer { player ->
        val inv = player.inventory
        inv.replace(Item(feathers, 4), 2)
        inv.replace(Item(feathers, 9), 12)
        val changes = InventoryTransaction(player)
        assertTrue(changes.removeItem(Item(feathers, 10)))
        assertTrue(changes.commit())
        assertNull(inv[2])
        assertEquals(3, inv.getAmount(feathers))
        assertEquals(3, inv[12]!!.amount)
        assertEquals(12, inv[12]!!.slot)
    }
    @Test fun fullInventoryRequiresAnActuallyFreedSlot() = withPlayer { player ->
        val inv = player.inventory
        assertTrue(inv.add(Item(shafts, 2), Item(feathers, 3)))
        assertTrue(inv.add(Item(Items.LOGS_1511, inv.freeSlots())))
        val rejected = InventoryTransaction(player)
        assertTrue(rejected.removeItem(Item(shafts)))
        assertTrue(rejected.removeItem(Item(feathers)))
        assertFalse(rejected.hasSpaceFor(Item(arrows)))
        assertFalse(rejected.addItem(Item(arrows)))
        assertFalse(rejected.commit())
        assertEquals(2, inv.getAmount(shafts))
        assertEquals(3, inv.getAmount(feathers))

        val accepted = InventoryTransaction(player)
        assertTrue(accepted.removeItem(Item(shafts, 2)))
        assertTrue(accepted.removeItem(Item(feathers, 2)))
        assertTrue(accepted.addItem(Item(arrows, 2)))
        assertTrue(accepted.commit())
        assertEquals(0, inv.freeSlots())
        assertEquals(2, inv.getAmount(arrows))
        assertEquals(1, inv.getAmount(feathers))
    }
    @Test fun stackLimitRejectsEntireExcessBatchAndAcceptsExactFit() = withPlayer { player ->
        val inv = player.inventory
        assertTrue(inv.add(Item(arrows, Int.MAX_VALUE - 1), Item(feathers, 2)))
        val rejected = InventoryTransaction(player)
        assertTrue(rejected.removeItem(Item(feathers, 2)))
        assertFalse(rejected.addItem(Item(arrows, 2)))
        assertFalse(rejected.commit())
        assertEquals(2, inv.getAmount(feathers))
        assertEquals(Int.MAX_VALUE - 1, inv.getAmount(arrows))
        val exact = InventoryTransaction(player)
        assertTrue(exact.addItem(Item(arrows)))
        assertTrue(exact.commit())
        assertEquals(Int.MAX_VALUE, inv.getAmount(arrows))
        assertFalse(InventoryTransaction(player).hasSpaceFor(Item(arrows)))
    }
    @Test fun invalidAmountsCannotBeCommitted() = withPlayer { player ->
        assertTrue(player.inventory.add(Item(feathers, 5)))
        for (amount in listOf(0, -1)) {
            val removal = InventoryTransaction(player)
            assertFalse(removal.removeItem(Item(feathers, amount)))
            assertFalse(removal.commit())
            val addition = InventoryTransaction(player)
            assertFalse(addition.addItem(Item(arrows, amount)))
            assertFalse(addition.commit())
        }
        assertEquals(5, player.inventory.getAmount(feathers))
        assertEquals(0, player.inventory.getAmount(arrows))
    }
    @Test fun changesToLiveItemFieldsInvalidateThePlan() = withPlayer { player ->
        val inv = player.inventory
        val mutations = listOf<(Item) -> Unit>(
            { it.amount = 2 },
            { it.charge = 20 },
            { it.id = shafts },
        )
        for (mutate in mutations) {
            inv.replace(Item(feathers, 10), 0)
            val live = inv[0]!!
            val changes = InventoryTransaction(player)
            assertTrue(changes.removeItem(Item(feathers, 10)))
            assertTrue(changes.addItem(Item(arrows, 10)))
            mutate(live)
            val expected = live.copy()
            assertFalse(changes.commit())
            assertSame(live, inv[0])
            assertEquals(expected.idHash, live.idHash)
            assertEquals(expected.amount, live.amount)
            assertEquals(0, inv.getAmount(arrows))
        }
    }
    @Test fun equalReplacementAndCompetingCommitInvalidateOldPlans() = withPlayer { player ->
        val inv = player.inventory
        assertTrue(inv.add(Item(feathers, 10)))
        val stale = InventoryTransaction(player)
        assertTrue(stale.removeItem(Item(feathers, 5)))
        inv.replace(Item(feathers, 10), 0)
        assertFalse(stale.commit())
        val plans = List(2) {
            InventoryTransaction(player).also {
                assertTrue(it.removeItem(Item(feathers, 5)))
                assertTrue(it.addItem(Item(arrows, 5)))
            }
        }
        assertTrue(plans.first().commit())
        assertFalse(plans.last().commit())
        assertEquals(5, inv.getAmount(feathers))
        assertEquals(5, inv.getAmount(arrows))
    }
    @Test fun differentChargesCannotBeMergedOrConsumedAsOneStack() = withPlayer { player ->
        assertTrue(player.inventory.add(Item(feathers, 5, 99)))
        assertFalse(InventoryTransaction(player).removeItem(Item(feathers, 1, 100)))
        assertFalse(InventoryTransaction(player).addItem(Item(feathers, 1, 100)))
        assertEquals(99, player.inventory[0]!!.charge)
        assertEquals(5, player.inventory[0]!!.amount)
    }
    @Test fun sacredKnifeSurvivesFirstCutAndBreaksOnFinalCut() = withPlayer { player ->
        val inv = player.inventory
        assertTrue(inv.add(Item(knife, 1, 4), Item(Items.LOGS_1511, 2)))
        val original = inv[0]!!
        val first = InventoryTransaction(player)
        assertTrue(first.discharge(original, 2))
        assertTrue(first.removeItem(Item(Items.LOGS_1511)))
        assertTrue(first.addItem(Item(Items.SHORTBOW_U_50)))
        assertEquals(4, original.charge)
        assertTrue(first.commit())
        val next = requireNotNull(first.updatedTool)
        assertSame(next, inv[0])
        assertEquals(2, next.charge)
        assertFalse(InventoryTransaction(player).discharge(original, 2))
        val last = InventoryTransaction(player)
        assertTrue(last.discharge(next, 2))
        assertTrue(last.removeItem(Item(Items.LOGS_1511)))
        assertTrue(last.addItem(Item(Items.SHORTBOW_U_50)))
        assertTrue(last.commit())
        assertNull(last.updatedTool)
        assertEquals(0, inv.getAmount(knife))
        assertEquals(0, inv.getAmount(Items.LOGS_1511))
        assertEquals(2, inv.getAmount(Items.SHORTBOW_U_50))
    }
    @Test fun failedBatchAndRepeatedToolUseNeverSpendCharges() = withPlayer { player ->
        val inv = player.inventory
        assertTrue(inv.add(Item(knife, 1, 2), Item(knife, 1, 4)))
        val first = inv[0]!!
        val second = inv[1]!!
        for (cost in listOf(0, -1, 3)) {
            val changes = InventoryTransaction(player)
            assertFalse(changes.discharge(first, cost))
            assertFalse(changes.commit())
        }
        val repeated = InventoryTransaction(player)
        assertTrue(repeated.discharge(first, 2))
        assertFalse(repeated.discharge(second, 2))
        assertFalse(repeated.commit())
        val missing = InventoryTransaction(player)
        assertTrue(missing.discharge(second, 2))
        assertFalse(missing.removeItem(Item(Items.LOGS_1511)))
        assertFalse(missing.commit())
        assertSame(first, inv[0])
        assertSame(second, inv[1])
        assertEquals(2, first.charge)
        assertEquals(4, second.charge)
    }
    @Test fun invalidPublicationLeavesOriginalSlotsUntouched() {
        val inv = Container(2)
        assertTrue(inv.add(Item(feathers, 5)))
        val original = inv[0]
        assertThrows(IllegalArgumentException::class.java) {
            inv.publishSlots(arrayOfNulls<Item>(1))
        }
        assertSame(original, inv[0])
        assertNull(inv[1])
    }
    @Test fun listenerFailureKeepsCommittedResultAndRequestsFullRefresh() = withPlayer { player ->
        val inv = player.inventory
        assertTrue(inv.add(Item(feathers, 3)))
        val broken = observe(inv) { error("Simulated listener failure") }
        val observations = mutableListOf<Triple<Int, Int, Boolean>>()
        observe(inv) { event ->
            observations.add(Triple(inv.getAmount(feathers), inv.getAmount(arrows), event.isClear))
        }
        try {
            val changes = InventoryTransaction(player)
            assertTrue(changes.removeItem(Item(feathers, 3)))
            assertTrue(changes.addItem(Item(arrows, 3)))
            assertTrue(changes.commit())
            assertFalse(changes.commit())
            assertEquals(listOf(Triple(0, 3, false)), observations)
            assertTrue(inv.event.isClear)
        } finally {
            inv.listeners.remove(broken)
        }
        inv.update()
        assertEquals(listOf(Triple(0, 3, false), Triple(0, 3, true)), observations)
        assertFalse(inv.event.isClear)
    }
}
