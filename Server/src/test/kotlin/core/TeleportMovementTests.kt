package core

import TestUtils
import content.data.GameAttributes
import content.global.activity.mogre.SkippyDialogueFile
import core.ServerConstants
import core.api.setAttribute
import core.game.component.Component
import core.game.event.DialogueCloseEvent
import core.game.event.EventHook
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.world.GameWorld
import shared.consts.Components
import shared.consts.NPCs
import core.game.interaction.MovementPulse
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.TeleportManager.TeleportType
import core.game.world.map.Location
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class TeleportMovementTests {
    init {
        TestUtils.preTestSetup()
    }

    private fun startRunning(player: Player): MovementPulse {
        player.location = requireNotNull(ServerConstants.HOME_LOCATION)
        val target = player.location.transform(8, 0, 0)
        val movement = object : MovementPulse(player, target, true) {
            override fun pulse(): Boolean = true
        }
        player.pulseManager.run(movement)
        player.walkingQueue.reset(true)
        player.walkingQueue.addPath(target.x, target.y)
        assertTrue(movement.isRunning)
        assertTrue(player.walkingQueue.hasSteps())
        return movement
    }

    @Test
    fun acceptedTeleportStopsPreviousMovementWithoutCancellingTeleportQueue() {
        for ((type, strength) in listOf(
            TeleportType.NORMAL to QueueStrength.NORMAL,
            TeleportType.HOME to QueueStrength.WEAK,
        )) {
            TestUtils.getMockPlayer("teleport-${type.name.lowercase()}").use { player ->
                val movement = startRunning(player)
                assertTrue(player.teleporter.send(Location.create(3213, 3424, 0), type))
                assertFalse(movement.isRunning)
                assertFalse(player.walkingQueue.hasSteps())
                assertTrue(player.scripts.hasTypeInQueue(strength))
                movement.update()
                assertFalse(player.walkingQueue.hasSteps())
                assertTrue(player.scripts.hasTypeInQueue(strength))
            }
        }
    }

    private fun advanceMovementTick(player: Player) {
        GameWorld.ticks++
        player.scripts.preMovement()
        player.walkingQueue.update()
        player.reset()
    }

    @Test
    fun normalTeleportFinishesWithAChatboxOpenedDuringTheAnimation() {
        val ticks = GameWorld.ticks
        try {
            TestUtils.getMockPlayer("teleport-dialogue").use { player ->
                val destination = Location.create(3213, 3424, 0)
                assertNotEquals(destination, player.location)
                assertTrue(player.teleporter.send(destination, TeleportType.NORMAL))
                repeat(3) { advanceMovementTick(player) }
                assertNotEquals(destination, player.location)
                val chatbox = requireNotNull(player.dialogueInterpreter.sendDialogue("A message during teleportation."))
                assertEquals(Components.MESSAGE1_210, chatbox.id)
                assertTrue(chatbox.definition?.isWalkable == true)
                assertFalse(player.hasModalOpen())
                advanceMovementTick(player)
                assertEquals(destination, player.location)
                advanceMovementTick(player)
                assertSame(chatbox, player.interfaceManager.chatbox)
                assertFalse(player.scripts.hasTypeInQueue(QueueStrength.NORMAL))
            }
        } finally {
            GameWorld.ticks = ticks
        }
    }

    @Test
    fun rejectedTeleportDoesNotStopPreviousMovement() {
        TestUtils.getMockPlayer("teleport-blocked").use { player ->
            val movement = startRunning(player)
            player.locks.lockTeleport(5)
            assertFalse(player.teleporter.send(Location.create(3213, 3424, 0), TeleportType.NORMAL))
            assertTrue(movement.isRunning)
            assertTrue(player.walkingQueue.hasSteps())
            assertFalse(player.scripts.hasTypeInQueue(QueueStrength.NORMAL))
        }
    }
}
