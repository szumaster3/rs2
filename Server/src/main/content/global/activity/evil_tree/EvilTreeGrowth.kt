package content.global.activity.evil_tree

import com.google.gson.JsonObject
import core.ServerStore.Companion.getInt
import core.game.world.GameWorld
import core.tools.minutesToTicks
import core.tools.secondsToTicks

internal class EvilTreeGrowth(private val data: JsonObject) {
    val stage get() = data.getInt("stage")
    var nurturers = JsonObject()
        private set
    val isSapling get() = stage in 0..2
    private val startedAt = GameWorld.ticks - stage.coerceIn(0, 5) * STAGE_TICKS
    private var nextGrowthAt = GameWorld.ticks + STAGE_TICKS
    var maturedAt = GameWorld.ticks
        private set

    fun minutesUntilMature(now: Int): Int {
        if (stage >= 5) return 0
        val remaining = nextGrowthAt + (4 - stage) * STAGE_TICKS
        val matureAt = maxOf(remaining, startedAt + MIN_GROWTH_TICKS)
        return ((matureAt - now + STAGE_TICKS - 1) / STAGE_TICKS).coerceIn(1, 5)
    }

    fun nurture(now: Int) {
        if (stage >= 5) return
        val deadline = nextGrowthAt
        if (now >= deadline) return
        nextGrowthAt = maxOf(now, deadline - secondsToTicks(15))
    }

    fun update(now: Int, onGrowth: (JsonObject) -> Unit) {
        while (stage < 5) {
            val deadline = nextGrowthAt
            // The final transition cannot be rushed below three minutes by a crowd.
            val at = if (stage == 4) maxOf(deadline, startedAt + MIN_GROWTH_TICKS) else deadline
            if (now < at) return
            onGrowth(nurturers)
            nurturers = JsonObject()
            data.addProperty("stage", stage + 1)
            if (stage == 5) {
                maturedAt = at
            } else {
                nextGrowthAt = at + STAGE_TICKS
            }
        }
    }

    private companion object {
        val STAGE_TICKS = minutesToTicks(1)
        val MIN_GROWTH_TICKS = minutesToTicks(3)
    }
}
