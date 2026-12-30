package content.minigame.great_orb_project.timer

import com.google.gson.JsonObject
import core.api.getWorldTicks
import core.game.node.entity.Entity
import core.game.system.timer.PersistTimer

/**
 * Persists the cooldown applied when a player abandons a Great Orb Project match.
 * The soft timer continues during delays and open interfaces.
 */
class AbandonPenaltyTimer(penalty: Int = 100) : PersistTimer(penalty, GOP_ABANDON, isSoft = true) {

    companion object {
        const val GOP_ABANDON = "gop_abandon"
    }

    /**
     * Saves the remaining duration, including a timer registered during logout.
     */
    override fun save(root: JsonObject, entity: Entity) {
        val remaining = nextExecution - getWorldTicks()

        if (remaining < 0) {
            root.addProperty("ticksLeft", runInterval)
        } else {
            root.addProperty("ticksLeft", remaining)
        }
    }

    override fun run(entity: Entity): Boolean = false
}
