package content.familiar

import TestUtils
import content.global.plugins.iface.tab.SummoningTabInterface
import core.api.getVarbit
import core.api.setVarbit
import core.game.component.Component
import core.game.interaction.InterfaceListeners
import core.game.interaction.InterfaceOperation
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class SummoningOrbTests {
    @Test
    fun leftClickOptionsOnlyPersistOnConfirmation() {
        TestUtils.preTestSetup()
        SummoningTabInterface().defineInterfaceListeners()
        TestUtils.getMockPlayer("summoningorb").use { player ->
            val orb = Component(747)
            val manager = player.interfaceManager
            setVarbit(player, 6454, 3, true)
            assertTrue(InterfaceListeners.runNative(player, orb, InterfaceOperation.OP10, 7, -1, -1))
            val options = requireNotNull(manager.singleTab)
            assertEquals(880, options.id)
            assertEquals(3, getVarbit(player, 6455))

            for (choice in 0..6) {
                for (button in (7 + choice * 2)..(8 + choice * 2)) {
                    assertTrue(InterfaceListeners.runNative(player, options, InterfaceOperation.OP1, button, -1, -1))
                    assertEquals(choice, getVarbit(player, 6455))
                    assertEquals(3, getVarbit(player, 6454))
                }
            }
            assertFalse(InterfaceListeners.runNative(player, options, InterfaceOperation.OP10, 21, -1, -1))
            assertFalse(InterfaceListeners.runNative(player, options, InterfaceOperation.OP1, 21, 0, -1))
            assertTrue(InterfaceListeners.runNative(player, options, InterfaceOperation.OP1, 21, -1, -1))
            assertEquals(6, getVarbit(player, 6454))
            assertEquals(true, player.saveVarp[1493])
            assertNotEquals(true, player.saveVarp[1494])
            assertNull(manager.singleTab)

            assertTrue(InterfaceListeners.runNative(player, orb, InterfaceOperation.OP10, 7, -1, -1))
            val reopened = requireNotNull(manager.singleTab)
            assertEquals(6, getVarbit(player, 6455))
            assertTrue(InterfaceListeners.runNative(player, reopened, InterfaceOperation.OP1, 7, -1, -1))
            manager.closeSingleTab()
            assertEquals(6, getVarbit(player, 6454))
            assertTrue(InterfaceListeners.runNative(player, orb, InterfaceOperation.OP10, 7, -1, -1))
            assertEquals(6, getVarbit(player, 6455))
            manager.closeSingleTab()
        }
    }
}
