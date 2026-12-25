package core.game.world.map

import core.game.node.scenery.Scenery
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class SceneryAttributesTests {
    companion object {
        init { TestUtils.preTestSetup() }
    }

    @Test fun attributesAreLazyStableAndIndependent() {
        val first = Scenery(36782, Location.create(3200, 3200, 0), 0, 0)
        val second = Scenery(first)
        val field = Scenery::class.java.getDeclaredField("attributes").apply { isAccessible = true }
        assertNull(field.get(first))
        assertNull(field.get(second))
        val attributes = first.attributes
        assertSame(attributes, first.attributes)
        assertSame(attributes, field.get(first))
        attributes.setAttribute("/save:test1", 42)
        assertEquals(42, attributes.getAttribute("test1", -1))
        assertTrue(attributes.savedAttributes.contains("test1"))
        assertNull(field.get(second))
        assertNotSame(attributes, second.attributes)
        assertEquals(-1, second.attributes.getAttribute("test1", -1))
        attributes.removeAttribute("test1")
        assertEquals(-1, attributes.getAttribute("test1", -1))
        assertFalse(attributes.savedAttributes.contains("test1"))
    }
}
