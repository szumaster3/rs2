import content.data.GameAttributes
import content.region.misthalin.barbarian_village.dialogue.GuardDialogue
import core.game.component.Component
import core.game.interaction.InterfaceListeners
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.InterfaceContext
import core.net.packet.out.PacketContext.MoveInterfaceContext
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import shared.consts.Components

class ModalInterfaceRegressionTests {
    companion object {
        init {
            TestUtils.preTestSetup()
        }
    }

    @Test fun modalTracksPacketReplacementAndMoveAcrossGameframes() {
        TestUtils.getMockPlayer("modal-move").use { player ->
            val manager = player.interfaceManager
            val fixed = Components.TOPLEVEL_548
            val large = Components.TOPLEVEL_FULLSCREEN_746
            manager.openWindowsPane(Component(fixed))
            assertFalse(player.hasModalOpen())
            val modal = InterfaceContext(player, fixed, 16, 11, false)
            PacketRepository.send(Encoders578.IF_OPENSUB, modal)
            assertTrue(player.hasModalOpen())
            manager.openWindowsPane(Component(large))
            assertTrue(player.hasModalOpen())
            PacketRepository.send(Encoders578.IF_MOVESUB,
                MoveInterfaceContext(player, (fixed shl 16) or 16, (large shl 16) or 8))
            PacketRepository.send(Encoders578.IF_CLOSESUB, modal)
            assertTrue(player.hasModalOpen())
            PacketRepository.send(Encoders578.IF_OPENSUB, InterfaceContext(player, large, 8, 94, true))
            assertFalse(player.hasModalOpen())
            val replacement = InterfaceContext(player, large, 8, 11, false)
            PacketRepository.send(Encoders578.IF_OPENSUB, replacement)
            assertTrue(player.hasModalOpen())
            PacketRepository.send(Encoders578.IF_CLOSESUB, replacement)
            assertFalse(player.hasModalOpen())
        }
    }

    @Test fun modalLifecycleRespectsVetoAndRunsCallbacksOnce() {
        TestUtils.getMockPlayer("modal-life").use { player ->
            val manager = player.interfaceManager
            val id = Components.SNAPSHOT_MAIN_V2_594
            val previous = InterfaceListeners.getOpenListener(id)
            var opened = 0
            var initialized = 0
            var closed = 0
            try {
                InterfaceListeners.addOpenListener(id) { p, component ->
                    assertSame(component, p.interfaceManager.opened)
                    opened++
                    true
                }
                val modal = Component(id)
                modal.afterOpen = { initialized++ }
                modal.afterClose = { closed++ }
                val root = manager.windowPaneId
                assertSame(modal, manager.openModalPane(modal))
                assertTrue(manager.isModalPaneOpen)
                assertFalse(manager.isWalkable)
                assertEquals(1, opened)
                assertEquals(1, initialized)
                assertTrue(manager.acceptsModalInput(id))
                assertFalse(manager.acceptsModalInput(Components.INVENTORY_149))
                modal.setUncloseEvent { _, _ -> false }
                assertFalse(manager.close(modal))
                assertFalse(manager.closeModal())
                assertSame(modal, manager.opened)
                assertEquals(0, closed)
                modal.setUncloseEvent { _, _ -> true }
                assertTrue(manager.close(modal))
                assertNull(manager.opened)
                assertFalse(manager.isModalPaneOpen)
                assertEquals(root, manager.windowPaneId)
                assertTrue(manager.close())
                assertEquals(1, closed)
            } finally {
                if (previous == null) InterfaceListeners.openListeners.remove(id.toString())
                else InterfaceListeners.addOpenListener(id, previous)
            }
        }
    }

    @Test fun clientCloseDropsUnownedTypeZeroAttachmentsAndTheirChildren() {
        TestUtils.getMockPlayer("modal-attachments").use { player ->
            val manager = player.interfaceManager
            val modal = requireNotNull(manager.openModalPane(Component(Components.SNAPSHOT_MAIN_V2_594)))
            val root = manager.windowPaneId
            manager.addSubInterface(root, manager.defaultChildId, 11, false)
            manager.addSubInterface(11, 0, 94, true)
            manager.setActiveProperties(11 shl 16, 55, 55, 2, false)
            manager.setActiveProperties(94 shl 16, 55, 55, 2, false)
            assertEquals(2, manager.getActiveProperties(94 shl 16, 55).events)
            assertTrue(manager.closeModal())
            assertNull(manager.opened)
            assertEquals(0, manager.getActiveProperties(11 shl 16, 55).events)
            assertEquals(0, manager.getActiveProperties(94 shl 16, 55).events)
            assertNull(modal.afterClose)
        }
    }

    @Test fun closeDoesNotDiscardReplacementAttachment() {
        TestUtils.getMockPlayer("modal-replacement").use { player ->
            val manager = player.interfaceManager
            val modal = requireNotNull(manager.openModalPane(Component(Components.SNAPSHOT_MAIN_V2_594)))
            val root = manager.windowPaneId
            val child = manager.defaultChildId
            manager.addSubInterface(root, child, 11, false)
            modal.afterClose = {
                manager.addSubInterface(root, child, 11, false)
                manager.setActiveProperties(11 shl 16, 55, 55, 4, false)
            }
            assertTrue(manager.closeModal())
            assertEquals(4, manager.getActiveProperties(11 shl 16, 55).events)
        }
    }

    @Test fun protectedTutorialInstructionSurvivesClientModalClose() {
        TestUtils.getMockPlayer("modal-tutorial").use { player ->
            player.setAttribute(GameAttributes.TUTORIAL_COMPLETE, false)
            player.setAttribute(GameAttributes.TUTORIAL_STAGE, 13)
            val manager = player.interfaceManager
            manager.openChatbox(Components.TUTORIAL_TEXT_372)
            val instruction = requireNotNull(manager.chatbox)
            Component.setUnclosable(player, instruction)
            assertFalse(player.hasModalOpen())
            assertNotNull(manager.openModalPane(Component(Components.SNAPSHOT_MAIN_V2_594)))
            assertTrue(player.hasModalOpen())
            assertTrue(manager.closeModal())
            assertFalse(player.hasModalOpen())
            assertSame(instruction, manager.chatbox)
            assertTrue(player.getAttribute("close_c_", false))
            assertEquals(13, player.getAttribute(GameAttributes.TUTORIAL_STAGE, -1))
        }
    }

    @Test fun guardResumesDialogueAfterManualReportClose() {
        TestUtils.getMockPlayer("modal-guard").use { player ->
            val manager = player.interfaceManager
            val dialogue = GuardDialogue(player)
            player.dialogueInterpreter.setDialogue(dialogue)
            dialogue.stage = 15
            assertTrue(dialogue.handle(Components.NPCCHAT1_241, 0))
            assertSame(dialogue, player.dialogueInterpreter.dialogue)
            assertEquals(16, dialogue.stage)
            assertTrue(manager.isModalPaneOpen)
            assertTrue(manager.closeModal())
            assertSame(dialogue, player.dialogueInterpreter.dialogue)
            assertEquals(17, dialogue.stage)
            assertTrue(manager.hasChatbox())
        }
    }
}
