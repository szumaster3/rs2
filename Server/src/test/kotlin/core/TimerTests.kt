package core

import TestUtils
import core.api.*
import core.game.dialogue.ItemDialogue
import core.game.event.EventHook
import core.game.event.SelfDeathEvent
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.system.timer.RSTimer
import core.game.system.timer.TimerFlag
import core.game.system.timer.impl.Disease
import core.game.system.timer.impl.Frozen
import core.game.system.timer.impl.FrozenImmunity
import core.game.system.timer.impl.Miasmic
import core.game.system.timer.impl.MiasmicImmunity
import core.game.system.timer.impl.Skulled
import core.game.system.timer.impl.Teleblock
import core.game.world.GameWorld
import core.game.system.timer.impl.SkillRestore
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import shared.consts.Items

class TimerTests {
    init {
        TestUtils.preTestSetup()
    }

    @Test fun removedTimersAreDiscardedBeforeActivationAndExecution() {
        TestUtils.getMockPlayer("timer-removal-batch").use { p ->
            val manager = core.game.system.timer.TimerManager(p)
            var runs = 0
            var removals = 0
            fun timer() = object : RSTimer(0, isSoft = true) {
                override fun run(entity: Entity): Boolean {
                    runs++
                    return true
                }
                override fun onRemoval(entity: Entity) {
                    removals++
                }
            }
            val active = timer()
            manager.registerTimer(active)
            manager.processTimers()
            val pending = timer()
            manager.registerTimer(pending)
            manager.removeTimer(active)
            manager.removeTimer(pending)
            manager.processTimers()
            manager.processTimers()
            Assertions.assertEquals(0, runs)
            Assertions.assertEquals(2, removals)
            Assertions.assertTrue(manager.activeTimers.isEmpty())
            Assertions.assertTrue(manager.newTimers.isEmpty())
            Assertions.assertTrue(manager.toRemoveTimers.isEmpty())
        }
    }

    @Test fun timerRegisteredDuringExecutionStartsOnFollowingCycle() {
        TestUtils.getMockPlayer("timer-registration-cycle").use { p ->
            val manager = core.game.system.timer.TimerManager(p)
            var runs = 0
            val child = object : RSTimer(0, isSoft = true) {
                override fun run(entity: Entity): Boolean {
                    runs++
                    return false
                }
            }
            manager.registerTimer(object : RSTimer(0, isSoft = true) {
                override fun run(entity: Entity): Boolean {
                    manager.registerTimer(child)
                    return false
                }
            })
            manager.processTimers()
            manager.processTimers()
            Assertions.assertEquals(0, runs)
            manager.processTimers()
            Assertions.assertEquals(1, runs)
            manager.processTimers()
            Assertions.assertEquals(1, runs)
        }
    }

    @Test fun combatTimersWaitForDialogueToClose() {
        val ticks = GameWorld.ticks
        try {
            TestUtils.getMockPlayer("dialogue-combat-timers").use { p ->
                Assertions.assertTrue(ItemDialogue.open(p, "Choose an item.") {})
                val chatbox = requireNotNull(p.interfaceManager.chatbox)
                Assertions.assertTrue(p.hasModalOpen())
                val timers = listOf(Frozen(), FrozenImmunity(), Miasmic(), MiasmicImmunity(), Skulled(), Teleblock())
                for (timer in timers) {
                    Assertions.assertFalse(timer.isSoft, timer.identifier)
                }
                val teleblock = Teleblock().apply { runInterval = 2 }
                val frozen = Frozen().apply { runInterval = 2 }
                p.timers.registerTimer(teleblock)
                p.timers.registerTimer(frozen)
                p.timers.processTimers()
                GameWorld.ticks++
                p.timers.processTimers()
                Assertions.assertSame(teleblock, p.timers.getTimer<Teleblock>())
                Assertions.assertSame(frozen, p.timers.getTimer<Frozen>())
                GameWorld.ticks++
                p.timers.processTimers()
                Assertions.assertSame(teleblock, p.timers.getTimer<Teleblock>())
                Assertions.assertSame(frozen, p.timers.getTimer<Frozen>())
                Assertions.assertSame(chatbox, p.interfaceManager.chatbox)
                closeDialogue(p)
                Assertions.assertFalse(p.hasModalOpen())
                GameWorld.ticks++
                p.timers.processTimers()
                Assertions.assertNull(p.timers.getTimer<Teleblock>())
                Assertions.assertNull(p.timers.getTimer<Frozen>())
            }
        } finally {
            GameWorld.ticks = ticks
        }
    }

    @Test fun softTimersRunWhileNormalTimersWaitForEntityDelay() {
        val ticks = GameWorld.ticks
        try {
            TestUtils.getMockPlayer("soft-timer-delay").use { p ->
                var normalRuns = 0
                var softRuns = 0
                p.timers.registerTimer(object : RSTimer(1) {
                    override fun run(entity: Entity): Boolean {
                        normalRuns++
                        return false
                    }
                })
                p.timers.registerTimer(object : RSTimer(1, isSoft = true) {
                    override fun run(entity: Entity): Boolean {
                        softRuns++
                        return false
                    }
                })
                p.timers.processTimers()
                p.scripts.delay = GameWorld.ticks + 2
                GameWorld.ticks++
                p.timers.processTimers()
                Assertions.assertEquals(0, normalRuns)
                Assertions.assertEquals(1, softRuns)
                GameWorld.ticks++
                p.timers.processTimers()
                Assertions.assertEquals(1, normalRuns)
                Assertions.assertEquals(1, softRuns)
            }
        } finally {
            GameWorld.ticks = ticks
        }
    }

    @Test fun timerChecksModalStateAgainAfterPreviousTimerOpensDialogue() {
        val ticks = GameWorld.ticks
        try {
            TestUtils.getMockPlayer("timer-modal-transition").use { p ->
                var normalRuns = 0
                var softRuns = 0
                p.timers.registerTimer(object : RSTimer(1, isSoft = true) {
                    override fun run(entity: Entity): Boolean {
                        Assertions.assertTrue(ItemDialogue.open(p, "Choose an item.") {})
                        return false
                    }
                })
                p.timers.registerTimer(object : RSTimer(1) {
                    override fun run(entity: Entity): Boolean {
                        normalRuns++
                        return false
                    }
                })
                p.timers.registerTimer(object : RSTimer(1, isSoft = true) {
                    override fun run(entity: Entity): Boolean {
                        softRuns++
                        return false
                    }
                })
                p.timers.processTimers()
                GameWorld.ticks++
                p.timers.processTimers()
                Assertions.assertTrue(p.hasModalOpen())
                Assertions.assertEquals(0, normalRuns)
                Assertions.assertEquals(1, softRuns)
                closeDialogue(p)
                GameWorld.ticks++
                p.timers.processTimers()
                Assertions.assertEquals(1, normalRuns)
            }
        } finally {
            GameWorld.ticks = ticks
        }
    }

    @Test fun diseaseTimerShouldRunWithoutBraceletPluginInitialization() {
        TestUtils.getMockPlayer("disease-no-bracelet").use { p ->
            val timer = Disease().apply { hitsLeft = 3 }
            registerTimer(p, timer)
            TestUtils.advanceTicks(35, false)
            Assertions.assertSame(timer, getTimer<Disease>(p))
            Assertions.assertEquals(2, timer.hitsLeft)
        }
    }

    @Test fun diseaseTimerShouldConsumeEquippedBraceletCharges() {
        TestUtils.getMockPlayer("disease-bracelet").use { p ->
            val bracelet = Item(Items.INOCULATION_BRACE_11088)
            setCharge(bracelet, 1000)
            p.equipment.replace(bracelet, EquipmentSlot.HANDS.ordinal)
            val timer = Disease().apply { hitsLeft = 3 }
            registerTimer(p, timer)
            TestUtils.advanceTicks(35, false)
            Assertions.assertSame(timer, getTimer<Disease>(p))
            Assertions.assertEquals(2, timer.hitsLeft)
            val equipped = p.equipment.get(EquipmentSlot.HANDS.ordinal)
            Assertions.assertNotNull(equipped)
            Assertions.assertTrue(getCharge(equipped!!) in 1..999)
        }
    }

    private fun killAndWaitForRespawn(player: Player) {
        var deathFinalized = false
        val hook = object : EventHook<SelfDeathEvent> {
            override fun process(entity: Entity, event: SelfDeathEvent) {
                deathFinalized = true
            }
        }
        player.hook(SelfDeathEvent::class.java, hook)
        try {
            impact(player, player.skills.lifepoints)
            repeat(50) {
                TestUtils.advanceTicks(1, false)
                if (deathFinalized) return
            }
            Assertions.fail<Unit>("Player death did not finalize")
        } finally {
            player.unhook(hook)
        }
    }

    @Test fun timerWithNoFlagsShouldNotBeClearedOnDeath() {
        TestUtils.getMockPlayer("noflagnoclear").use { p ->
            var incrementer = 0
            val timer =
                object : RSTimer(1, "death-test") {
                    override fun run(entity: Entity): Boolean {
                        incrementer++
                        return true
                    }
                }

            registerTimer(p, timer)
            killAndWaitForRespawn(p)
            Assertions.assertSame(timer, p.timers.getTimer(timer.identifier))
            closeInterface(p)

            val runsAtRespawn = incrementer
            TestUtils.advanceTicks(18, false)
            Assertions.assertEquals(18, incrementer - runsAtRespawn)
        }
    }

    @Test fun timerWithClearOnDeathFlagShouldClearOnDeath() {
        TestUtils.getMockPlayer("clearflagtimer").use { p ->
            var incrementer = 0
            val timer =
                object : RSTimer(1, "death-test", flags = arrayOf(TimerFlag.ClearOnDeath)) {
                    override fun run(entity: Entity): Boolean {
                        incrementer++
                        return true
                    }
                }

            registerTimer(p, timer)
            killAndWaitForRespawn(p)
            Assertions.assertNull(p.timers.getTimer(timer.identifier))
            closeInterface(p)

            val runsAtRespawn = incrementer
            TestUtils.advanceTicks(18, false)
            Assertions.assertEquals(runsAtRespawn, incrementer)
        }
    }

    @Test fun skillRestoreTimerShouldSlowlyRaiseLoweredStats() {
        TestUtils.getMockPlayer("statrestore-slowrestore").use { p ->
            val timer = SkillRestore()
            registerTimer(p, timer)
            p.skills.staticLevels[Skills.FARMING] = 20
            setTempLevel(p, Skills.FARMING, 10)

            TestUtils.advanceTicks(timer.restoreTicks[Skills.FARMING] + 3, false)
            Assertions.assertEquals(11, getDynLevel(p, Skills.FARMING))
        }
    }

    @Test fun skillRestoreTimerShouldSlowlyLowerBoostedStats() {
        TestUtils.getMockPlayer("statrestore-slowdrain").use { p ->
            val timer = SkillRestore()
            p.timers.registerTimer(timer)
            setTempLevel(p, Skills.FARMING, 6)

            TestUtils.advanceTicks(timer.restoreTicks[Skills.FARMING] + 3, false)
            Assertions.assertEquals(5, getDynLevel(p, Skills.FARMING))
        }
    }

    @Test fun skillRestoreTimerShouldRaiseLoweredHp() {
        TestUtils.getMockPlayer("statrestore-raiseloweredhp").use { p ->
            val timer = SkillRestore()
            registerTimer(p, timer)
            p.skills.lifepoints /= 2
            TestUtils.advanceTicks(600, false)
            Assertions.assertEquals(10, p.skills.lifepoints)
        }
    }

    @Test fun skillRestoreTimerShouldNeverLowerBoostedHp() {
        TestUtils.getMockPlayer("statrestore-neverlowerhp").use { p ->
            val timer = SkillRestore()
            registerTimer(p, timer)
            p.skills.lifepoints = 50

            TestUtils.advanceTicks(500, false)
            Assertions.assertEquals(50, p.skills.lifepoints)
        }
    }
}
