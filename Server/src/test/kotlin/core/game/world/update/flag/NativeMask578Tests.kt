package core.game.world.update.flag

import MockSession
import TestUtils
import core.auth.AuthResponse
import core.game.node.entity.impl.Projectile
import core.game.world.update.flag.chunk.GraphicUpdateFlag
import core.game.world.update.flag.chunk.ProjectileUpdateFlag
import core.game.world.update.flag.context.Graphics
import core.net.event.LoginWriteEvent
import core.net.packet.PacketRepository
import core.net.packet.PacketWriteQueue
import core.net.packet.ServerProt
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext
import core.game.world.map.Direction
import core.game.world.update.PlayerRenderer
import core.game.world.update.UpdateMasks
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.ForceMoveCtx
import core.game.world.update.flag.context.AnimationSequenceUpdate
import core.game.world.update.flag.context.LayeredSequence
import core.game.world.update.flag.context.ProgressBar
import core.net.packet.IoBuffer
import core.net.packet.PacketHeader
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.nio.ByteBuffer

class NativeMask578Tests {
    private fun serialize(provider: EFlagProvider, context: Any): ByteArray {
        val data = ByteBuffer.allocate(2048)
        provider.writeTo(IoBuffer(-1, PacketHeader.NORMAL, data), context)
        return data.array().copyOf(data.position())
    }

    @Test
    fun synchronizedMovementSurvivesResetAndTraversalIsLast() {
        TestUtils.preTestSetup()
        TestUtils.getMockPlayer("sync578").use { player ->
            val masks = UpdateMasks(player)
            val data = ByteBuffer.allocate(1024)
            val buffer = IoBuffer(-1, PacketHeader.NORMAL, data)
            masks.write(buffer, sync = true)
            assertEquals(0x21, data.get(0).toInt())
            assertEquals(129, data.get(1).toInt() and 255)
            assertTrue(masks.register(EntityFlag.MovementType, 2))
            masks.reset()
            data.clear()
            masks.write(buffer, 127, sync = true)
            assertArrayEquals(byteArrayOf(0x23, 0x40, -126), data.array().copyOf(3))
            assertEquals(1, data.get(data.position() - 1).toInt())
        }
    }

    @Test
    fun playerAndZoneUpdatesUse578WireFormat() {
        assertArrayEquals(byteArrayOf(128.toByte()), serialize(PlayerFlags.MovementType(), 0))
        assertArrayEquals(byteArrayOf(129.toByte()), serialize(PlayerFlags.MovementType(), 1))
        assertArrayEquals(byteArrayOf(130.toByte()), serialize(PlayerFlags.MovementType(), 2))

        TestUtils.preTestSetup()
        TestUtils.getMockPlayer("mask578").use { player ->
            val base = player.location
            val move = ForceMoveCtx(base.transform(-2, 1, 0), base.transform(3, -4, 0), 30, 60, Direction.EAST)
            val masks = UpdateMasks(player)
            val data = ByteBuffer.allocate(32)
            val buffer = IoBuffer(-1, PacketHeader.NORMAL, data)
            assertFalse(masks.isUpdateRequired)
            assertTrue(masks.register(EntityFlag.ForceMove, move))
            assertTrue(masks.register(EntityFlag.Animate, Animation(0x1234, 3)))
            masks.write(buffer)
            // Extended mask, animation, signed offsets, arrival cycles 30 and 90, facing.
            assertArrayEquals(byteArrayOf(6, 1, -76, 18, -125, 126, -127, 125, -4, 0, -98, 0, -38, -1),
                data.array().copyOf(data.position()))
            masks.reset()
            assertFalse(masks.isUpdateRequired)
            assertFalse(masks.hasSynced())

            buffer.clear()
            assertTrue(masks.register(EntityFlag.ForceMove, move.copy(destArrive = 0)))
            masks.write(buffer, 127)
            assertArrayEquals(byteArrayOf(2, 65, 126, -127, 125, -4, 0, -98, 0, -97, -1, 1),
                data.array().copyOf(data.position()))

            val tile = ((base.chunkOffsetX shl 4) or base.chunkOffsetY).toByte()
            buffer.clear()
            val shot = Projectile.create(base, move.dest, 0x1234, 40, 36, 41, 60, -1, 11)
            ProjectileUpdateFlag(shot).write(buffer)
            assertArrayEquals(byteArrayOf(1, tile, 3, -4, 0, 0, 18, 52, 40, 36, 0, 41, 0, 60, -1, 11),
                data.array().copyOf(data.position()))

            buffer.clear()
            GraphicUpdateFlag(Graphics(0x1234, 256, 60), base).write(buffer)
            assertArrayEquals(byteArrayOf(8, tile, 18, 52, 0, 0, 60), data.array().copyOf(data.position()))

            val session = player.session as MockSession
            session.setObject(player)
            session.reconnecting = true
            LoginWriteEvent(session, AuthResponse.Success).write(session, AuthResponse.Success)
            val info = player.renderInfo
            assertEquals(0, info.playerPass[player.index].toInt())
            val external = if (player.index == 1) 2 else 1
            assertEquals(3, info.playerPass[external].toInt())
            assertTrue(PlayerRenderer.render(player, true))
            assertFalse(info.firstAppearance)
            assertEquals(2, info.playerPass[external].toInt())
            assertTrue(session.hasPacketReady(ServerProt.PLAYER_INFO))

            session.clear()
            PacketRepository.send(Encoders578.UPDATE_REBOOT_TIMER, PacketContext.SystemUpdateContext(player, 65537))
            PacketRepository.send(Encoders578.SET_INTERFACE_SETTINGS,
                PacketContext.AccessMaskContext(player, 0x12345678, 3, 0x7ffe, -1, -1))
            PacketWriteQueue.flush()
            assertArrayEquals(byteArrayOf(0, 1), session.getPacketsWithOpcode(ServerProt.UPDATE_REBOOT_TIMER).single().copyOf(2))
            assertArrayEquals(byteArrayOf(0, 3, 127, -2, -1, -1, 52, 18, 120, 86, -1, 127),
                session.getPacketsWithOpcode(ServerProt.SET_INTERFACE_SETTINGS).single().copyOf(12))
        }
    }

    @Test
    fun timerBarsUseDifferentPlayerAndNpcTransforms() {
        val progress = ProgressBar(90, 30, 1, true)
        assertEquals(0x805a, progress.packed)
        assertArrayEquals(byteArrayOf(-128, 90, -98, 127), serialize(PlayerFlags.Progress(), progress))
        assertArrayEquals(byteArrayOf(-128, -38, 98, 127), serialize(NPCFlags.Progress(), progress))
    }

    @Test
    fun healthBarUsesNonzeroRatioForLivingEntities() {
        assertEquals(0, healthBarRatio(0, 2000))
        assertEquals(0, healthBarRatio(1, 0))
        assertEquals(1, healthBarRatio(1, 2000))
        assertEquals(127, healthBarRatio(1000, 2000))
        assertEquals(255, healthBarRatio(2100, 2000))
    }

    @Test
    fun layeredSequencesPreserveMultipleEntriesAndClearSentinel() {
        assertArrayEquals(byteArrayOf(-76, 18, -125), serialize(PlayerFlags.Animate(), Animation(0x1234, 3)))
        assertArrayEquals(byteArrayOf(18, 52, 125), serialize(NPCFlags.Animate(), Animation(0x1234, 3)))
        assertArrayEquals(byteArrayOf(127, -1, -128), serialize(PlayerFlags.Animate(), Animation.RESET))
        assertArrayEquals(byteArrayOf(-1, -1, -128), serialize(NPCFlags.Animate(), Animation.RESET))
        val update = AnimationSequenceUpdate(listOf(LayeredSequence(0x1234, 3, 1), LayeredSequence(-1, 0, 0xfff)))
        assertArrayEquals(byteArrayOf(126, 0x34, 0x12, -3, 1, 0, -1, -1, 0, -1, 15),
            serialize(PlayerFlags.AnimationSequence(), update))
        assertArrayEquals(byteArrayOf(126, 0x12, -76, -3, 0, 1, -1, 127, 0, 15, -1),
            serialize(NPCFlags.AnimationSequence(), update))
    }

    @Test
    fun invalidMaskContextsAreRejectedBeforeSerialization() {
        assertThrows(IllegalArgumentException::class.java) { ProgressBar(0, 0, 0) }
        assertThrows(IllegalArgumentException::class.java) { ProgressBar(32768, 0, 0) }
        assertThrows(IllegalArgumentException::class.java) { LayeredSequence(65535, 0, 1) }
        assertThrows(IllegalArgumentException::class.java) { LayeredSequence(1, 0, 0) }
        assertThrows(IllegalArgumentException::class.java) { AnimationSequenceUpdate(emptyList()) }
    }
}
