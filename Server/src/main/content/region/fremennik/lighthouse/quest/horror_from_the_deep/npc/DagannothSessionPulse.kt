package content.region.fremennik.lighthouse.quest.horror_from_the_deep.npc

import core.api.sendMessage
import core.game.system.task.Pulse

class DagannothSessionPulse(
    private val session: DagannothSession,
) : Pulse() {
    private var counter = 0

    override fun pulse(): Boolean {
        if (!session.isCurrent()) {
            session.close()
            return true
        }
        when (counter++) {
            0 -> sendMessage(session.player, "A horror from the ocean depths...")
            3 -> {
                session.start()
                return true
            }
        }
        return false
    }
}
