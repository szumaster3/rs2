package content.global.activity.circus

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import core.ServerStore
import core.game.node.entity.player.Player
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.*

object CircusWeeklyEvent {

    @JvmStatic
    fun getStoreFile(): JsonObject = ServerStore.getArchive("weekly-circus-event")

    fun week(): Long = Math.floorDiv(LocalDate.now(ZoneOffset.UTC).toEpochDay() + 1, 7)

    fun currentLocationIndex(locationCount: Int): Int {
        val store = currentStore()
        val index = Math.floorMod(week(), locationCount.toLong()).toInt()
        if (!store.has("location")) store.addProperty("location", index)
        return store["location"].asInt.takeIf { it in 0 until locationCount } ?: index
    }

    fun hasStarted(player: Player, act: CircusActivityPlugin.Act): Boolean {
        val completed = currentStore().getAsJsonObject("performances")
        val mask = completed[player.username.lowercase(Locale.ROOT)]?.asInt ?: 0
        return mask and (1 shl act.ordinal) != 0
    }

    fun markStarted(player: Player, act: CircusActivityPlugin.Act) {
        val completed = currentStore().getAsJsonObject("performances")
        val username = player.username.lowercase(Locale.ROOT)
        val mask = completed[username]?.asInt ?: 0
        completed.addProperty(username, mask or (1 shl act.ordinal))
    }

    fun recordScore(entry: String) {
        val store = currentStore()
        val scores = JsonArray()
        scores.add(entry)
        store.getAsJsonArray("scores")?.take(49)?.forEach { scores.add(it) }
        store.add("scores", scores)
    }

    fun scores(): List<String> = currentStore().getAsJsonArray("scores")?.map { it.asString } ?: emptyList()

    private fun currentStore(): JsonObject {
        val store = getStoreFile()
        val currentWeek = week()
        if (store["week"]?.asLong != currentWeek) {
            store.addProperty("week", currentWeek)
            store.remove("location")
            store.add("performances", JsonObject())
        }
        if (!store.has("performances")) store.add("performances", JsonObject())
        return store
    }
}
