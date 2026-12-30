package core.game.world.update.flag

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import kotlin.reflect.full.primaryConstructor

class EntityFlagsTests {
    @Test
    fun indexedProvidersMatchRegisteredDefinitions() {
        val providers = (PlayerFlags::class.sealedSubclasses + NPCFlags::class.sealedSubclasses)
            .map { it.primaryConstructor!!.call() as EFlagProvider }
        for (type in EFlagType.values()) {
            for (flag in EntityFlag.values()) {
                val expected = providers.singleOrNull { it.type == type && it.flag == flag }
                val actual = EntityFlags.getFlagFor(type, flag)
                assertEquals(expected?.javaClass, actual?.javaClass)
                assertEquals(expected?.ordinal ?: -1, EntityFlags.getOrdinal(type, flag))
                assertEquals(expected?.presenceFlag ?: 0, EntityFlags.getPresenceFlag(type, flag))
                assertSame(actual, EntityFlags.getFlagFor(type, flag))
            }
        }
    }
}
