package core.game.world.update

import core.game.node.entity.player.Player
import core.game.world.map.RegionManager
import core.game.world.repository.Repository
import core.ServerConstants
import core.api.log
import core.tools.Log
import core.net.packet.IoBuffer
import core.net.packet.PacketHeader
import core.net.packet.ServerProt
import java.nio.BufferOverflowException

/**
 * @author Emperor
 */
object PlayerRenderer {
    @JvmStatic
    fun render(player: Player, selfOnly: Boolean): Boolean {
        if (player.isArtificial) return true
        val session = player.session ?: return false
        val info = player.renderInfo
        if (!session.isActive || info.playerPass == null) return false
        // Login scripts need the local appearance before opening interfaces.
        if (selfOnly && !info.firstAppearance) return true
        val local = linkedMapOf(player.index to player)
        if (!selfOnly) {
            val previous = info.localPlayerIndices
            for ((slot, other) in previous) {
                if (slot == other.index && isCurrent(other) && other.isActive && !other.isInvisible &&
                    other.location.withinDistance(player.location)) {
                    local[slot] = other
                }
            }
            var added = 0
            for (other in RegionManager.getLocalPlayers(player, 15)) {
                if (local.size >= 256 || added >= 10) break
                val slot = other.index
                // A recycled slot must be removed before its replacement can be added.
                if (slot in previous || slot in local || !isCurrent(other) || !other.isActive || other.isInvisible) continue
                local[slot] = other
                added++
            }
        }
        val frame = try {
            encode(player, local)
        } catch (_: BufferOverflowException) {
            // The local player must be present; no legal frame can omit its update.
            log(this::class.java, Log.ERR, "Local player update exceeds client payload capacity")
            session.disconnect()
            return false
        }
        session.write(frame)
        return session.isActive
    }

    private fun isCurrent(player: Player): Boolean =
        player.index in 1..minOf(2047, ServerConstants.MAX_PLAYERS) && Repository.players.get(player.index) === player

    private fun encode(player: Player, local: LinkedHashMap<Int, Player>): IoBuffer {
        val info = player.renderInfo
        val passes = info.playerPass
        val previous = info.playerPositions
        val current = IntArray(passes.size) { -1 }
        for ((slot, other) in local) {
            val tile = other.location
            current[slot] = position(tile.x, tile.y, tile.z)
        }
        val frame = IoBuffer(ServerProt.PLAYER_INFO, PacketHeader.SHORT, ServerProt.MAX_PAYLOAD_SIZE)
        val flags = IoBuffer(-1, PacketHeader.NORMAL, ServerProt.MAX_PAYLOAD_SIZE)
        val nextPass = ByteArray(passes.size)
        while (true) {
            try {
                // Protocol.readPlayerGpi reads local updated/skipped, then external skipped/updated.
                for (pass in 0..3) {
                    frame.setBitAccess()
                    var skipped = 0
                    for (slot in 1 until passes.size) {
                        if (passes[slot].toInt() != pass) continue
                        val old = previous[slot]
                        val next = current[slot]
                        val other = if (next == -1) null else local.getValue(slot)
                        val masked = other != null && track(player, other, flags, info.firstAppearance || pass >= 2)
                        val unchanged = if (pass < 2) next == old && !masked else other == null
                        if (unchanged) {
                            nextPass[slot] = if (pass < 2) 1 else 2
                            skipped++
                            continue
                        }
                        writeSkip(frame, skipped)
                        skipped = 0
                        frame.putBits(1, 1)
                        when {
                            other == null -> {
                                frame.putBits(4, 0)
                                nextPass[slot] = 3
                            }
                            pass >= 2 -> {
                                add(frame, region(old), next, masked)
                                nextPass[slot] = 1
                            }
                            else -> {
                                frame.putBits(1, if (masked) 1 else 0)
                                movement(frame, old, next, other.properties.isTeleporting)
                                nextPass[slot] = 0
                            }
                        }
                    }
                    writeSkip(frame, skipped)
                    frame.setByteAccess()
                }
                frame.put(flags)
                break
            } catch (ex: BufferOverflowException) {
                // New arrivals are last. Never omit the local player.
                if (local.size == 1) throw ex
                val slot = local.keys.last()
                local.remove(slot)
                current[slot] = -1
                frame.clear()
                flags.clear()
            }
        }
        for (slot in local.keys) previous[slot] = current[slot]
        local.remove(player.index)
        info.localPlayerIndices.clear()
        info.localPlayerIndices.putAll(local)
        info.firstAppearance = false
        info.playerPass = nextPass
        return frame
    }

    private fun track(player: Player, other: Player, flags: IoBuffer, sync: Boolean): Boolean {
        val traversal = when {
            other.properties.isTeleporting -> 127
            other.walkingQueue.runDir != -1 -> 2
            other.walkingQueue.walkDir != -1 -> 1
            else -> null
        }
        val masks = other.updateMasks
        if (!sync && !masks.isUpdateRequired && traversal == null) return false
        if (sync) masks.writeSynced(player, other, flags, true, traversal)
        else masks.write(player, other, flags, traversal)
        return true
    }

    private fun writeSkip(out: IoBuffer, count: Int) {
        if (count == 0) return
        val extra = count - 1
        val bits = when {
            extra == 0 -> 0
            extra < 32 -> 5
            extra < 256 -> 8
            else -> 11
        }
        out.putBits(1, 0).putBits(2, when (bits) { 0 -> 0; 5 -> 1; 8 -> 2; else -> 3 })
        if (bits != 0) out.putBits(bits, extra)
    }

    private fun region(pos: Int): Int = ((pos ushr 28) shl 16) or
        (((pos ushr 20) and 255) shl 8) or ((pos ushr 6) and 255)

    private fun add(out: IoBuffer, old: Int, pos: Int, masked: Boolean) {
        val next = region(pos)
        out.putBits(2, 0).putBits(1, if (old == next) 0 else 1)
        if (old != next) {
            out.putBits(2, 3).putBits(2, ((next ushr 16) - (old ushr 16)) and 3)
                .putBits(8, ((next ushr 8) - (old ushr 8)) and 255).putBits(8, (next - old) and 255)
        }
        out.putBits(6, (pos ushr 14) and 63).putBits(6, pos and 63).putBits(1, if (masked) 1 else 0)
    }

    private fun movement(out: IoBuffer, old: Int, next: Int, teleport: Boolean) {
        val dx = ((next ushr 14) and 16383) - ((old ushr 14) and 16383)
        val dz = (next and 16383) - (old and 16383)
        val dp = ((next ushr 28) - (old ushr 28)) and 3
        val distance = maxOf(kotlin.math.abs(dx), kotlin.math.abs(dz))
        if (next == old && !teleport) {
            out.putBits(2, 0)
        } else if (dp == 0 && distance == 1) {
            val index = (dz + 1) * 3 + dx + 1
            out.putBits(2, 1).putBits(3, if (index > 4) index - 1 else index)
        } else if (dp == 0 && distance == 2) {
            val index = when (dz) {
                -2 -> dx + 2
                2 -> 13 + dx
                else -> 5 + (dz + 1) * 2 + if (dx == 2) 1 else 0
            }
            out.putBits(2, 2).putBits(4, index)
        } else {
            // Type 0 would discard the deferred position and ignore traversal 127.
            // A zero-delta type 3 update explicitly resets the client's position/queue.
            out.putBits(2, 3)
            if (dx in -16..15 && dz in -16..15) {
                out.putBits(1, 0).putBits(2, dp).putBits(5, dx and 31).putBits(5, dz and 31)
            } else {
                out.putBits(1, 1).putBits(30, position(dx, dz, dp))
            }
        }
    }

    private fun position(x: Int, z: Int, plane: Int): Int =
        ((plane and 3) shl 28) or ((x and 16383) shl 14) or (z and 16383)
}
