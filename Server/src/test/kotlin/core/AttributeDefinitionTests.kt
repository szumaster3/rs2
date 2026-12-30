package core

import core.cache.def.impl.ItemDefinition
import core.game.node.entity.impl.GameAttributes
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class AttributeDefinitionTests {
    @Test
    fun expirationMapRetainsEntriesAcrossGrowth() {
        val attributes = GameAttributes()
        for (i in 0 until 300) attributes.keyExpirations["key:$i"] = i.toLong()
        for (i in 0 until 300) assertEquals(i.toLong(), attributes.keyExpirations["key:$i"])
        attributes.keyExpirations.remove("key:0")
        assertFalse(attributes.keyExpirations.containsKey("key:0"))
    }

    @Test
    fun destroyActionReflectsMutableOptions() {
        val definition = ItemDefinition()
        definition.options = arrayOf(null, "Drop", "DiSsOlVe")
        assertTrue(definition.hasDestroyAction())
        definition.options[2] = "DESTROY"
        assertTrue(definition.hasDestroyAction())
        definition.options[2] = null
        assertFalse(definition.hasDestroyAction())
        definition.options = emptyArray()
        assertFalse(definition.hasDestroyAction())
    }
}
