package core.game.world.update.flag

import core.ServerConstants
import kotlin.reflect.KClass
import kotlin.reflect.full.primaryConstructor

/**
 * Handles registration and lookup of [EFlagProvider] instances by revision, entity type, and flag.
 */
object EntityFlags {
    /**
     * Revision-specific flag provider tables.
     */
    private val flagCount = EntityFlag.values().size
    private val flagProviders = HashMap<Int, Array<EFlagProvider?>>()
    private val initialRevision = ServerConstants.REVISION
    private val initialProviders = arrayOfNulls<EFlagProvider>(EFlagType.values().size * flagCount)

    init {
        registerFlagProviders(PlayerFlags::class)
        registerFlagProviders(NPCFlags::class)
    }

    /**
     * Registers all [EFlagProvider] subclasses from the given sealed class.
     */
    private fun registerFlagProviders(parent: KClass<*>) {
        val clazzes = parent.sealedSubclasses
        for (clazz in clazzes) {
            val p = clazz.primaryConstructor?.call() as? EFlagProvider ?: continue
            val providers = if (p.revision == initialRevision) initialProviders
                else flagProviders.getOrPut(p.revision) { arrayOfNulls(initialProviders.size) }
            providers[getIndex(p.type, p.flag)] = p
        }
    }

    /**
     * Gets the flag provider for the given entity [type] and [flag] (active revision).
     */
    fun getFlagFor(type: EFlagType, flag: EntityFlag): EFlagProvider? {
        val revision = ServerConstants.REVISION
        val providers = if (revision == initialRevision) initialProviders else flagProviders[revision]
        return providers?.get(getIndex(type, flag))
    }

    /**
     * Gets the ordinal of the flag, or -1 if missing.
     */
    @JvmStatic
    fun getOrdinal(type: EFlagType, flag: EntityFlag): Int = getFlagFor(type, flag)?.ordinal ?: -1

    /**
     * Gets the presence flag bitmask, or 0 if missing.
     */
    @JvmStatic
    fun getPresenceFlag(type: EFlagType, flag: EntityFlag): Int = getFlagFor(type, flag)?.presenceFlag ?: 0

    /**
     * Builds an index within a revision-specific provider table.
     */
    private fun getIndex(type: EFlagType, flag: EntityFlag): Int =
        type.ordinal * flagCount + flag.ordinal
}
