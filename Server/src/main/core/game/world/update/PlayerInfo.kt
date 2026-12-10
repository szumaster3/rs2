package core.game.world.update

import core.net.packet.IoBuffer
import core.net.packet.PacketHeader
import core.net.packet.ServerProt
import java.nio.BufferOverflowException
import java.nio.ByteBuffer

/**
 * Per-connection GPI history, initialized from the login or reconnect snapshot.
 */
class PlayerInfo(private val self: Int, x: Int, z: Int, plane: Int) {
    private val previous = IntArray(2048) { -1 }
    private val external = IntArray(2048)
    private val flags = ByteArray(2048)
    private val current = IntArray(2048) { -1 }
    private val masks = arrayOfNulls<ByteArray>(2048)
    private val forcePosition = BooleanArray(2048)
    private var firstTick = true

    init {
        previous[self] = position(x, z, plane)
    }

    fun needsAppearance(slot: Int): Boolean = firstTick || previous[slot] == -1

    @JvmOverloads
    fun track(slot: Int, x: Int, z: Int, plane: Int, mask: ByteArray?, teleport: Boolean = false) {
        require(!teleport || mask != null) { "A GPI teleport requires a traversal mask" }
        current[slot] = position(x, z, plane)
        masks[slot] = mask
        forcePosition[slot] = teleport
    }

    /**
     * Whether the last successfully encoded frame contains this slot.
     */
    fun isLocal(slot: Int): Boolean = slot in 1 until previous.size && previous[slot] != -1

    fun encode(): IoBuffer {
        check(current[self] != -1) { "Missing local player" }
        // Trial encoding must not change GPI history. Prefer existing local players;
        // if necessary, send a legal removal and re-admit in a later tick.
        var maskBytes = 0L
        for (mask in masks) if (mask != null) maskBytes += mask.size
        while (maskBytes > ServerProt.MAX_PAYLOAD_SIZE) {
            val slot = evictionCandidate(true).takeIf { it != -1 } ?: evictionCandidate(false)
            if (slot == -1) throw BufferOverflowException()
            maskBytes -= masks[slot]?.size ?: 0
            evict(slot)
        }
        while (true) {
            try {
                return encodeFrame()
            } catch (ex: BufferOverflowException) {
                val slot = evictionCandidate(true).takeIf { it != -1 } ?: evictionCandidate(false)
                if (slot == -1) throw ex
                evict(slot)
            }
        }
    }

    private fun evict(slot: Int) {
        current[slot] = -1
        masks[slot] = null
        forcePosition[slot] = false
    }

    private fun evictionCandidate(newOnly: Boolean): Int {
        var candidate = -1
        var largest = -1
        for (slot in 1 until current.size) {
            if (slot == self || current[slot] == -1 || (newOnly && previous[slot] != -1)) continue
            val length = masks[slot]?.size ?: 0
            if (length > largest) {
                candidate = slot
                largest = length
            }
        }
        return candidate
    }

    private fun encodeFrame(): IoBuffer {
        val nextFlags = flags.clone()
        val nextExternal = external.clone()
        val frame = IoBuffer(ServerProt.PLAYER_INFO, PacketHeader.SHORT,
            ByteBuffer.allocate(ServerProt.MAX_PAYLOAD_SIZE))
        val blocks = IoBuffer(-1, PacketHeader.NORMAL, ByteBuffer.allocate(ServerProt.MAX_PAYLOAD_SIZE))
        for (pass in 0 until 4) {
            val active = pass < 2
            val group = if (pass == 1 || pass == 2) 1 else 0
            frame.setBitAccess()
            var skipped = 0
            for (slot in 1 until previous.size) {
                val old = previous[slot]
                val next = current[slot]
                if ((old != -1) != active || (flags[slot].toInt() and 1) != group) continue
                if (next == old && masks[slot] == null) {
                    skipped++
                    nextFlags[slot] = (nextFlags[slot].toInt() or 2).toByte()
                    continue
                }
                writeSkip(frame, skipped)
                skipped = 0
                frame.putBits(1, 1)
                val masked = masks[slot] != null
                if (!active) {
                    add(frame, slot, next, masked)
                    nextFlags[slot] = (nextFlags[slot].toInt() or 2).toByte()
                } else if (next == -1) {
                    frame.putBits(1, 0).putBits(2, 0).putBits(1, 0)
                    nextExternal[slot] = region(old)
                } else {
                    frame.putBits(1, if (masked) 1 else 0)
                    movement(frame, old, next, forcePosition[slot])
                }
                masks[slot]?.let { blocks.put(it) }
            }
            writeSkip(frame, skipped)
            frame.setByteAccess()
        }
        frame.put(blocks)
        // Only after the complete frame fits can the next tick use this history.
        for (i in 1 until flags.size) flags[i] = (nextFlags[i].toInt() shr 1).toByte()
        nextExternal.copyInto(external)
        current.copyInto(previous)
        current.fill(-1)
        masks.fill(null)
        forcePosition.fill(false)
        firstTick = false
        return frame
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

    private fun add(out: IoBuffer, slot: Int, pos: Int, masked: Boolean) {
        val old = external[slot]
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
