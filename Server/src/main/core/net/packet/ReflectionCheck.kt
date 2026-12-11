package core.net.packet

import core.api.log
import core.game.node.entity.player.Player
import core.tools.Log
import java.lang.reflect.Modifier
import java.security.SecureRandom
import java.util.Collections
import java.util.WeakHashMap

/**
 * Server side of the client's ReflectionCheck.
 *
 * Only the read-only "field modifiers" operation (type 2) is used.
 */
object ReflectionCheck {
    private const val FIELD_MODIFIERS = 2
    private const val CLASS_NAME = "ReflectionCheck"
    private const val FIELD_NAME = "queue"
    private const val EXPECTED = Modifier.PUBLIC or Modifier.STATIC

    private val random = SecureRandom()
    private val pending = Collections.synchronizedMap(WeakHashMap<Player, Int>())

    fun send(player: Player) {
        val session = player.session ?: return
        if (!session.isActive || player.isArtificial) return

        val id = random.nextInt()
        pending[player] = id
        session.write(
            IoBuffer(ServerProt.REFLECTION_CHEAT_CHECK, PacketHeader.SHORT)
                .put(1)
                .putInt(id)
                .put(FIELD_MODIFIERS)
                .putString(CLASS_NAME)
                .putString(FIELD_NAME)
        )
    }

    /**
     * [buffer] holds the whole reply; its trailing CRC32 must already be verified.
     */
    fun receive(player: Player, buffer: IoBuffer) {
        val id = buffer.int
        val expectedId = pending[player]
        if (expectedId == null || expectedId != id) {
            log(this::class.java, Log.WARN, "Unsolicited reflection reply from ${player.name}")
            return
        }
        pending.remove(player)

        val status = buffer.get()
        val value = if (status == 0 && buffer.remaining() >= 8) buffer.int else null
        if (value != EXPECTED) {
            log(this::class.java, Log.WARN, "Reflection check failed for ${player.name}: status=$status, value=$value")
        }
    }
}
