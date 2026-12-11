package core.net.event

import core.ServerConstants
import core.cache.misc.buffer.ByteBufferUtils
import core.game.world.GameWorld
import core.net.IoSession
import core.net.IoWriteEvent
import java.nio.ByteBuffer

/**
 * Handles game world registry writing events.
 *
 * @author Emperor
 */
class RegistryWriteEvent(session: IoSession, context: Any) : IoWriteEvent(session, context) {
    override fun write(session: IoSession, context: Any) {
        val buffer = ByteBuffer.allocate(128)
        val settings = GameWorld.settings!!
        buffer.put(settings.worldId.toByte())
        buffer.putInt(ServerConstants.REVISION)
        buffer.put(settings.countryIndex.toByte())
        buffer.put(if (settings.isMembers) 1 else 0)
        buffer.put(if (settings.isPvp) 1 else 0)
        buffer.put(if (settings.isQuickChat) 1 else 0)
        buffer.put(if (settings.isLootshare) 1 else 0)
        ByteBufferUtils.putString(settings.activity, buffer)
        buffer.put(CHECK.toByteArray(java.nio.charset.Charset.defaultCharset()))
        session.queue(buffer.flip())
    }

    companion object {
        private const val CHECK = "12x4578f5g45hrdjiofed59898"
    }
}
