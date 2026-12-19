package core.net

import TestUtils
import core.api.ContainerListener
import core.game.container.Container
import core.game.container.ContainerEvent
import core.game.container.ContainerType
import core.game.container.SortType
import core.game.node.item.Item
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import shared.consts.Items
import java.nio.ByteBuffer

class ContainerMigrationTests {
    companion object {
        init {
            TestUtils.preTestSetup()
        }
    }

    @Test fun preservesSlotsStacksAndDeltaNotifications() {
        val container = Container(5)
        val sword = Items.BRONZE_SWORD_1277
        val coins = Items.COINS_995
        val updates = mutableListOf<IntArray>()
        container.register(object : ContainerListener {
            override fun update(container: Container?, event: ContainerEvent?) {
                updates.add(requireNotNull(event).slots)
            }
            override fun refresh(container: Container?) = Unit
        })
        assertTrue(container.add(Item(sword, 2), false, 3))
        assertTrue(container.add(Item(coins, 50), false))
        container.update()
        assertArrayEquals(intArrayOf(0, 1, 3), updates.single())
        assertEquals(sword, container[3]?.id)
        assertTrue(container.add(Item(coins, 20)))
        assertEquals(70, container[1]?.amount)
        assertTrue(container.remove(Item(sword), 3, true))
        assertNull(container[3])
        assertArrayEquals(intArrayOf(3), updates.last())
        assertEquals(1, container.getAmount(sword))
        assertEquals(3, container.freeSlots())
    }
}
