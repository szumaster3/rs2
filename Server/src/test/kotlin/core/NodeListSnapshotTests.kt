package core

import TestUtils
import core.game.node.entity.npc.NPC
import core.game.world.repository.NodeList
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class NodeListSnapshotTests {
    init {
        TestUtils.preTestSetup()
    }

    @Test
    fun snapshotPreservesIndexOrderAndMembershipAfterChanges() {
        val nodes = NodeList<NPC>(4)
        val first = NPC(1)
        val second = NPC(1)
        val third = NPC(1)
        val replacement = NPC(1)
        assertTrue(nodes.add(first))
        assertTrue(nodes.add(second))
        assertTrue(nodes.add(third))
        assertTrue(nodes.remove(2))
        val snapshot = nodes.snapshot()
        assertEquals(nodes.toList(), snapshot)
        assertSame(first, snapshot[0])
        assertSame(third, snapshot[1])
        assertTrue(nodes.add(replacement))
        assertTrue(nodes.remove(1))
        assertEquals(2, snapshot.size)
        assertSame(first, snapshot[0])
        assertSame(third, snapshot[1])
        assertSame(replacement, nodes.snapshot()[0])
        nodes.clear()
        assertTrue(nodes.snapshot().isEmpty())
        assertEquals(2, snapshot.size)
    }
}
