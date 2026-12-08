package core

import TestUtils
import core.api.stopWalk
import core.api.queueScript
import core.game.component.Component
import core.game.interaction.MovementPulse
import core.game.interaction.QueueStrength
import core.game.interaction.QueuedScript
import core.game.interaction.QueuedUseWith
import core.game.node.entity.impl.PulseType
import core.game.node.entity.player.Player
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
    fun nonSoftStrengthsRespectEntityDelayAndReadyScriptsRunInQueueOrder() = withPlayer { player ->
        for (useWith in listOf(false, true)) {
            val executed = mutableListOf<QueueStrength>()
            val modal = Component(49)
            player.interfaceManager.opened = modal
            player.scripts.delay = GameWorld.ticks + 3
            enqueue(player, QueueStrength.WEAK, useWith = useWith) { executed.add(QueueStrength.WEAK); true }
            val observedModals = mutableListOf<Component?>()
            enqueue(player, QueueStrength.NORMAL, useWith = useWith) {
                observedModals.add(player.interfaceManager.opened)
                executed.add(QueueStrength.NORMAL)
                true
            }
            enqueue(player, QueueStrength.STRONG, useWith = useWith) {
                observedModals.add(player.interfaceManager.opened)
                executed.add(QueueStrength.STRONG)
                true
            }
            enqueue(player, QueueStrength.SOFT, useWith = useWith) {
                observedModals.add(player.interfaceManager.opened)
                executed.add(QueueStrength.SOFT)
                true
            }
            assertFalse(player.scripts.hasTypeInQueue(QueueStrength.WEAK))
            assertSame(modal, player.interfaceManager.opened)
            tick(player)
            assertEquals(listOf(QueueStrength.SOFT), executed)
            assertSame(modal, player.interfaceManager.opened)
            tick(player)
            assertSame(modal, player.interfaceManager.opened)
            tick(player)
            assertEquals(listOf(QueueStrength.SOFT, QueueStrength.NORMAL, QueueStrength.STRONG), executed)
            assertEquals(3, observedModals.size)
            assertSame(modal, observedModals[0])
            assertSame(modal, observedModals[1])
            assertNull(observedModals[2])
            assertNull(player.interfaceManager.opened)
        }
    }

    @Test
    fun weakNormalAndSoftRunWithModalForBothQueueTypes() = withPlayer { player ->
        for (useWith in listOf(false, true)) {
            val executed = mutableListOf<QueueStrength>()
            val modal = Component(49)
            player.interfaceManager.opened = modal
            for (strength in listOf(QueueStrength.NORMAL, QueueStrength.WEAK, QueueStrength.SOFT)) {
                enqueue(player, strength, useWith = useWith) { executed.add(strength); true }
            }
            tick(player)
            assertEquals(listOf(QueueStrength.NORMAL, QueueStrength.WEAK, QueueStrength.SOFT), executed)
            assertSame(modal, player.interfaceManager.opened)
            player.interfaceManager.opened = null
            tick(player)
            assertEquals(3, executed.size)
        }
    }

    @Test
    fun normalScriptsRespectDelaysAndKeepTheDialogueOpen() = withPlayer { player ->
        val dialogue = player.dialogueInterpreter.sendDialogue("Please continue.")
        val stages = mutableListOf<Int>()
        queueScript(player, 1, QueueStrength.NORMAL) { stage ->
            stages.add(stage)
            stage == 1
        }
        player.scripts.delay = GameWorld.ticks + 2
        tick(player)
        assertTrue(stages.isEmpty())
        tick(player)
        assertEquals(listOf(0), stages)
        tick(player)
        assertEquals(listOf(0, 1), stages)
        assertSame(dialogue, player.interfaceManager.chatbox)
        assertFalse(player.scripts.hasTypeInQueue(QueueStrength.NORMAL))
    }

    @Test
    fun normalScriptsRemainInterruptible() = withPlayer { player ->
        player.dialogueInterpreter.sendDialogue("Please continue.")
        queueScript(player, 1, QueueStrength.NORMAL) {
            fail<Boolean>("Interrupted script must not execute")
        }
        player.scripts.interruptQueuedActions()
        tick(player)
        assertFalse(player.scripts.hasTypeInQueue(QueueStrength.NORMAL))
    }

    @Test
    fun pendingStrongCancelsWeakImmediatelyWithoutClosingInterfacesEarly() = withPlayer { player ->
        val modal = Component(49)
        player.interfaceManager.opened = modal
        enqueue(player, QueueStrength.WEAK) { throw AssertionError("WEAK was not cancelled") }
        enqueue(player, QueueStrength.STRONG, delay = 3) { true }
        enqueue(player, QueueStrength.WEAK) { throw AssertionError("WEAK was accepted alongside STRONG") }
        assertFalse(player.scripts.hasTypeInQueue(QueueStrength.WEAK))
        tick(player)
        tick(player)
        assertSame(modal, player.interfaceManager.opened)
        tick(player)
        assertNull(player.interfaceManager.opened)
        enqueue(player, QueueStrength.WEAK) { true }
        assertTrue(player.scripts.hasTypeInQueue(QueueStrength.WEAK))
    }

    @Test
    fun actionCancellationPreservesStrongAndSoftForBothQueueTypes() = withPlayer { player ->
        for (useWith in listOf(false, true)) {
            enqueue(player, QueueStrength.WEAK, useWith = useWith) { true }
            enqueue(player, QueueStrength.NORMAL, useWith = useWith) { true }
            enqueue(player, QueueStrength.SOFT, useWith = useWith) { true }
            player.scripts.interruptAction()
            assertFalse(player.scripts.hasTypeInQueue(QueueStrength.WEAK))
            assertFalse(player.scripts.hasTypeInQueue(QueueStrength.NORMAL))
            assertTrue(player.scripts.hasTypeInQueue(QueueStrength.SOFT))
            enqueue(player, QueueStrength.STRONG, useWith = useWith) { true }
            enqueue(player, QueueStrength.NORMAL, useWith = useWith) { true }
            player.pulseManager.clear()
            assertFalse(player.scripts.hasTypeInQueue(QueueStrength.NORMAL))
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
        enqueue(player, QueueStrength.NORMAL) { executed.add("cancelled-normal"); true }
        enqueue(player, QueueStrength.SOFT) { executed.add("soft"); true }
        tick(player)
        assertEquals(listOf("first", "soft"), executed)
        tick(player)
        assertEquals(listOf("first", "soft", "strong"), executed)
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
