package core.game.world.update.flag.chunk

import core.game.node.entity.Entity
import core.game.node.entity.impl.Projectile
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.update.flag.UpdateFlag
import core.game.world.update.flag.faceEntityIndex
import core.net.packet.IoBuffer
import core.net.packet.out.ZoneProt

/**
 * A queued projectile must retain its launch data even if the source reuses its template. 
 * @author Emperor
 */
class ProjectileUpdateFlag(projectile: Projectile?) : UpdateFlag<Projectile?>(projectile) {
    private val start = projectile?.sourceLocation?.let { Location.create(it) }
    private val target = projectile?.takeUnless { it.isLocationBased }?.victim
    private val targetIndex = target?.index ?: -1
    private val end = projectile?.let { if (it.isLocationBased) it.endLocation else target?.location }
        ?.let { Location.create(it) }
    private val graphic = projectile?.projectileId ?: -1
    private val startHeight = projectile?.startHeight ?: 0
    private val endHeight = projectile?.endHeight ?: 0
    private val delay = projectile?.startDelay ?: 0
    private val endCycle = projectile?.speed ?: 0
    private val peak = projectile?.angle ?: 0
    private val arc = projectile?.distance ?: 0

    override fun write(buffer: IoBuffer) = writeFor(buffer, null)

    override fun writeDynamic(buffer: IoBuffer, e: Entity) {
        if (e is Player) writeFor(buffer, e)
    }

    private fun writeFor(buffer: IoBuffer, observer: Player?) {
        val from = start ?: return
        val to = end ?: return
        val dx = to.x - from.x
        val dy = to.y - from.y
        if (from.z != to.z || dx !in -128..127 || dy !in -128..127) return
        if (observer != null) {
            val scene = observer.playerFlags.lastSceneGraph ?: return
            if (observer.location.z != from.z ||
                from.getSceneX(scene) !in 0..103 || from.getSceneY(scene) !in 0..103 ||
                to.getSceneX(scene) !in 0..103 || to.getSceneY(scene) !in 0..103) return
        }
        if (graphic !in 0..65534 || startHeight !in 0..255 || endHeight !in 0..255 ||
            delay !in 0..65535 || endCycle !in delay..65535 || peak !in -1..255 || arc !in 0..255) return

        // Static301.method5188 follows an index every client cycle. Do not attach
        // a projectile to a recycled index or to an entity absent from the observer's list.
        val entity = target
        val canTrack = entity != null && entity.index == targetIndex && faceEntityIndex(entity) != -1 &&
            entity.location.z == from.z && (observer == null || when (entity) {
                is Player -> entity === observer || observer.renderInfo.localPlayerIndices[targetIndex] === entity
                is NPC -> observer.renderInfo.localNpcIndices[targetIndex] === entity
                else -> false
            })
        val targetId = if (!canTrack) 0 else if (entity is Player) -(targetIndex + 1) else targetIndex + 1
        ZoneProt.MAP_PROJANIM.start(buffer)
            .put((from.chunkOffsetX shl 4) or from.chunkOffsetY)
            .put(dx).put(dy).putShort(targetId).putShort(graphic)
            .put(startHeight).put(endHeight).putShort(delay).putShort(endCycle).put(peak).put(arc)
    }

    override fun data(): Int = 0
    override fun ordinal(): Int = 2
}
