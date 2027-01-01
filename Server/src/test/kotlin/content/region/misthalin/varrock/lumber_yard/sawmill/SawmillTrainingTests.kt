package content.region.misthalin.varrock.lumber_yard.sawmill

import TestUtils
import content.data.GameAttributes
import core.api.addItem
import core.api.amountInInventory
import core.api.getAttribute
import core.api.getVarbit
import core.api.setAttribute
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.world.GameWorld
import core.game.world.map.Location
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import shared.consts.Items

class SawmillTrainingTests {
    private val workbench = Location(3320, 3491, 0)

    init {
        TestUtils.preTestSetup()
    }

    @Test
    fun offersAreStableAndFitTheWagon() = withPlayer { player, job ->
        for (large in listOf(false, true)) {
            repeat(32) {
                val offer = job.offer(large)
                assertEquals(offer, job.offer(large))
                assertEquals(offer[BoardType.SHORT.ordinal], offer[BoardType.LONG.ordinal])
                assertTrue(offer[BoardType.GROOVE.ordinal] - offer[BoardType.TOOTH.ordinal] in setOf(5, 10, 15))
                assertTrue(offer[BoardType.DIAGONAL.ordinal] in 10..65)
                for (type in BoardType.values()) {
                    val target = offer[type.ordinal]
                    val capacity = if (type == BoardType.DIAGONAL) 127 else 63
                    assertTrue(target in 5..capacity && target % 5 == 0)
                }
                val offerKey = if (large) "large:0" else "quick:0"
                setAttribute(player, GameAttributes.SAWMILL_STATE_PREFIX + offerKey, 0)
            }
        }
    }

    @Test
    fun wagonTransfersClampToCapacityAndIgnoreInvalidAmounts() = withPlayer { player, job ->
        val short = BoardType.SHORT
        job.accept(false)
        setAttribute(player, GameAttributes.SAWMILL_STATE_PREFIX + "cart:${short.ordinal}", 62)
        assertTrue(addItem(player, short.item, 5))

        job.transfer(short, Int.MAX_VALUE, true)
        assertEquals(4, amountInInventory(player, short.item))
        assertEquals(63, getVarbit(player, short.progressBit))
        job.transfer(short, 1, true)
        job.transfer(short, 0, false)
        job.transfer(short, -1, false)
        assertEquals(4, amountInInventory(player, short.item))
        assertEquals(63, getVarbit(player, short.progressBit))

        job.transfer(short, Int.MAX_VALUE, false)
        assertEquals(player.inventory.capacity(), amountInInventory(player, short.item))
        assertEquals(63 - (player.inventory.capacity() - 4), getVarbit(player, short.progressBit))
    }

    @Test
    fun cutOverflowWithNoRoomLeavesTheOriginalPlankAndCountsIntact() = withPlayer { player, job ->
        job.accept(false)
        for (type in listOf(BoardType.SHORT, BoardType.LONG)) {
            setAttribute(player, GameAttributes.SAWMILL_STATE_PREFIX + "cart:${type.ordinal}", 63)
        }
        assertTrue(addItem(player, SawmillJob.PLANK))
        assertTrue(addItem(player, SawmillJob.LOG, player.inventory.capacity() - 1))

        assertFalse(job.storeCut(listOf(BoardType.SHORT, BoardType.LONG)))
        assertEquals(1, amountInInventory(player, SawmillJob.PLANK))
        assertEquals(0, amountInInventory(player, BoardType.SHORT.item))
        assertEquals(0, amountInInventory(player, BoardType.LONG.item))
        assertEquals(63, getAttribute(player, GameAttributes.SAWMILL_STATE_PREFIX + "cart:0", 0))
        assertEquals(63, getAttribute(player, GameAttributes.SAWMILL_STATE_PREFIX + "cart:1", 0))
    }

    @Test
    fun deliveryRequiresAllTargetsAndClearsTheWholeWagonOnce() = withPlayer { player, job ->
        setAttribute(player, GameAttributes.SAWMILL_TRAINING_GUIDE, true)
        job.tray = 125
        val offer = job.offer(false)
        job.accept(false)
        assertFalse(job.hasCompletedJob)
        assertFalse(job.deliver())
        for (type in BoardType.values()) {
            setAttribute(player, GameAttributes.SAWMILL_STATE_PREFIX + "cart:${type.ordinal}", offer[type.ordinal] + 1)
        }

        assertTrue(job.deliver())
        assertTrue(job.hasCompletedJob)
        assertFalse(job.active)
        assertFalse(job.deliver())
        assertTrue(getAttribute(player, GameAttributes.SAWMILL_TRAINING_GUIDE, false))
        assertEquals(125, job.tray)
        for (type in BoardType.values()) {
            assertEquals(0, getAttribute(player, GameAttributes.SAWMILL_STATE_PREFIX + "cart:${type.ordinal}", -1))
        }
        job.accept(true)
        assertTrue(job.hasCompletedJob)
    }

    @Test
    fun crossingInternalBordersKeepsWoodAndLeavingKeepsJobProgress() = withPlayer { player, job ->
        val area = SawmillTrainingArea()
        area.areaEnter(player)
        job.accept(false)
        job.tray = 125
        setAttribute(player, GameAttributes.SAWMILL_STATE_PREFIX + "cart:0", 5)
        assertTrue(addItem(player, SawmillJob.LOG))
        assertTrue(addItem(player, SawmillJob.PLANK))
        assertTrue(addItem(player, BoardType.SHORT.item))
        val overlay = requireNotNull(player.interfaceManager.overlay)

        player.location = Location(3314, 3492, 0)
        area.areaLeave(player, false)
        area.areaEnter(player)
        assertSame(overlay, player.interfaceManager.overlay)
        for (item in listOf(SawmillJob.LOG, SawmillJob.PLANK, BoardType.SHORT.item)) {
            assertEquals(1, amountInInventory(player, item))
        }

        player.location = Location(3311, 3491, 0)
        area.areaLeave(player, false)
        assertTrue(player.interfaceManager.overlay?.id != SawmillJob.OVERLAY)
        for (item in listOf(SawmillJob.LOG, SawmillJob.PLANK, BoardType.SHORT.item)) {
            assertEquals(0, amountInInventory(player, item))
        }
        assertTrue(job.active)
        assertEquals(125, job.tray)
        assertEquals(5, getAttribute(player, GameAttributes.SAWMILL_STATE_PREFIX + "cart:0", 0))
    }

    @Test
    fun relogRestoresJobTrayWagonAndDialogueFlags() {
        TestUtils.getMockPlayer("sawmill-relog").use { player ->
            player.location = workbench.transform(0, 1, 0)
            val job = SawmillJob(player)
            val offer = job.offer(false)
            job.accept(false)
            job.tray = 125
            setAttribute(player, GameAttributes.SAWMILL_STATE_PREFIX + "cart:0", 5)
            setAttribute(player, GameAttributes.SAWMILL_STATE_PREFIX + "completed", 1)
            setAttribute(player, GameAttributes.SAWMILL_TRAINING_GUIDE, true)

            player.relog()

            val restored = SawmillJob(player)
            assertTrue(restored.active)
            assertTrue(restored.hasCompletedJob)
            assertEquals(125, restored.tray)
            assertEquals(offer, restored.offer(false))
            assertEquals(5, getAttribute(player, GameAttributes.SAWMILL_STATE_PREFIX + "cart:0", 0))
            assertTrue(getAttribute(player, GameAttributes.SAWMILL_TRAINING_GUIDE, false))
        }
    }

    @Test
    fun cutCommitsOnTickEightAndAWeakInterruptionCancelsThePendingBatch() = withPlayer { player, job ->
        job.accept(false)
        assertTrue(addItem(player, Items.SAW_8794))
        assertTrue(addItem(player, SawmillJob.PLANK, 2))
        SawmillCut.STRAIGHT.start(player, workbench, 2)

        advanceQueue(player, 4)
        assertEquals(2, amountInInventory(player, SawmillJob.PLANK))
        advanceQueue(player, 1)
        assertEquals(12361, player.animator.animation?.id)
        advanceQueue(player, 2)
        assertEquals(2, amountInInventory(player, SawmillJob.PLANK))
        advanceQueue(player, 1)
        assertEquals(1, amountInInventory(player, SawmillJob.PLANK))
        assertTrue(player.scripts.hasTypeInQueue(QueueStrength.WEAK))

        player.scripts.interruptQueuedActions()
        advanceQueue(player, 3)
        assertFalse(player.scripts.hasTypeInQueue(QueueStrength.WEAK))
        assertEquals(1, amountInInventory(player, SawmillJob.PLANK))
    }

    private fun withPlayer(test: (Player, SawmillJob) -> Unit) {
        val ticks = GameWorld.ticks
        try {
            TestUtils.getMockPlayer("sawmill-test").use { player ->
                player.location = workbench.transform(0, 1, 0)
                player.inventory.clear()
                test(player, SawmillJob(player))
            }
        } finally {
            GameWorld.ticks = ticks
        }
    }

    private fun advanceQueue(player: Player, ticks: Int) {
        repeat(ticks) {
            GameWorld.ticks++
            while (!player.scripts.processQueue()) {
                // Drain all scripts ready on this tick.
            }
        }
    }
}
