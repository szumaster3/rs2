package content.global.activity.eviltree

import com.google.gson.JsonObject
import core.ServerStore.Companion.getInt
import core.ServerStore.Companion.getLong

internal class EvilTreeGrowth(private val data: JsonObject) {
    val stage get() = data.getInt("stage")
    val isSapling get() = stage in 0..2

    fun minutesUntilMature(now: Long): Int {
        if (stage >= 5) return 0
        val remaining = data.getLong("advance") + (4 - stage) * STAGE_MS
        val matureAt = maxOf(remaining, data.getLong("id") + MIN_GROWTH_MS)
        return ((matureAt - now + STAGE_MS - 1) / STAGE_MS).toInt().coerceIn(1, 5)
    }

    fun start(now: Long) {
        data.addProperty("id", now)
        data.addProperty("advance", now + STAGE_MS)
    }

    fun nurture(now: Long) {
        if (stage >= 5) return
        val deadline = data.getLong("advance")
        if (now >= deadline) return
        data.addProperty("advance", maxOf(now, deadline - 15_000L))
    }

    fun update(now: Long, onGrowth: (JsonObject) -> Unit) {
        while (stage < 5) {
            val deadline = data.getLong("advance")
            // The final transition cannot be rushed below three minutes by a crowd.
            val at = if (stage == 4) maxOf(deadline, data.getLong("id") + MIN_GROWTH_MS) else deadline
            if (now < at) return
            data.getAsJsonObject("helpers")?.let(onGrowth)
            data.remove("helpers")
            data.addProperty("stage", stage + 1)
            if (stage == 5) {
                data.remove("advance")
                data.addProperty("mature", at)
                data.addProperty("burn", at)
            } else {
                data.addProperty("advance", at + STAGE_MS)
            }
        }
    }

    private companion object {
        const val STAGE_MS = 60_000L
        const val MIN_GROWTH_MS = 180_000L
    }
}
