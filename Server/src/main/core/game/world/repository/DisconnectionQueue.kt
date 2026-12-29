package core.game.world.repository

import core.ServerConstants
import core.api.log
import core.game.node.entity.player.Player
import core.game.node.entity.player.info.login.PlayerSaver
import core.game.world.GameWorld
import core.tools.Log
import core.tools.secondsToTicks

/**
 * Handles disconnecting players queuing.
 *
 * @author Emperor, Ceikry
 */
class DisconnectionQueue {
    /**
     * The pending disconnections queue.
     */
    private val queue = HashMap<String, DisconnectionEntry?>()
    private val queueTimers = HashMap<String, Int>()

    /**
     * Updates all entries.
     */
    fun update() {
        if (queue.isEmpty() || GameWorld.ticks % 3 != 0) {
            return
        }
        //make a copy of current entries as to avoid concurrency exceptions
        val entries = ArrayList(queue.entries)

        //loop through entries and disconnect each
        entries.forEach {
            if (finish(it.value, false)) remove(it.key)
            else {
                //Make sure there's no room for the disconnection queue to stroke out and leave someone logged in for 10 years.
                queueTimers[it.key] = (queueTimers[it.key] ?: 0) + 3
                if ((queueTimers[it.key] ?: Int.MAX_VALUE) >= 1500) {
                    it.value?.player?.let { player ->
                        if (finish(it.value, true)) {
                            remove(it.key)
                            log(this::class.java, Log.WARN, "Force-clearing ${player.name} after 15 minutes in the disconnection queue.")
                        }
                    }
                }
            }
        }
    }

    /*
    fun update() {
        if (queue.isEmpty() || GameWorld.ticks % 3 != 0) {
            return
        }
        //make a copy of current entries as to avoid concurrency exceptions
        val entries = ArrayList(queue.entries)

        //loop through entries and disconnect each
        entries.forEach {
            if (ServerConstants.AFK_LOGOUT_DISABLED) {
                return@forEach
            }
            if(finish(it.value,false)) queue.remove(it.key)
            else {
                //Make sure there's no room for the disconnection queue to stroke out and leave someone logged in for 10 years.
                queueTimers[it.key] = (queueTimers[it.key] ?: 0) + 3
                val isValidAFKLogout = it.value?.player?.isAfkLogout == true
                val seconds = if (isValidAFKLogout) 30 else 5 * 60 //30 seconds for AFK logout, 5 minutes for normal logout
                val ticksNeeded = secondsToTicks(seconds)
                if ((queueTimers[it.key] ?: Int.MAX_VALUE) >= ticksNeeded) {
                    it.value?.player?.let { player ->
                        player.finishClear()
                        Repository.removePlayer(player)
                        remove(it.key)
                        log(this::class.java, Log.WARN, "Force-clearing ${it.key} after 15 minutes of being in the disconnection queue!")
                    }
                }
            }
        }
    }
    */


    fun isEmpty(): Boolean{
        return queue.isEmpty()
    }

    /**
     * Finishes a disconnection.
     * @param entry The entry.
     * @param force If finalization should be forced.
     */
    private fun finish(entry: DisconnectionEntry?, force: Boolean): Boolean {
        val player = entry!!.player
        if (!entry.cleaned) {
            if (!force && !player.allowRemoval()) return false
            player.packetDispatch.sendLogout()
            player.finishClear()
            try {
                if (player.communication.clan != null) player.communication.clan.leave(player, false)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            entry.cleaned = true
        }
        // Make the final snapshot visible to a new login before releasing the account.
        if (!player.isArtificial && !save(player, false)) return false
        Repository.removePlayer(player)
        log(this::class.java, Log.INFO, "Player cleared. Removed ${player.details.username}.")
        return true
    }

    /**
     * Gets a queued player.
     * @param name The player name.
     * @return The player instance.
     */
    operator fun get(name: String?): Player? {
        val entry = queue[name]
        return entry?.player
    }

    /**
     * Clears the queue.
     */
    fun clear() {
        for ((name, entry) in queue.toMap()) {
            if (finish(entry, true)) remove(name)
        }
    }

    @JvmOverloads
    fun add(player: Player, clear: Boolean = false) {
        if(queue[player.name] != null) return
        queue[player.name] = DisconnectionEntry(player, clear)
        log(this::class.java, Log.INFO, "Queueing ${player.name} for disconnection.")
    }

    operator fun contains(name: String?): Boolean {
        return queue.containsKey(name)
    }

    fun remove(name: String?) {
        queue.remove(name)
        queueTimers.remove(name)
    }

    internal data class DisconnectionEntry(val player: Player, var isClear: Boolean, var cleaned: Boolean = false)

    /**
     * Saves the player.
     * @param player The player to be saved.
     * @param sql If the sql database should be updated.
     */
    fun save(player: Player, sql: Boolean): Boolean {
        return try {
            PlayerSaver(player).save(immediate = false)
            true
        } catch (failure: Exception) {
            log(javaClass, Log.ERR, "Could not capture logout save for ${player.name}: ${failure.message}")
            false
        }
    }
}
