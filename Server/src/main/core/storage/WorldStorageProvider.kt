package core.storage

import core.ServerConstants
import core.api.log
import core.auth.Auth
import core.game.world.GameWorld
import core.game.world.repository.Repository
import core.net.lobby.WorldList
import core.tools.Log
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit

/**
 * Publishes the local world's information to SQL independently of the game loop.
 */
object WorldStorageProvider {
    private const val HEARTBEAT_SECONDS = 30L
    private const val SQL_TIMEOUT_MILLIS = 3000
    private const val SHUTDOWN_TIMEOUT_SECONDS = 12L
    private const val UPSERT_WORLD =
        "INSERT INTO worlds (world, ip, players, country, member, revision, lastResponse) " +
            "VALUES (?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP) ON DUPLICATE KEY UPDATE " +
            "ip = VALUES(ip), players = VALUES(players), country = VALUES(country), " +
            "member = VALUES(member), revision = VALUES(revision), lastResponse = CURRENT_TIMESTAMP"

    private var executor: ScheduledExecutorService? = null
    private var heartbeat: ScheduledFuture<*>? = null
    private var registration: Registration? = null

    @Synchronized
    fun start() {
        if (!ServerConstants.PERSIST_ACCOUNTS || executor != null) return
        val storage = Auth.storageProvider as? SQLStorageProvider ?: return
        val settings = GameWorld.settings ?: return
        val world = Registration(storage, settings.worldId, settings.countryIndex, settings.isMembers, ServerConstants.REVISION)
        val worker = Executors.newSingleThreadScheduledExecutor { task ->
            Thread(task, "WorldStorageProvider").apply { isDaemon = true }
        }
        registration = world
        executor = worker
        heartbeat = worker.scheduleWithFixedDelay({
            publish(world)
        }, 0, HEARTBEAT_SECONDS, TimeUnit.SECONDS)
    }

    @Synchronized
    fun stop() {
        val worker = executor ?: return
        val world = registration ?: return
        // The final write is queued behind any in-flight heartbeat, never before it.
        heartbeat?.cancel(false)
        worker.execute { publish(world, 0) }
        worker.shutdown()
        try {
            if (!worker.awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                log(javaClass, Log.WARN, "Timed out while clearing world ${world.id} in SQL.")
                worker.shutdownNow()
            }
        } catch (e: InterruptedException) {
            worker.shutdownNow()
            Thread.currentThread().interrupt()
            log(javaClass, Log.WARN, "Interrupted while clearing world ${world.id} in SQL.")
        } finally {
            heartbeat = null
            registration = null
            executor = null
        }
    }

    private fun onlinePlayerCount(): Int = Repository.players.count { it != null && !it.isArtificial }

    private fun publish(world: Registration, players: Int? = null) {
        try {
            val count = players ?: onlinePlayerCount()
            world.storage.getConnection(SQL_TIMEOUT_MILLIS).use { connection ->
                connection.prepareStatement(UPSERT_WORLD).use { statement ->
                    statement.queryTimeout = SQL_TIMEOUT_MILLIS / 1000
                    statement.setInt(1, world.id)
                    statement.setString(2, WorldList.LOCAL_WORLD_ADDRESS)
                    statement.setInt(3, count)
                    statement.setInt(4, world.country)
                    statement.setInt(5, if (world.members) 1 else 0)
                    statement.setInt(6, world.revision)
                    statement.executeUpdate()
                }
            }
        } catch (e: Exception) {
            log(javaClass, Log.WARN, "Could not synchronize world ${world.id} with SQL: ${e.message}")
        }
    }

    private data class Registration(
        val storage: SQLStorageProvider,
        val id: Int,
        val country: Int,
        val members: Boolean,
        val revision: Int,
    )
}
