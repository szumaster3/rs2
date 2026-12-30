package core.game.world.update

import core.api.*
import core.game.node.entity.Entity
import core.game.node.entity.combat.ImpactHandler
import core.game.node.entity.player.Player
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.update.flag.context.ChatMessage
import core.game.world.update.flag.context.ForceMoveCtx
import core.game.world.update.flag.*
import core.game.world.update.flag.context.HitMark
import core.game.world.update.flag.context.ProgressBar
import core.game.world.update.flag.context.AnimationSequenceUpdate
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.game.world.update.flag.context.LayeredSequence
import core.net.packet.IoBuffer
import core.net.packet.PacketHeader
import core.net.packet.ServerProt
import java.nio.ByteBuffer
import core.tools.*
import java.util.concurrent.atomic.AtomicBoolean

class UpdateMasks(val owner: Entity) {
    var appearanceStamp: Long = 0
    private val type = EFlagType.of(owner)
    private val updating = AtomicBoolean()
    private var presenceFlags = 0
    private var syncedPresenceFlags = 0
    private var lastFaceEntityIndex = -1
    private val elements = arrayOfNulls<MaskElement?>(SIZE)
    private val syncedElements = arrayOfNulls<MaskElement?>(SIZE)

    private data class MaskElement(val encoder: EFlagProvider, val context: Any?)

    private data class PlayerFacingRequest(val provider: EFlagProvider, val target: Location, val sync: Boolean) {
        var deferredAt: Location? = null
    }
    private var playerFacingRequest: PlayerFacingRequest? = null

    private data class ActiveForceMove(val request: ForceMoveCtx, val origin: Location, val anchor: Location, val endTick: Int)
    private var activeForceMove: ActiveForceMove? = null
    private var forceMoveLanding: Location? = null
    private var forceMoveCancellation: Direction? = null

    private fun currentForceMove(player: Player): ActiveForceMove? {
        val movement = activeForceMove ?: return null
        if (player.location != movement.origin || getWorldTicks() > movement.endTick) {
            if (player.location != movement.origin) cancelForceMove()
            else activeForceMove = null
            return null
        }
        return movement
    }

    fun isForceMoveActive(): Boolean = owner is Player && currentForceMove(owner) != null

    fun forceMoveBase(player: Player): Location = currentForceMove(player)?.anchor ?: player.location

    fun hasPendingForceMove(): Boolean =
        elements.getOrNull(EntityFlags.getOrdinal(type, EntityFlag.ForceMove)) != null

    fun ownsForceMove(request: ForceMoveCtx): Boolean =
        owner is Player && currentForceMove(owner)?.request === request

    @JvmOverloads
    fun finishForceMove(request: ForceMoveCtx, landing: Location? = null) {
        val movement = activeForceMove ?: return
        if (movement.request !== request) return
        val player = owner as? Player
        if (player != null && (landing == null || landing != request.dest)) {
            cancelForceMove()
            return
        }
        if (player != null && landing != null && player.location == movement.origin &&
            canDeferForceMove(player, request)) {
            forceMoveLanding = Location.create(landing)
        }
        activeForceMove = null
    }

    /**
     * Clears a superseded forced movement and retargets any client interpolation to the teleport tile.
     */
    fun cancelForceMove() {
        val movement = activeForceMove
        val ordinal = EntityFlags.getOrdinal(type, EntityFlag.ForceMove)
        val pending = elements.getOrNull(ordinal)
        val direction = forceMoveCancellation ?: movement?.request?.direction
        // A mask still pending in this frame has not started client interpolation.
        if (forceMoveCancellation != null || (movement != null && pending == null)) {
            forceMoveCancellation = checkNotNull(direction)
        }
        if (pending != null) {
            presenceFlags = presenceFlags and pending.encoder.presenceFlag.inv()
            elements[ordinal] = null
        }
        activeForceMove = null
        forceMoveLanding = null
    }

    /**
     * Whether a previous forced movement requires an immediate position reset.
     */
    fun requiresForceMoveReset(): Boolean = forceMoveCancellation != null

    /**
     * Whether this frame completes a forced movement within the current scene.
     */
    fun isForceMoveLanding(player: Player): Boolean =
        forceMoveLanding == player.location && !player.playerFlags.isUpdateSceneGraph

    private fun canDeferForceMove(player: Player, movement: ForceMoveCtx): Boolean {
        val origin = player.location
        val scene = player.playerFlags.lastSceneGraph ?: return false
        if (origin.z != movement.start.z || origin.z != movement.dest.z) return false
        if (player.playerFlags.isDynamicScene && origin.regionId != movement.dest.regionId) return false
        if (player.playerFlags.isUpdateSceneGraph) return false
        if (listOf(origin, movement.start, movement.dest).any {
                it.getSceneX(scene) !in 12..91 || it.getSceneY(scene) !in 12..91
            }) return false
        return kotlin.math.abs(movement.dest.regionX - scene.regionX) < 4 &&
            kotlin.math.abs(movement.dest.regionY - scene.regionY) < 4
    }

    private fun forceMoveAnchor(player: Player, movement: ForceMoveCtx): Location {
        if (player.properties.isTeleporting && !isForceMoveLanding(player)) return player.location
        if (requiresForceMoveReset()) return player.location
        return if (movement.allowProjectedLanding && canDeferForceMove(player, movement) &&
            movement.isEncodableFrom(movement.dest)) movement.dest else player.location
    }

    @JvmOverloads
    fun register(flag: EntityFlag, context: Any?, sync: Boolean = false): Boolean {
        // A provider must never skip its body after the presence bit has been published.
        val valid = when (flag) {
            EntityFlag.Chat -> context is ChatMessage && context.player === owner &&
                (context.nativeQuickChat?.size?.let { it in 1..255 } ?: true)
            EntityFlag.Appearance -> context is Player && context === owner
            EntityFlag.PrimaryHit, EntityFlag.SecondaryHit -> context is HitMark &&
                context.entity === owner && context.damage in 0..32767 && context.type in 0..255
            EntityFlag.FaceEntity -> context == null || context is Entity
            EntityFlag.FaceLocation -> context is Location
            EntityFlag.ForceMove -> owner is Player && context is ForceMoveCtx && !sync
            EntityFlag.TypeSwap -> context is Int && context in 0..16383
            else -> true
        }
        if (!valid) return false
        if (flag == EntityFlag.MovementType && (context !is Int || context !in 0..2)) return false
        if (flag == EntityFlag.ProgressBar && (context !is ProgressBar || sync)) return false
        if (flag == EntityFlag.AnimSeq && (sync || (context !is AnimationSequenceUpdate && context !is Animation))) return false
        if (flag == EntityFlag.AnimSeq && context is Animation && (context.id !in -1..65534 || context.delay !in 0..255)) return false
        if (flag == EntityFlag.Animate && (context !is Animation || context.id !in -1..65534 || context.delay !in 0..255)) return false
        if (flag == EntityFlag.SpotAnim && (context !is Graphics || context.id !in -1..65534 || context.height !in -32768..32767 || context.delay !in 0..65535)) return false
        if (flag == EntityFlag.ForceChat && context !is String) return false
        var synced = sync || flag == EntityFlag.MovementType
        var provider = EntityFlags.getFlagFor(type, flag)
        if (provider == null) {
            logWithStack(
                this::class.java,
                Log.ERR,
                "Tried to use flag ${flag.name} which is not available for ${type.name} in this revision."
            )
            return false
        }
        if (updating.get())
            return false
        if (flag == EntityFlag.Appearance) {
            appearanceStamp = System.currentTimeMillis()
            synced = true
        }
        // Preserve order: client processes each layered sequence separately with its own replay/priority rules.
        // Do not collapse overlapping slots: that would change those rules.
        if (flag == EntityFlag.FaceLocation && owner is Player) {
            playerFacingRequest = PlayerFacingRequest(provider, Location.create(context as Location), synced)
            return true
        }
        val queuedContext = if (flag == EntityFlag.AnimSeq) {
            fun entries(value: Any?): List<LayeredSequence> = when (value) {
                is AnimationSequenceUpdate -> value.entries
                is Animation -> listOf(LayeredSequence(value.id, value.delay, 0xfff))
                else -> emptyList()
            }
            val combined = entries(elements[provider.ordinal]?.context) + entries(context)
            if (combined.size > 255) return false
            AnimationSequenceUpdate(combined)
        } else if (flag == EntityFlag.Animate) (context as Animation).copy()
        else if (flag == EntityFlag.ForceMove) (context as ForceMoveCtx).snapshot()
        else context
        if (flag == EntityFlag.ForceMove) {
            val player = owner as Player
            val movement = queuedContext as ForceMoveCtx
            if (currentForceMove(player) != null || hasPendingForceMove()) return false
            if (!movement.isEncodableFrom(player.location)) return false
            val anchor = forceMoveAnchor(player, movement)
            activeForceMove = ActiveForceMove(context as ForceMoveCtx, Location.create(player.location), Location.create(anchor),
                getWorldTicks() + movement.durationTicks)
            clearFaceLocation()
        }
        val element = MaskElement(provider, queuedContext)
        if (synced) {
            syncedElements[provider.ordinal] = element
            syncedPresenceFlags = syncedPresenceFlags or provider.presenceFlag
        }
        elements[provider.ordinal] = element
        if (flag == EntityFlag.FaceEntity) {
            if (context != null) cancelDeferredPlayerFacing()
            lastFaceEntityIndex = faceEntityIndex(context as Entity?)
        }
        presenceFlags = presenceFlags or provider.presenceFlag
        return true
    }

    /**
     * Unregisters a synced update mask.
     * @param maskData The mask data.
     * @return `True` if the mask got removed.
     */
    fun hasSynced(ordinal: Int): Boolean = ordinal in syncedElements.indices && syncedElements[ordinal] != null

    fun unregisterSynced(ordinal: Int): Boolean {
        if (ordinal !in syncedElements.indices) return false
        if (syncedElements[ordinal] != null) {
            syncedPresenceFlags = syncedPresenceFlags and syncedElements[ordinal]!!.encoder.presenceFlag.inv()
            syncedElements[ordinal] = null
            return true
        }
        return false
    }

    /**
     * Clears a facing location. Player angles are one-shot and may also be pending in this tick.
     */
    fun clearFaceLocation() {
        playerFacingRequest = null
        clearEncodedFaceLocation()
    }

    /**
     * Cancels an outstanding facing request when its movement is replaced.
     */
    internal fun cancelDeferredPlayerFacing() {
        if (playerFacingRequest?.deferredAt != null) playerFacingRequest = null
    }

    private fun clearEncodedFaceLocation() {
        val ordinal = EntityFlags.getOrdinal(type, EntityFlag.FaceLocation)
        if (type == EFlagType.Player) {
            val pending = elements.getOrNull(ordinal)
            if (pending != null) {
                presenceFlags = presenceFlags and pending.encoder.presenceFlag.inv()
                elements[ordinal] = null
            }
        }
        unregisterSynced(ordinal)
    }

    /**
     * Discards an angle superseded by movement, including cached first-sight angles.
     */
    private fun discardMovedPlayerFaceAngle(player: Player) {
        val ordinal = EntityFlags.getOrdinal(type, EntityFlag.FaceLocation)
        val facing = (elements.getOrNull(ordinal) ?: syncedElements.getOrNull(ordinal))?.context as? PlayerFaceAngle
        if (facing != null && facing.origin != player.location) clearEncodedFaceLocation()
    }

    /**
     * Resolves the latest tile-facing request after movement.
     */
    private fun preparePlayerFacing(player: Player) {
        if (player.properties.isTeleporting || isForceMoveActive() || hasPendingForceMove()) {
            clearFaceLocation()
            return
        }
        val request = playerFacingRequest
        if (player.walkingQueue.isMoving) {
            clearEncodedFaceLocation()
            request?.deferredAt = Location.create(player.location)
            return
        }
        discardMovedPlayerFaceAngle(player)
        if (request == null) return
        playerFacingRequest = null
        if (request.deferredAt != null && request.deferredAt != player.location) return
        val origin = Location.create(player.location)
        val dx = origin.x - request.target.x
        val dy = origin.y - request.target.y
        if (dx == 0 && dy == 0) return
        val angle = kotlin.math.atan2(dx.toDouble(), dy.toDouble())
        val element = MaskElement(request.provider, PlayerFaceAngle((angle * (8192 / Math.PI)).toInt() and 0x3fff, origin))
        elements[request.provider.ordinal] = element
        presenceFlags = presenceFlags or request.provider.presenceFlag
        if (request.sync) {
            syncedElements[request.provider.ordinal] = element
            syncedPresenceFlags = syncedPresenceFlags or request.provider.presenceFlag
        }
    }

    /**
     * Writes the flags.
     * @param p The player.
     * @param e The entity to update.
     * @param buffer The buffer to write on.
     */
    fun write(p: Player?, e: Entity?, buffer: IoBuffer) {
        var maskData = presenceFlags
        if (maskData >= 0x100) {
            maskData = maskData or if (e is Player) 0x2 else 0x40
            buffer.put(maskData).put(maskData shr 8)
        } else {
            buffer.put(maskData)
        }
        for (i in elements.indices) {
            val element = elements[i]
            element?.encoder?.writeToDynamic(buffer, element.context, owner)
        }
    }

    /**
     * Writes the update masks on synchronization.
     * @param p The player.
     * @param e The entity to update.
     * @param buffer The buffer to write on.
     * @param appearance If the appearance mask should be written.
     */
    fun writeSynced(p: Player?, e: Entity?, buffer: IoBuffer, appearance: Boolean) {
        var maskData = presenceFlags
        var synced = syncedPresenceFlags
        var appearanceFlag = EntityFlags.getPresenceFlag(type, EntityFlag.Appearance)
        if (!appearance && synced and appearanceFlag != 0) {
            synced = synced and appearanceFlag.inv()
        }
        maskData = maskData or synced
        if (maskData >= 0x100) {
            maskData = maskData or if (e is Player) 0x2 else 0x40
            buffer.put(maskData).put(maskData shr 8)
        } else {
            buffer.put(maskData)
        }
        for (i in elements.indices) {
            var element = elements[i]
            if (element == null) {
                element = syncedElements[i]
                if (!appearance && element != null && element.encoder.flag == EntityFlag.Appearance) {
                    continue
                }
            }
            element?.encoder?.writeToDynamic(buffer, element.context, owner)
        }
    }

    /**
     * First sight includes persistent flags and the current appearance.
     */
    fun playerBlock(player: Player, firstSight: Boolean, traversal: Int?): ByteArray? {
        discardMovedPlayerFaceAngle(player)
        var bits = presenceFlags
        if (firstSight) bits = bits or syncedPresenceFlags or 1 or 0x20
        if (traversal != null) bits = bits or 0x4000
        val faceOrdinal = EntityFlags.getOrdinal(type, EntityFlag.FaceLocation)
        // A GPI movement block must not also publish a tile-facing angle.
        if (traversal != null) bits = bits and EntityFlags.getPresenceFlag(type, EntityFlag.FaceLocation).inv()
        // Recheck at serialization in case a pulse changed the player's location
        // after prepare(). Omit the bit AND its body for this frame, never just the body.
        val forceOrdinal = EntityFlags.getOrdinal(type, EntityFlag.ForceMove)
        val force = elements.getOrNull(forceOrdinal)
        val cancellation = forceMoveCancellation?.takeIf { force == null }?.let {
            // Use the final tile in this frame, including any subsequent movement.
            ForceMoveCtx(player.location, player.location, 0, 1, it, false)
        }
        if (cancellation != null) bits = bits or EntityFlags.getPresenceFlag(type, EntityFlag.ForceMove)
        val skipForce = force != null && (currentForceMove(player) == null ||
            (force.context as? ForceMoveCtx)?.isEncodableFrom(forceMoveBase(player)) != true)
        if (skipForce) bits = bits and EntityFlags.getPresenceFlag(type, EntityFlag.ForceMove).inv()
        if (bits == 0) return null
        val out = IoBuffer(-1, PacketHeader.NORMAL, ByteBuffer.allocate(ServerProt.MAX_PAYLOAD_SIZE))
        if (bits >= 256) out.put(bits or 2).put(bits shr 8) else out.put(bits)
        for (i in elements.indices) {
            if ((skipForce && i == forceOrdinal) || (traversal != null && i == faceOrdinal)) continue
            val element = elements[i] ?: if (firstSight) syncedElements[i] else null
            if (i == forceOrdinal && cancellation != null) PlayerFlags.ForceMove().writeToDynamic(out, cancellation, player)
            else if (element != null) element.encoder.writeToDynamic(out, element.context, owner)
            else if (firstSight && i == 0) PlayerFlags.MovementType().writeTo(out, 1)
            else if (firstSight && i == 3) PlayerFlags.Appearance().writeTo(out, player)
        }
        if (traversal != null) out.p1sub(traversal)
        val bytes = out.toByteBuffer()
        return bytes.array().copyOf(bytes.position())
    }

    /**
     * Adds the dynamic update flags.
     * @param entity The entity.
     */
    fun prepare(entity: Entity) {
        // A persistent facing target can be removed or reindexed without another
        // gameplay face() call. Refresh the wire target or explicitly clear it.
        val faceOrdinal = EntityFlags.getOrdinal(type, EntityFlag.FaceEntity)
        val target = syncedElements.getOrNull(faceOrdinal)?.context as? Entity
        if (target != null) {
            val index = faceEntityIndex(target)
            if (index == -1) {
                if (register(EntityFlag.FaceEntity, null)) unregisterSynced(faceOrdinal)
            } else if (index != lastFaceEntityIndex) {
                register(EntityFlag.FaceEntity, target, true)
            }
        }
        // Persist the actual traversal mode before rendering, without changing run settings.
        if (entity is Player) {
            // Movement has already been processed by Entity.tick(). Validate against
            // the position which will be sent in GPI, before publishing the mask bit.
            val ordinal = EntityFlags.getOrdinal(type, EntityFlag.ForceMove)
            if (ordinal in elements.indices) {
                val element = elements[ordinal]
                val movement = element?.context as? ForceMoveCtx
                if (element != null && (currentForceMove(entity) == null || movement == null ||
                        !movement.isEncodableFrom(forceMoveBase(entity)))) {
                    presenceFlags = presenceFlags and element.encoder.presenceFlag.inv()
                    elements[ordinal] = null
                    activeForceMove = null
                    log(this::class.java, Log.WARN, "Unrepresentable force movement mask at ${entity.location}: $movement")
                }
            }
            preparePlayerFacing(entity)
            val queue = entity.walkingQueue
            val movement = when {
                queue.runDir != -1 -> 2
                queue.walkDir != -1 -> 1
                else -> null
            }
            if (movement != null && syncedElements[0]?.context != movement) {
                register(EntityFlag.MovementType, movement)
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
        if (presenceFlags != 0) {
            elements.fill(null)
            presenceFlags = 0
        }
        forceMoveLanding = null
        forceMoveCancellation = null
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
