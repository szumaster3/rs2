package core.net

import MockSession
import TestUtils
import content.global.plugin.iface.ge.StockMarket
import core.api.removeAllTabs
import core.api.removeTabs
import core.api.restoreTabs
import core.cache.def.impl.DataMap
import core.game.ge.ExchangeHistory
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.link.Gameframe
import core.game.node.entity.player.link.InterfaceManager
import core.game.node.item.Item
import core.net.packet.IoBuffer
import core.net.packet.PacketProcessor
import core.net.packet.`in`.Decoders578
import core.net.packet.`in`.Packet
import shared.consts.Components
import shared.consts.Items
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class InterfaceRegressionTests {
    @Test fun bankSideDragUsesPostSwapWidgetItemsAndPersistsAfterClose() {
        TestUtils.preTestSetup()
        TestUtils.getMockPlayer("banksidedrag").use { player ->
            val first = Items.BRONZE_SWORD_1277
            val second = Items.COINS_995
            val side = Components.BANK_V2_SIDE_763 shl 16
            player.inventory.clear()
            player.inventory.replace(Item(first), 0)
            player.inventory.replace(Item(second, 50), 1)
            player.bank.open()
            assertTrue(player.bank.isOpen)
            assertTrue(player.interfaceManager.getActiveProperties(side, 0).events and (1 shl 21) != 0)

            fun drag(source: Int, sourceItem: Int, target: Int, targetItem: Int) {
                val buffer = IoBuffer().putInt(side).putLEShortA(sourceItem).putShortA(source)
                    .putIntB(side).putLEShortA(targetItem).putLEShort(target)
                buffer.toByteBuffer().flip()
                val packet = Decoders578.IF_DRAG.decode(player, buffer) as Packet.NativeDrag
                assertEquals(sourceItem, packet.sourceItem)
                assertEquals(targetItem, packet.targetItem)
                PacketProcessor.enqueue(player, player.session, packet)
                PacketProcessor.processQueue()
            }

            // The cache hook swaps widget objects, not the underlying inventory slots.
            drag(0, first, 1, second) // Stale pre-swap widget IDs must be rejected.
            assertEquals(first, player.inventory.get(0)?.id)
            assertEquals(second, player.inventory.get(1)?.id)
            drag(0, second, 1, first)
            assertEquals(second, player.inventory.get(0)?.id)
            assertEquals(50, player.inventory.get(0)?.amount)
            assertEquals(first, player.inventory.get(1)?.id)

            drag(1, -1, 2, first) // The source widget is now empty.
            assertNull(player.inventory.get(1))
            assertEquals(first, player.inventory.get(2)?.id)

            val previous = player.details.session
            PacketProcessor.enqueue(player, previous, Packet.CloseIface(player))
            player.details.session = MockSession()
            PacketProcessor.processQueue()
            assertTrue(player.bank.isOpen)
            player.details.session = previous
            PacketProcessor.enqueue(player, player.session, Packet.CloseIface(player))
            PacketProcessor.processQueue()
            assertFalse(player.bank.isOpen)
            assertEquals(second, player.inventory.get(0)?.id)
            assertEquals(50, player.inventory.get(0)?.amount)
            assertNull(player.inventory.get(1))
            assertEquals(first, player.inventory.get(2)?.id)
        }
    }

    @Test
    fun collectionBoxUsesEnum1080InsteadOfArithmetic() {
        val children = listOf(18, 23, 28, 36, 44, 52)
        val definition = DataMap(1080).apply {
            children.forEachIndexed { index, child -> dataStore[index] = (109 shl 16) or child }
        }
        val layers = ExchangeHistory.readOfferLayers(definition, 109)
        children.forEachIndexed { index, child -> assertEquals(index, layers[child]) }
        assertEquals(children, layers.keys.toList())
        assertNull(layers[19])
    }

    @Test
    fun collectMenuMatchesNativeDynamicOptionOrder() {
        assertEquals(false, StockMarket.collectAsNote(true, 1, InterfaceOperation.OP1))
        assertEquals(true, StockMarket.collectAsNote(true, 1, InterfaceOperation.OP2))
        assertEquals(true, StockMarket.collectAsNote(true, 2, InterfaceOperation.OP1))
        assertEquals(false, StockMarket.collectAsNote(true, 2, InterfaceOperation.OP2))
        assertEquals(false, StockMarket.collectAsNote(false, 2, InterfaceOperation.OP1))
        assertNull(StockMarket.collectAsNote(false, 2, InterfaceOperation.OP2))
        assertNull(StockMarket.collectAsNote(true, 1, InterfaceOperation.OP3))
        assertNull(StockMarket.collectAsNote(true, 0, InterfaceOperation.OP1))
    }

    @Test
    fun gameframeTabsHaveNative578SlotsInBothModes() {
        assertEquals(listOf(0, 1, 2, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14),
            (0..13).map { InterfaceManager.protocolTabIndex(it) })
        for ((root, firstChild) in listOf(548 to 152, 746 to 33)) {
            assertEquals(firstChild + 3, Gameframe.tabChild(root, 3)) // Area Tasks
            assertEquals(firstChild + 8, Gameframe.tabChild(root, 8)) // Objectives
            assertEquals(firstChild + 15, Gameframe.tabChild(root, 15)) // Notes
            assertEquals(firstChild + 17, Gameframe.tabChild(root, 95)) // Follower Details
            assertEquals(firstChild + 18, Gameframe.tabChild(root, 99)) // Logout
        }
    }

    @Test
    fun tabApiPreservesLogoutByDefaultAndRestoresRemovedTabs() {
        TestUtils.preTestSetup()
        TestUtils.getMockPlayer("tabregression").use { player ->
            val manager = player.interfaceManager
            manager.openDefaultTabs()
            removeAllTabs(player)
            for (slot in 0 until manager.tabs.lastIndex) {
                assertTrue(manager.isTabRemoved(slot))
                assertNull(manager.tabs[slot])
            }
            assertFalse(manager.isTabRemoved(14))
            assertEquals(182, manager.tabs[14]?.id)
            restoreTabs(player)
            assertTrue(manager.tabs.indices.none { manager.isTabRemoved(it) })
            assertTrue(manager.tabs.all { it != null })
            assertEquals(891, manager.tabs[7]?.id)

            removeTabs(player, 2)
            assertTrue(manager.isTabRemoved(2))
            assertTrue(manager.isTabRemoved(7))
            assertFalse(manager.isTabRemoved(3))
            restoreTabs(player)
            removeAllTabs(player, true)
            assertTrue(manager.tabs.indices.all { manager.isTabRemoved(it) })
            restoreTabs(player)
            assertTrue(manager.tabs.indices.none { manager.isTabRemoved(it) })
            assertEquals(182, manager.tabs[14]?.id)
        }
    }
}
