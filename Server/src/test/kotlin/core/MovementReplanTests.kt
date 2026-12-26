package core

import TestUtils
import core.ServerConstants
import core.game.interaction.MovementPulse
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.world.map.Location
import core.game.world.map.Point
import core.game.world.map.path.Path
import core.game.world.map.path.ClipMaskSupplier
import core.game.world.map.path.EntityCollision
import core.game.world.map.path.Pathfinder
import org.rsmod.game.pathfinder.flag.CollisionFlag
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.util.ArrayDeque

class MovementReplanTests {
    companion object {
        init {
            TestUtils.preTestSetup()
        }
    }

    private val start = Location.create(16260, 16260, 0)

    private fun mover(location: Location, flags: ClipMaskSupplier): NPC = NPC(0, location).apply {
        setSize(1)
        isActive = true
        behavior = object : NPCBehavior() {
            override fun getClippingSupplier(self: NPC): ClipMaskSupplier = flags
        }
    }

    private fun movement(mover: NPC, destination: Location): MovementPulse =
        object : MovementPulse(mover, destination, Pathfinder.SMART) {
            override fun pulse(): Boolean = true
        }

    @Test
    fun stationaryEntityKeepsItsRouteUntilTheFootprintChanges() {
        val flags = ClipMaskSupplier { _, _, _ -> 0 }
        val mover = mover(start, flags)
        val target = NPC(0, start.transform(6, 0, 0)).apply {
            setSize(1)
            isActive = true
        }
        val pulse = object : MovementPulse(mover, target, Pathfinder.SMART) {
            override fun pulse() = false
        }
        try {
            val queue = mover.walkingQueue
            pulse.updatePath()
            val first = queue.queue.first { it.direction != null }
            pulse.updatePath()
            assertSame(first, queue.queue.first { it.direction != null })
            target.setSize(2)
            pulse.updatePath()
            assertNotSame(first, queue.queue.first { it.direction != null })
            pulse.setDestination(start.transform(0, 3, 0))
            target.isActive = false
            assertFalse(pulse.hasInactiveNode())
            assertFalse(queue.hasSteps())
            pulse.updatePath()
            assertEquals(start.y + 3, queue.queue.last.y)
        } finally {
            pulse.stop()
            EntityCollision.unregister(target)
            EntityCollision.unregister(mover)
        }
    }

    @Test
    fun waypointsAndWalkingQueueExpandMixedSegmentsIdentically() {
        val mover = mover(start, ClipMaskSupplier { _, _, _ -> 0 })
        try {
            val queue = mover.walkingQueue
            queue.reset()
            queue.addPath(start.x + 3, start.y - 2, true)
            val steps = queue.queue.filter { it.direction != null }
            assertEquals(listOf(1 to -1, 1 to -1, 1 to 0), steps.map { it.diffX to it.diffY })
            assertTrue(steps.all { it.isRunDisabled })
            val turns = ArrayDeque<Point>()
            turns.add(Point(start.x + 3, start.y - 2))
            val path = Path.fromWaypoints(start.x, start.y, turns)
            assertEquals(steps.map { it.x to it.y }, path.points.map { it.x to it.y })
        } finally {
            EntityCollision.unregister(mover)
        }
    }

    @Test
    fun walkToPreservesQueuedRouteOnFailureAndChecksLiveFlags() {
        var closed = false
        val mover = mover(start, ClipMaskSupplier { _, _, _ -> if (closed) CollisionFlag.OBJECT else 0 })
        try {
            val queue = mover.walkingQueue
            assertTrue(core.api.walkTo(mover, start.transform(3, 0, 0)))
            val first = queue.queue.first { it.direction != null }
            assertNotNull(first.getStepValidation())
            closed = true
            assertFalse(core.api.walkTo(mover, start.transform(0, 3, 0)))
            assertSame(first, queue.queue.first { it.direction != null })
            queue.update()
            assertEquals(start, mover.location)
            assertFalse(queue.hasPath())
        } finally {
            EntityCollision.unregister(mover)
        }
    }

    @Test
    fun blockedEntityRouteUsesOneDetourThenStopsUntilTargetChanges() {
        var closed = false
        val flags = ClipMaskSupplier { _, _, _ -> if (closed) CollisionFlag.OBJECT else 0 }
        val mover = mover(start, flags)
        val blocker = NPC(0, start.transform(1, 0, 0)).apply {
            setSize(1)
            behavior = object : NPCBehavior() { override val fullBlock = true }
            isActive = true
            refreshCollision()
        }
        val pulse = movement(mover, start.transform(4, 0, 0))
        try {
            pulse.updatePath()
            val queue = mover.walkingQueue
            val first = queue.queue.first { it.direction != null }
            assertEquals(blocker.location.x, first.x)
            assertEquals(blocker.location.y, first.y)
            val original = requireNotNull(first.getStepValidation())
            queue.update()
            assertFalse(queue.hasPath())
            pulse.updatePath()
            val replacement = queue.queue.filter { it.direction != null }
            assertTrue(replacement.isNotEmpty())
            assertTrue(replacement.none { it.x == blocker.location.x && it.y == blocker.location.y })
            assertNotSame(original, replacement.first().getStepValidation())
            // A stale validation must not consume the replacement route's retry state.
            original.notifyBlocked(true)
            assertTrue(queue.hasPath())
            closed = true
            queue.update()
            assertFalse(queue.hasPath())
            closed = false
            pulse.updatePath()
            assertFalse(queue.hasPath())
            pulse.setDestination(start.transform(0, 4, 0))
            pulse.updatePath()
            assertTrue(queue.queue.any { it.direction != null })
        } finally {
            pulse.stop()
            EntityCollision.unregister(blocker)
            EntityCollision.unregister(mover)
        }
    }

    @Test
    fun failedReplacementRouteDoesNotKeepReplanning() {
        var closed = false
        val flags = ClipMaskSupplier { _, _, _ -> if (closed) CollisionFlag.OBJECT else 0 }
        val mover = mover(start, flags)
        val pulse = movement(mover, start.transform(4, 0, 0))
        try {
            pulse.updatePath()
            assertTrue(mover.walkingQueue.queue.any { it.direction != null })
            closed = true
            mover.walkingQueue.update()
            assertFalse(mover.walkingQueue.hasPath())
            pulse.updatePath()
            assertFalse(mover.walkingQueue.hasPath())
            closed = false
            repeat(3) {
                pulse.updatePath()
                assertFalse(mover.walkingQueue.hasPath())
            }
        } finally {
            pulse.stop()
            EntityCollision.unregister(mover)
        }
    }

    @Test
    fun blockedSecondRunningStepPreservesFirstStep() {
        val home = requireNotNull(ServerConstants.HOME_LOCATION)
        var blocked = false
        val flags = ClipMaskSupplier { _, x, y ->
            if (blocked && x == home.x + 2 && y == home.y) CollisionFlag.OBJECT else 0
        }
        val mover = mover(home, flags)
        try {
            val path = Pathfinder.find(mover, home.transform(4, 0, 0), false, Pathfinder.SMART, flags)
            assertTrue(path.isSuccessful)
            path.walkValidated(mover)
            mover.walkingQueue.isRunning = true
            blocked = true
            mover.walkingQueue.update()
            assertEquals(home.transform(1, 0, 0), mover.location)
            assertEquals(-1, mover.walkingQueue.runDir)
            assertFalse(mover.walkingQueue.hasPath())
        } finally {
            mover.clear()
        }
    }
}
