import content.data.GameAttributes
import content.global.plugins.iface.MainGameInterface
import content.region.other.tutorial_island.dialogue.QuestGuideDialogue
import core.api.setAttribute
import core.game.component.Component
import core.game.node.entity.player.Player
import core.net.packet.ClientProt
import core.net.packet.PacketProcessor
import core.net.packet.`in`.Packet
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import shared.consts.Components

class TutorialInterfaceRegressionTests {
    companion object {
        init {
            TestUtils.preTestSetup()
        }
    }

    private fun tutorial(player: Player, stage: Int) {
        setAttribute(player, GameAttributes.TUTORIAL_COMPLETE, false)
        setAttribute(player, GameAttributes.TUTORIAL_STAGE, stage)
    }

    @Test fun protectedInstructionsReleaseOldDialogueWithoutClosingChatbox() {
        TestUtils.getMockPlayer("tut-instruction").use { player ->
            tutorial(player, 28)
            val manager = player.interfaceManager
            val interpreter = player.dialogueInterpreter
            for (id in listOf(Components.TUTORIAL_TEXT_372, Components.TUTORIAL_TEXT2_421, Components.MESSAGE1_210 + 3)) {
                interpreter.setDialogue(QuestGuideDialogue(player))
                manager.openChatbox(id)
                val instruction = requireNotNull(manager.chatbox)
                Component.setUnclosable(player, instruction)
                assertNull(interpreter.dialogue)
                assertTrue(player.getAttribute("close_c_", false))
                assertFalse(manager.hasMovementInterruptibleChatbox())
                assertFalse(player.hasModalOpen())
                assertTrue(manager.interruptChatbox())
                manager.closeChatbox()
                assertSame(instruction, manager.chatbox)
            }
        }
    }

    @Test fun closingMainInterfacePreservesCurrentTutorialInstruction() {
        TestUtils.getMockPlayer("tut-close-main").use { player ->
            tutorial(player, 13)
            val manager = player.interfaceManager
            manager.openChatbox(Components.TUTORIAL_TEXT_372)
            val instruction = requireNotNull(manager.chatbox)
            Component.setUnclosable(player, instruction)
            assertNotNull(manager.openComponent(Components.TUTORIAL3_CAMERACONTROLS_897))
            assertTrue(manager.close())
            assertSame(instruction, manager.chatbox)
            assertEquals(13, player.getAttribute(GameAttributes.TUTORIAL_STAGE, -1))
        }
    }

    @Test fun activeDialogueRespectsCloseVeto() {
        TestUtils.getMockPlayer("tut-close-veto").use { player ->
            val manager = player.interfaceManager
            val interpreter = player.dialogueInterpreter
            val dialogue = QuestGuideDialogue(player)
            interpreter.setDialogue(dialogue)
            manager.openChatbox(Components.NPCCHAT1_241)
            val chatbox = requireNotNull(manager.chatbox)
            chatbox.setUncloseEvent { _, _ -> false }
            interpreter.addAction { _, _ -> }
            assertFalse(interpreter.close())
            assertSame(dialogue, interpreter.dialogue)
            assertSame(chatbox, manager.chatbox)
            assertEquals(1, interpreter.actions.size)
            chatbox.setUncloseEvent { _, _ -> true }
            assertTrue(interpreter.close())
            assertNull(interpreter.dialogue)
            assertFalse(manager.hasChatbox())
        }
    }

    @Test fun reportAbuseIsRejectedBeforeDialogueInterruption() {
        TestUtils.getMockPlayer("tut-report").use { player ->
            tutorial(player, 11)
            val manager = player.interfaceManager
            val interpreter = player.dialogueInterpreter
            val dialogue = QuestGuideDialogue(player)
            interpreter.setDialogue(dialogue)
            manager.openChatbox(Components.NPCCHAT1_241)
            val chatbox = manager.chatbox
            MainGameInterface().openReport(player)
            PacketProcessor.enqueue(player, player.session,
                Packet.IfAction(player, ClientProt.IF_BUTTON1, 0, Components.FILTERBUTTONS_751, 28, -1))
            PacketProcessor.processQueue()
            assertNull(manager.opened)
            assertSame(dialogue, interpreter.dialogue)
            assertSame(chatbox, manager.chatbox)
            assertTrue(interpreter.close())
            setAttribute(player, GameAttributes.TUTORIAL_COMPLETE, true)
            MainGameInterface().openReport(player)
            assertEquals(Components.SNAPSHOT_MAIN_V2_594, manager.opened?.id)
            assertFalse(manager.isWalkable)
            assertTrue(manager.close())
        }
    }
}
