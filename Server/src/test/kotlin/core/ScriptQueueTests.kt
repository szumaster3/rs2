package core

import TestUtils
import core.api.stopWalk
import core.api.queueScript
import core.game.component.Component
import core.game.dialogue.ItemDialogue
import core.game.interaction.MovementPulse
import core.game.interaction.QueueStrength
import core.game.interaction.QueuedScript
import core.game.interaction.QueuedUseWith
import core.game.node.entity.impl.PulseType
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.item.Item
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.RegionManager
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class ScriptQueueTests {
    init {
        TestUtils.preTestSetup()
    }

    private fun withPlayer(test: (Player) -> Unit) {
        val ticks = GameWorld.ticks
        try {
            TestUtils.getMockPlayer("script-queue").use { player ->
                test(player)
            }
        } finally {
            GameWorld.ticks = ticks
        }
    }

    private fun enqueue(player: Player, strength: QueueStrength, delay: Int = 1,
                        useWith: Boolean = false, callback: (Int) -> Boolean) {
        val script = if (useWith) {
            QueuedUseWith({ _, _, _, state -> callback(state) }, strength, false, Item(1511), Item(590))
        } else QueuedScript(callback, strength, false)
        script.nextExecution = GameWorld.ticks + delay
        player.scripts.addToQueue(script, strength)
    }

    private fun tick(player: Player) {
        GameWorld.ticks++
        while (!player.scripts.processQueue()) { /* drain ready scripts */ }
    }

    @Test
    fun softClosesModalDuringDelayAndOtherScriptsResumeInOrder() = withPlayer { player ->
        for (useWith in listOf(false, true)) {
            val executed = mutableListOf<QueueStrength>()
            player.interfaceManager.open(Component(49))
            assertTrue(player.hasModalOpen())
            player.scripts.delay = GameWorld.ticks + 3
            for (strength in listOf(QueueStrength.NORMAL, QueueStrength.STRONG, QueueStrength.SOFT)) {
                enqueue(player, strength, useWith = useWith) {
                    assertFalse(player.hasModalOpen())
                    executed.add(strength)
                    true
                }
            }
            tick(player)
            assertEquals(listOf(QueueStrength.SOFT), executed)
            tick(player)
            assertEquals(listOf(QueueStrength.SOFT), executed)
            tick(player)
            assertEquals(listOf(QueueStrength.SOFT, QueueStrength.NORMAL, QueueStrength.STRONG), executed)
        }
    }

    @Test
    fun normalSurvivesInterruptionAndWaitsForModalToClose() = withPlayer { player ->
        for (useWith in listOf(false, true)) {
            var calls = 0
            player.interfaceManager.open(Component(49))
            assertTrue(player.hasModalOpen())
            enqueue(player, QueueStrength.NORMAL, useWith = useWith) {
                calls++
                true
            }
            player.scripts.interruptQueuedActions()
            tick(player)
            assertEquals(0, calls)
            assertTrue(player.scripts.hasTypeInQueue(QueueStrength.NORMAL))
            player.interfaceManager.close()
            tick(player)
            assertEquals(1, calls)
            assertFalse(player.scripts.hasTypeInQueue(QueueStrength.NORMAL))
        }
    }

    @Test
    fun walkableMessageKeepsWeakAndNormalScriptsRunnable() = withPlayer { player ->
        val executed = mutableSetOf<QueueStrength>()
        for (strength in listOf(QueueStrength.WEAK, QueueStrength.NORMAL)) {
            enqueue(player, strength) { executed.add(strength) }
        }
        val message = requireNotNull(player.dialogueInterpreter.sendDialogue("Please continue."))
        assertFalse(player.hasModalOpen())
        tick(player)
        assertEquals(setOf(QueueStrength.WEAK, QueueStrength.NORMAL), executed)
        assertSame(message, player.interfaceManager.chatbox)
    }

    @Test
    fun normalWaitsForDialogueAndDelaySetByEarlierScript() = withPlayer { player ->
        val executed = mutableListOf<String>()
        assertTrue(ItemDialogue.open(player, "Choose an item.") {})
        assertTrue(player.hasModalOpen())
        queueScript(player, 1, QueueStrength.NORMAL) {
            executed.add("first")
            player.scripts.delay = GameWorld.ticks + 2
            true
        }
        queueScript(player, 1, QueueStrength.NORMAL) {
            executed.add("second")
            true
        }
        tick(player)
        assertTrue(executed.isEmpty())
        player.dialogueInterpreter.close()
        player.interfaceManager.closeChatbox()
        tick(player)
        assertEquals(listOf("first"), executed)
        tick(player)
        assertEquals(listOf("first"), executed)
        tick(player)
        assertEquals(listOf("first", "second"), executed)
    }

    @Test
    fun pendingStrongClosesModalBeforeNormalAndCancelsWeakInEitherOrder() = withPlayer { player ->
        val executed = mutableListOf<String>()
        player.interfaceManager.open(Component(49))
        assertTrue(player.hasModalOpen())
        enqueue(player, QueueStrength.NORMAL) {
            assertFalse(player.hasModalOpen())
            executed.add("normal")
            true
        }
        enqueue(player, QueueStrength.WEAK) { throw AssertionError("Weak script survived") }
        enqueue(player, QueueStrength.STRONG, delay = 3) {
            executed.add("strong")
            true
        }
        enqueue(player, QueueStrength.WEAK) { throw AssertionError("Weak script admitted") }
        assertFalse(player.scripts.hasTypeInQueue(QueueStrength.WEAK))
        tick(player)
        assertEquals(listOf("normal"), executed)
        tick(player)
        assertEquals(listOf("normal"), executed)
        tick(player)
        assertEquals(listOf("normal", "strong"), executed)
    }

    @Test
    fun weakSkillingTaskLosesPendingRewardWhenStrongIsQueued() = withPlayer { player ->
        var rewards = 0
        val stops = mutableListOf<Boolean>()
        val task = object : SkillingTask<Item>(
            player, cycleTicks = 3, strength = QueueStrength.WEAK, persist = true, processDelay = 2,
        ) {
            override fun process(): Boolean {
                rewards++
                return false
            }

            override fun onStop(cancelled: Boolean) {
                stops.add(cancelled)
            }
        }
        task.start()
        tick(player)
        assertTrue(player.scripts.hasTypeInQueue(QueueStrength.WEAK))
        enqueue(player, QueueStrength.STRONG, delay = 4) { true }
        assertEquals(listOf(true), stops)
        repeat(4) { tick(player) }
        assertEquals(0, rewards)
        assertEquals(listOf(true), stops)
    }

    @Test
    fun normalSkillingTaskResumesAfterModalAndFinishesOnce() = withPlayer { player ->
        var rewards = 0
        val stops = mutableListOf<Boolean>()
        val task = object : SkillingTask<Item>(player, cycleTicks = 3, processDelay = 2) {
            override fun process(): Boolean {
                rewards++
                return true
            }

            override fun onStop(cancelled: Boolean) {
                stops.add(cancelled)
            }
        }
        task.start()
        tick(player)
        player.interfaceManager.open(Component(49))
        assertTrue(player.hasModalOpen())
        player.scripts.interruptQueuedActions()
        repeat(3) { tick(player) }
        assertEquals(0, rewards)
        assertTrue(stops.isEmpty())
        player.interfaceManager.close()
        repeat(2) { tick(player) }
        assertEquals(1, rewards)
        assertEquals(listOf(false), stops)
    }

    @Test
    fun openingModalInterruptsWeakButRetainsNormal() = withPlayer { player ->
        enqueue(player, QueueStrength.WEAK) { throw AssertionError("Weak script survived opening a modal") }
        enqueue(player, QueueStrength.NORMAL) { true }
        player.interfaceManager.open(Component(49))
        assertTrue(player.hasModalOpen())
        assertFalse(player.scripts.hasTypeInQueue(QueueStrength.WEAK))
        tick(player)
        assertTrue(player.scripts.hasTypeInQueue(QueueStrength.NORMAL))
        player.interfaceManager.close()
        tick(player)
        assertFalse(player.scripts.hasTypeInQueue(QueueStrength.NORMAL))
    }

    @Test
    fun actionCancellationPreservesNormalStrongAndSoftForBothQueueTypes() = withPlayer { player ->
        for (useWith in listOf(false, true)) {
            enqueue(player, QueueStrength.WEAK, useWith = useWith) { true }
            enqueue(player, QueueStrength.NORMAL, useWith = useWith) { true }
            enqueue(player, QueueStrength.SOFT, useWith = useWith) { true }
            player.scripts.interruptAction()
            assertFalse(player.scripts.hasTypeInQueue(QueueStrength.WEAK))
            assertTrue(player.scripts.hasTypeInQueue(QueueStrength.NORMAL))
            assertTrue(player.scripts.hasTypeInQueue(QueueStrength.SOFT))
            enqueue(player, QueueStrength.STRONG, useWith = useWith) { true }
            enqueue(player, QueueStrength.NORMAL, useWith = useWith) { true }
            player.pulseManager.clear()
            assertTrue(player.scripts.hasTypeInQueue(QueueStrength.NORMAL))
            assertTrue(player.scripts.hasTypeInQueue(QueueStrength.STRONG))
            assertTrue(player.scripts.hasTypeInQueue(QueueStrength.SOFT))
            tick(player)
            assertFalse(player.scripts.hasTypeInQueue(QueueStrength.STRONG))
            assertFalse(player.scripts.hasTypeInQueue(QueueStrength.SOFT))
        }
    }

    @Test
    fun callbacksCanCancelAndEnqueueWithoutSkippingSurvivorsOrExecutingNewScriptsEarly() = withPlayer { player ->
        val executed = mutableListOf<String>()
        enqueue(player, QueueStrength.NORMAL) {
            executed.add("first")
            enqueue(player, QueueStrength.STRONG, delay = 0) { executed.add("strong"); true }
            player.scripts.interruptQueuedActions()
            true
        }
        enqueue(player, QueueStrength.WEAK) { executed.add("cancelled-weak"); true }
        enqueue(player, QueueStrength.NORMAL) { executed.add("normal"); true }
        enqueue(player, QueueStrength.SOFT) { executed.add("soft"); true }
        tick(player)
        assertEquals(listOf("first", "normal", "soft"), executed)
        tick(player)
        assertEquals(listOf("first", "normal", "soft", "strong"), executed)
    }

    @Test
    fun customPulsesAndScriptContinuationsDoNotCancelQueuedActions() = withPlayer { player ->
        var calls = 0
        val pulse = object : Pulse(1, player) {
            override fun pulse() = true
        }
        enqueue(player, QueueStrength.NORMAL) { state ->
            calls++
            if (state == 0) {
                player.pulseManager.run(pulse)
                player.scripts.reset()
                assertNotNull(player.scripts.getActiveScript())
                false
            } else true
        }
        player.pulseManager.run(object : Pulse(1, player) {
            override fun pulse() = true
        }, PulseType.CUSTOM_1)
        assertTrue(player.scripts.hasTypeInQueue(QueueStrength.NORMAL))
        tick(player)
        assertTrue(player.scripts.hasTypeInQueue(QueueStrength.NORMAL))
        tick(player)
        assertEquals(2, calls)
    }

    @Test
    fun walkingAndRunningContinuationDoesNotCancelNewScripts() = withPlayer { player ->
        for (running in listOf(false, true)) {
            RegionManager.move(player)
            assertTrue(player.viewport.region?.isActive == true)
            var updates = 0
            val target = player.location.transform(8, 0, 0)
            val pulse = object : MovementPulse(player, target, running) {
                override fun pulse() = true
                override fun updatePath() { updates++ }
            }
            player.pulseManager.run(pulse)
            enqueue(player, QueueStrength.WEAK) { true }
            enqueue(player, QueueStrength.NORMAL) { true }
            pulse.update()
            assertEquals(1, updates)
            assertTrue(player.scripts.hasTypeInQueue(QueueStrength.WEAK))
            assertTrue(player.scripts.hasTypeInQueue(QueueStrength.NORMAL))
            stopWalk(player)
            assertFalse(pulse.isRunning)
            assertFalse(player.walkingQueue.hasSteps())
            assertTrue(player.scripts.hasTypeInQueue(QueueStrength.NORMAL))
            assertTrue(pulse.update())
            assertEquals(1, updates)
            player.scripts.interruptAction()
        }
    }
}
