package content.global.activity.eviltree

import com.google.gson.JsonObject
import core.ServerStore.Companion.getInt
import core.ServerStore.Companion.getLong

internal class EvilTreeGrowth(private val data: JsonObject) {
    val stage get() = data.getInt("stage")
    val isSapling get() = stage in 0..2

    fun minutesUntilMature(now: Long): Int {
        if (stage >= 5) return 0
        val remaining = data.getLong("nextGrowthAt") + (4 - stage) * STAGE_MS
        val matureAt = maxOf(remaining, data.getLong("eventId") + MIN_GROWTH_MS)
        return ((matureAt - now + STAGE_MS - 1) / STAGE_MS).toInt().coerceIn(1, 5)
    }

    fun start(now: Long) {
        data.addProperty("eventId", now)
        data.addProperty("nextGrowthAt", now + STAGE_MS)
    }

    fun nurture(now: Long) {
        if (stage >= 5) return
        val deadline = data.getLong("nextGrowthAt")
        if (now >= deadline) return
        data.addProperty("nextGrowthAt", maxOf(now, deadline - 15_000L))
    }

    fun update(now: Long, onGrowth: (JsonObject) -> Unit) {
        while (stage < 5) {
            val deadline = data.getLong("nextGrowthAt")
            // The final transition cannot be rushed below three minutes by a crowd.
            val at = if (stage == 4) maxOf(deadline, data.getLong("eventId") + MIN_GROWTH_MS) else deadline
            if (now < at) return
            data.getAsJsonObject("nurturers")?.let(onGrowth)
            data.remove("nurturers")
            data.addProperty("stage", stage + 1)
            if (stage == 5) {
                data.remove("nextGrowthAt")
                data.addProperty("maturedAt", at)
                data.addProperty("lastDamageAt", at)
            } else {
                data.addProperty("nextGrowthAt", at + STAGE_MS)
            }
        }
    }

    private companion object {
        const val STAGE_MS = 60_000L
        const val MIN_GROWTH_MS = 180_000L
    }
}
