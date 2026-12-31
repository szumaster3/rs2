package core

import TestUtils
import core.game.dialogue.DialogueFile
import core.game.interaction.Interaction
import core.game.node.entity.npc.NPC
import core.game.world.GameWorld
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class NpcDeathInteractionTests {
    init {
        TestUtils.preTestSetup()
    }

    @Test
    fun replacedOptionCannotRunOnTheNewTarget() {
        TestUtils.getMockPlayer("npc-replace").use { player ->
            var calls = 0
            val old = Interaction({ _, _, _ -> calls++; true }, 1, false)
            val current = Interaction({ _, _, _ -> calls++; true }, 1, false)
            old.nextExecution = GameWorld.ticks - 1
            current.nextExecution = GameWorld.ticks - 1
            player.scripts.setInteractionScript(NPC(1, player.location), old)
            player.scripts.setInteractionScript(NPC(1, player.location), current)
            player.scripts.processInteractScript(old)
            assertEquals(0, calls)
            player.scripts.processInteractScript(current)
            assertEquals(1, calls)
        }
    }

    @Test
    fun queuedOptionCannotFollowNpcIntoItsNextLife() {
        TestUtils.getMockPlayer("npc-option").use { player ->
            val npc = NPC(1, player.location)
            npc.skills.lifepoints = 1
            var calls = 0
            val option = Interaction({ _, _, _ -> calls++; true }, 1, false)
            option.nextExecution = GameWorld.ticks - 1
            player.scripts.setInteractionScript(npc, option)
            npc.skills.hit(1)
            npc.skills.lifepoints = 1
            player.scripts.processInteractScript(option)
            assertEquals(0, calls)
            player.scripts.setInteractionScript(npc, option)
            player.scripts.processInteractScript(option)
            assertEquals(1, calls)
        }
    }

    @Test
    fun lethalHitClosesConversationAndRejectsAnotherOpen() {
        TestUtils.getMockPlayer("npc-chat").use { player ->
            val npc = NPC(1, player.location)
            npc.skills.lifepoints = 1
            var calls = 0
            val file = object : DialogueFile() {
                override fun handle(componentID: Int, buttonID: Int) { calls++ }
            }
            val interpreter = player.dialogueInterpreter
            interpreter.open(file, npc)
            assertEquals(1, calls)
            npc.skills.hit(1)
            assertNull(interpreter.dialogue)
            interpreter.open(file, npc)
            assertEquals(1, calls)
            interpreter.open(file)
            assertEquals(2, calls)
        }
    }
}
