package core.game.world.update

import core.game.node.entity.Entity
import core.game.node.entity.combat.ImpactHandler
import core.game.node.entity.player.Player
import core.game.world.update.flag.context.*
import core.game.world.update.flag.*
import core.net.packet.IoBuffer
import core.api.logWithStack
import core.tools.Log
import java.util.concurrent.atomic.AtomicBoolean

class UpdateMasks(val owner: Entity) {
    var appearanceStamp: Long = 0
    private val type = EFlagType.of(owner)
    private val updating = AtomicBoolean()
    private var presenceFlags = 0
    private var syncedPresenceFlags = 0
    private val elements = arrayOfNulls<MaskElement>(SIZE)
    private val syncedElements = arrayOfNulls<MaskElement>(SIZE)
    private data class MaskElement(val encoder: EFlagProvider, val context: Any?)

    @JvmOverloads
    fun register(flag: EntityFlag, context: Any?, sync: Boolean = false): Boolean {
        var synced = sync || flag == EntityFlag.MovementType
        val provider = EntityFlags.getFlagFor(type, flag)
        if (provider == null) {
            logWithStack(this::class.java, Log.ERR, "Tried to use flag ${flag.name} which is not available for ${type.name} in this revision.")
            return false
        }
        if (updating.get()) return false
        if (flag == EntityFlag.ForceMove) {
            if (owner !is Player || context !is ForceMoveCtx || sync || elements[provider.ordinal] != null) return false
        }
        if (flag == EntityFlag.Appearance) {
            appearanceStamp = System.currentTimeMillis()
            synced = true
        }
        val previous = elements[provider.ordinal]?.context
        val element = if (flag == EntityFlag.AnimSeq && previous is AnimationSequenceUpdate && context is AnimationSequenceUpdate) {
            if (previous.entries.size + context.entries.size > 255) return false
            MaskElement(provider, AnimationSequenceUpdate(previous.entries + context.entries))
        } else MaskElement(provider, context)
        if (synced) {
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
        if (syncedElements.getOrNull(ordinal) != null) {
            syncedPresenceFlags = syncedPresenceFlags and syncedElements[ordinal]!!.encoder.presenceFlag.inv()
            syncedElements[ordinal] = null
            return true
        }
        return false
    }

    /**
     * Writes the flags.
     * @param p The player.
     * @param e The entity to update.
     * @param buffer The buffer to write on.
     */
    fun write(p: Player?, e: Entity?, buffer: IoBuffer, traversal: Int? = null) {
        var maskData = if (traversal == null) presenceFlags else presenceFlags or 0x4000
        if (maskData >= 0x100) {
            maskData = maskData or if (e is Player) 0x2 else 0x40
            buffer.p1(maskData).p1(maskData shr 8)
        } else {
            buffer.p1(maskData)
        }
        for (i in elements.indices) {
            val element = elements[i]
            element?.encoder?.writeToDynamic(buffer, element.context, owner)
        }
        if (traversal != null) buffer.p1sub(traversal)
    }

    /**
     * Writes the update masks on synchronization.
     * @param p The player.
     * @param e The entity to update.
     * @param buffer The buffer to write on.
     * @param appearance If the appearance mask should be written.
     */
    fun writeSynced(p: Player?, e: Entity?, buffer: IoBuffer, appearance: Boolean, traversal: Int? = null) {
        var maskData = presenceFlags
        var synced = syncedPresenceFlags
        val appearanceFlag = EntityFlags.getPresenceFlag(type, EntityFlag.Appearance)
        if (!appearance && synced and appearanceFlag != 0) {
            synced = synced and appearanceFlag.inv()
        }
        maskData = maskData or synced
        if (e is Player && appearance) maskData = maskData or 0x21
        if (traversal != null) maskData = maskData or 0x4000
        if (maskData >= 0x100) {
            maskData = maskData or if (e is Player) 0x2 else 0x40
            buffer.p1(maskData).p1(maskData shr 8)
        } else {
            buffer.p1(maskData)
        }
        for (i in elements.indices) {
            var element = elements[i]
            if (element == null) {
                element = syncedElements[i]
                if (element == null && e is Player && appearance) {
                    if (i == 0) PlayerFlags.MovementType().writeTo(buffer, 1)
                    if (i == 3) PlayerFlags.Appearance().writeTo(buffer, e)
                }
                if (!appearance && element != null && element.encoder.flag == EntityFlag.Appearance) {
                    continue
                }
            }
            element?.encoder?.writeToDynamic(buffer, element.context, owner)
        }
        if (traversal != null) buffer.p1sub(traversal)
    }

    /**
     * Adds the dynamic update flags.
     * @param entity The entity.
     */
    fun prepare(entity: Entity) {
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
            if (movement != null || entity.properties.isTeleporting ||
                elements[EntityFlags.getOrdinal(type, EntityFlag.ForceMove)] != null) {
                val face = EntityFlags.getOrdinal(type, EntityFlag.FaceLocation)
                unregisterSynced(face)
                elements[face] = null
                presenceFlags = presenceFlags and EntityFlags.getPresenceFlag(type, EntityFlag.FaceLocation).inv()
            }
        }
        val handler = entity.impactHandler
        for (i in 0..1) {
            if (handler.impactQueue.peek() == null) {
                break
            }
            val impact = handler.impactQueue.poll()
            registerHitUpdate(entity, impact, i == 1)
        }
        updating.set(true)
    }

    /**
     * Registers the hit update for the given [ImpactHandler.Impact].
     * @param e The entity.
     * @param impact The impact to update.
     * @param secondary If the hit update is secondary.
     */
    private fun registerHitUpdate(e: Entity, impact: ImpactHandler.Impact, secondary: Boolean): HitMark {
        val mark = HitMark(impact.amount, impact.type.ordinal, e)
        register(if (secondary) EntityFlag.SecondaryHit else EntityFlag.PrimaryHit, mark)
        return mark
    }

    /**
     * Resets the update masks.
     */
    fun reset() {
        for (i in elements.indices) {
            elements[i] = null
        }
        presenceFlags = 0
        updating.set(false)
    }

    fun isUpdating(): Boolean {
        return updating.get()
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
        /**
         * The amount of update masks.
         */
        const val SIZE = 13
    }
}
