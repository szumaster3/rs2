package core

import TestUtils
import core.api.hasLineOfSight
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.map.path.ClipMaskSupplier
import core.game.world.map.path.EntityCollision
import core.game.world.map.path.Path
import core.game.world.map.path.Pathfinder
import core.game.world.map.path.bfs.LineValidator
import core.game.world.map.path.bfs.flag.CollisionFlag
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class EntityCollisionTests {
    companion object {
        init {
            TestUtils.preTestSetup()
        }
    }

    // Synthetic coordinates outside the ordinary game area; no spawned NPC or cache location is required.
    private val start = Location.create(16260, 16260, 0)
    private val clearFlags = ClipMaskSupplier { _, _, _ -> 0 }

    private fun npc(location: Location, size: Int = 1, full: Boolean = false, los: Boolean = full): NPC =
        NPC(0, location).apply {
            setSize(size)
            behavior = object : NPCBehavior() {
                override val fullBlock = full
                override val blockLineOfSight = los
            }
            isActive = true
            refreshCollision()
        }

    @Test
    fun blockingOptionsAreOptIn() {
        assertFalse(NPCBehavior().fullBlock)
        assertFalse(NPCBehavior().blockLineOfSight)
        val full = object : NPCBehavior() { override val fullBlock = true }
        assertTrue(full.blockLineOfSight)
    }

    @Test
    fun fullBlockingNpcUsesLiveFootprintAndAllowsLeavingAnOverlap() {
        val mover = npc(start)
        val blocker = npc(start.transform(1, 0, 0), size = 2, full = true)
        try {
            assertTrue(EntityCollision.blocksMovement(mover, 0, start.x, start.y, start.x + 1, start.y))
            assertTrue(EntityCollision.blocksMovement(mover, 0, start.x, start.y + 1, start.x + 1, start.y + 1))
            assertFalse(EntityCollision.blocksMovement(mover, 1, start.x, start.y, start.x + 1, start.y))
            assertFalse(EntityCollision.blocksMovement(mover, 0, start.x + 1, start.y, start.x, start.y))
            blocker.location = start.transform(8, 0, 0)
            assertFalse(EntityCollision.blocksMovement(mover, 0, start.x, start.y, start.x + 1, start.y))
        } finally {
            EntityCollision.unregister(blocker)
            EntityCollision.unregister(mover)
        }
    }

    @Test
    fun removingOneNpcDoesNotClearAnotherBlockingNpc() {
        val mover = npc(start)
        val first = npc(start.transform(1, 0, 0), full = true)
        val second = npc(start.transform(1, 0, 0), full = true)
        try {
            EntityCollision.unregister(first)
            assertTrue(EntityCollision.blocksMovement(mover, 0, start.x, start.y, start.x + 1, start.y))
            second.setAttribute("state:death", true)
            assertFalse(EntityCollision.blocksMovement(mover, 0, start.x, start.y, start.x + 1, start.y))
            second.removeAttribute("state:death")
            assertTrue(EntityCollision.blocksMovement(mover, 0, start.x, start.y, start.x + 1, start.y))
            second.behavior = NPCBehavior()
            second.refreshCollision()
            assertFalse(EntityCollision.blocksMovement(mover, 0, start.x, start.y, start.x + 1, start.y))
        } finally {
            EntityCollision.unregister(first)
            EntityCollision.unregister(second)
            EntityCollision.unregister(mover)
        }
    }

    @Test
    fun validatedQueueStopsAtNewObstructionButScriptedQueueHasNoValidation() {
        val mover = npc(start)
        val dest = start.transform(3, 0, 0)
        var blocked = false
        val flags = ClipMaskSupplier { _, x, y ->
            if (blocked && x == start.x + 1 && y == start.y) CollisionFlag.OBJECT else 0
        }
        try {
            val path: Path = Pathfinder.SMART.find(start, 1, dest, 0, 0, 0, 0, 0, false, flags)
            assertTrue(path.isSuccessful)
            path.walk(mover)
            assertTrue(mover.walkingQueue.queue.filter { it.direction != null }.all { it.getStepValidation() == null })
            path.walkValidated(mover)
            val steps = mover.walkingQueue.queue.filter { it.direction != null }
            assertEquals(3, steps.size)
            assertTrue(steps.all { it.getStepValidation() === path.getStepValidation() })
            blocked = true
            mover.walkingQueue.update()
            assertEquals(start, mover.location)
            assertFalse(mover.walkingQueue.hasPath())
        } finally {
            EntityCollision.unregister(mover)
        }
    }

    @Test
    fun entityBlockersAreIgnoredByBfsButCheckedWhenWalking() {
        val mover = npc(start)
        val blocker = npc(start.transform(1, 0, 0), full = true)
        try {
            val dest = start.transform(3, 0, 0)
            val path: Path = Pathfinder.SMART.find(start, 1, dest, 0, 0, 0, 0, 0, false, clearFlags)
            assertTrue(path.isSuccessful)
            assertTrue(path.points.any { it.x == blocker.location.x && it.y == blocker.location.y })
            path.walkValidated(mover)
            mover.walkingQueue.update()
            assertEquals(start, mover.location)
            assertFalse(mover.walkingQueue.hasPath())
        } finally {
            EntityCollision.unregister(blocker)
            EntityCollision.unregister(mover)
        }
    }

    @Test
    fun lineOfSightIgnoresIntendedTargetButNotIntermediateNpc() {
        val blocker = npc(start.transform(2, 0, 0), los = true)
        val mover = npc(start)
        val dest = start.transform(4, 0, 0)
        val target = npc(dest)
        val walking = RegionManager.getFlags(start.regionId, false)
        val projectiles = RegionManager.getFlags(start.regionId, true)
        val indices = (start.x..dest.x).map { (it and 63) * 64 + (start.y and 63) }
        val savedWalking = indices.map { walking[it] }
        val savedProjectiles = indices.map { projectiles[it] }
        try {
            indices.forEach { walking[it] = 0; projectiles[it] = 0 }
            assertFalse(LineValidator.hasLineOfSight(start.x, start.y, 0, dest.x, dest.y))
            assertFalse(hasLineOfSight(mover, target))
            assertTrue(hasLineOfSight(mover, blocker))
            assertTrue(LineValidator.hasLineOfSight(start.x, start.y, 0, blocker.location.x, blocker.location.y, target = blocker))
            assertTrue(Pathfinder.PROJECTILE.find(start, 1, dest, 0, 0, 0, 0, 0, false, clearFlags).isSuccessful)
            assertFalse(EntityCollision.blocksMovement(mover, 0, start.x + 1, start.y, start.x + 2, start.y))
            EntityCollision.unregister(blocker)
            assertTrue(LineValidator.hasLineOfSight(start.x, start.y, 0, dest.x, dest.y))
            assertTrue(hasLineOfSight(mover, target))
            walking[indices[2]] = CollisionFlag.OBJECT_PROJECTILE_BLOCKER
            assertFalse(LineValidator.hasLineOfSight(start.x, start.y, 0, dest.x, dest.y))
        } finally {
            indices.forEachIndexed { i, index ->
                walking[index] = savedWalking[i]
                projectiles[index] = savedProjectiles[i]
            }
            EntityCollision.unregister(blocker)
            EntityCollision.unregister(mover)
            EntityCollision.unregister(target)
        }
    }
}
