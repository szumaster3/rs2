package core.game.world.update

import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.world.update.flag.context.*
import core.game.world.update.flag.*
import core.net.packet.IoBuffer
import core.api.logWithStack
import core.tools.Log

class UpdateMasks(val owner: Entity) {
    private val type = EFlagType.of(owner)
    @Volatile private var updating = false
    private var presenceFlags = 0
    private var syncedPresenceFlags = 0
    private val elements = arrayOfNulls<MaskElement>(SIZE)
    private val syncedElements = arrayOfNulls<MaskElement>(SIZE)
    private data class MaskElement(val encoder: EFlagProvider, val context: Any?)

    @JvmOverloads
    fun register(flag: EntityFlag, context: Any?, sync: Boolean = false): Boolean {
        val provider = EntityFlags.getFlagFor(type, flag)
        if (provider == null) {
            logWithStack(this::class.java, Log.ERR, "Tried to use flag ${flag.name} which is not available for ${type.name} in this revision.")
            return false
        }
        if (updating) return false
        if (flag == EntityFlag.ForceMove) {
            if (owner !is Player || context !is ForceMoveCtx || sync || elements[provider.ordinal] != null) return false
        }
        val previous = elements[provider.ordinal]?.context
        val element = if (flag == EntityFlag.AnimSeq && previous is AnimationSequenceUpdate && context is AnimationSequenceUpdate) {
            if (previous.entries.size + context.entries.size > 255) return false
            MaskElement(provider, AnimationSequenceUpdate(previous.entries + context.entries))
        } else MaskElement(provider, context)
        if (sync || flag == EntityFlag.MovementType || flag == EntityFlag.Appearance) {
            syncedElements[provider.ordinal] = element
            syncedPresenceFlags = syncedPresenceFlags or provider.presenceFlag
        }
        elements[provider.ordinal] = element
        presenceFlags = presenceFlags or provider.presenceFlag
        return true
    }

    /**
     * Unregisters a synced update mask.
     * @param ordinal The mask ordinal.
     * @return `True` if the mask got removed.
     */
    fun unregisterSynced(ordinal: Int): Boolean {
        val element = syncedElements.getOrNull(ordinal) ?: return false
        syncedPresenceFlags = syncedPresenceFlags and element.encoder.presenceFlag.inv()
        syncedElements[ordinal] = null
        return true
    }

    fun write(buffer: IoBuffer, traversal: Int? = null, sync: Boolean = false) {
        var mask = presenceFlags
        if (sync) {
            mask = mask or syncedPresenceFlags
            if (owner is Player) mask = mask or 0x21
        }
        if (traversal != null) mask = mask or 0x4000
        if (mask >= 0x100) {
            mask = mask or if (owner is Player) 0x2 else 0x40
            buffer.p1(mask).p1(mask shr 8)
        } else {
            buffer.p1(mask)
        }
        for (i in elements.indices) {
            val element = elements[i] ?: if (sync) syncedElements[i] else null
            if (element != null) {
                element.encoder.writeToDynamic(buffer, element.context, owner)
            } else if (sync && owner is Player) {
                when (i) {
                    0 -> movementType.writeTo(buffer, 1)
                    3 -> appearance.writeTo(buffer, owner)
                }
            }
        }
        if (traversal != null) buffer.p1sub(traversal)
    }

    fun prepare() {
        val entity = owner
        if (entity is Player) {
            val queue = entity.walkingQueue
            val movement = when {
                queue.runDir != -1 -> 2
                queue.walkDir != -1 -> 1
                else -> null
            }
            if (movement != null && syncedElements[0]?.context != movement) {
                register(EntityFlag.MovementType, movement)
            }
            val face = EntityFlags.getOrdinal(type, EntityFlag.FaceLocation)
            if (entity.properties.isTeleporting ||
                elements[EntityFlags.getOrdinal(type, EntityFlag.ForceMove)] != null) {
                unregisterSynced(face)
                elements[face] = null
                presenceFlags = presenceFlags and EntityFlags.getPresenceFlag(type, EntityFlag.FaceLocation).inv()
            } else if (movement != null && elements[face] == null) {
                // Movement supersedes old facing, but the client can defer a new angle.
                unregisterSynced(face)
            }
        }
        val impacts = entity.impactHandler.impactQueue
        for (i in 0..1) {
            val impact = impacts.poll() ?: break
            val flag = if (i == 0) EntityFlag.PrimaryHit else EntityFlag.SecondaryHit
            register(flag, HitMark(impact.amount, impact.type.ordinal, entity))
        }
        updating = true
    }

    fun reset() {
        elements.fill(null)
        presenceFlags = 0
        updating = false
    }

    /**
     * Checks if an update is required.
     * @return `True` if so.
     */
    val isUpdateRequired: Boolean
        get() = presenceFlags != 0

    /**
     * Checks if synced update masks have been registered.
     * @return `True` if so.
     */
    fun hasSynced(): Boolean {
        return syncedPresenceFlags != 0
    }

    companion object {
        private val movementType = PlayerFlags.MovementType()
        private val appearance = PlayerFlags.Appearance()

        /**
         * The amount of update masks.
         */
        const val SIZE = 13
    }
}
