package core.game.world.update.flag

import core.api.logWithStack
import core.ServerConstants
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.world.repository.Repository
import core.net.packet.IoBuffer
import core.tools.Log
import kotlin.reflect.KType

/**
 * Entity types for update flags.
 */
enum class EFlagType {
    Player,
    NPC;

    companion object {
        /**
         * Returns [Player] if entity is player, otherwise [NPC].
         */
        @JvmStatic
        fun of(e: Entity): EFlagType = if (e is core.game.node.entity.player.Player) Player else NPC
    }
}

/** Resolve the current wire target, never a stale or recycled repository slot.
 * Protocol.readExtendedNpcInfo/readPlayerUpdateMask use 65535 as no target;
 * Static71.method6019 resolves NPC indices below 32768 and player indices above.
 */
internal fun faceEntityIndex(entity: Entity?): Int {
    if (entity == null || !entity.isActive) return -1
    val index = entity.index
    return when (entity) {
        is Player -> if (index in 1..minOf(2047, ServerConstants.MAX_PLAYERS) &&
            Repository.players.get(index) === entity) index or 0x8000 else -1
        is NPC -> if (index in 1..minOf(32766, ServerConstants.MAX_NPCS) &&
            Repository.npcs.get(index) === entity) index else -1
        else -> -1
    }
}

// The 578 client draws its minimum health bar width only for a nonzero ratio.
internal fun healthBarRatio(lifepoints: Int, maximum: Int): Int {
    if (lifepoints <= 0 || maximum <= 0) return 0
    return (lifepoints.coerceAtMost(maximum).toLong() * 255 / maximum).toInt().coerceAtLeast(1)
}

/**
 * Base provider for entity update flags.
 */
open class EFlagProvider(
    val revision: Int,
    val type: EFlagType,
    val presenceFlag: Int,
    val ordinal: Int,
    val flag: EntityFlag,
) {
    /**
     * Writes flag data to [buffer]. Override to implement serialization.
     */
    open fun writeTo(buffer: IoBuffer, context: Any?) {}

    /**
     * Writes flag data with entity context. Defaults to [writeTo].
     */
    open fun writeToDynamic(buffer: IoBuffer, context: Any?, e: Entity) {
        writeTo(buffer, context)
    }

    /**
     * Logs error on invalid [context] type passed to the flag.
     */
    fun logInvalidType(context: Any?, expected: KType) {
        logWithStack(
            this::class.java,
            Log.ERR,
            "Invalid context of type ${context?.let { it::class.java.simpleName } ?: "null"} " +
                    "passed to ${this::class.simpleName} flag which expects $expected."
        )
    }
}
