package core.net.amsc

import core.game.world.repository.Repository
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.ContactContext

/**
 * The management server state.
 *
 * @author Emperor
 */
enum class ManagementServerState(private val value: Int) {
    NOT_AVAILABLE(2),
    CONNECTING(1),
    AVAILABLE(2);

    fun set() {
        for (player in Repository.players) {
            PacketRepository.send(Encoders578.CONTACT_PACKETS, ContactContext(player, ContactContext.UPDATE_STATE_TYPE))
        }
    }

    fun value(): Int = value
}
