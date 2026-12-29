package core.game.node.entity.player.info.login

import java.nio.charset.Charset
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.logging.Level
import java.util.logging.Logger

/**
 * Serializes disk writes and keeps the latest complete save for each player available during login.
 */
internal object PlayerSaveQueue {
    private class Snapshot(val json: String)

    private val pending = ConcurrentHashMap<Path, Snapshot>()
    private val logger = Logger.getLogger(PlayerSaveQueue::class.java.name)
    private val writer = Executors.newSingleThreadScheduledExecutor { task ->
        Thread(task, "Player save writer").apply { isDaemon = true }
    }

    /**
     * Queues an immutable snapshot, replacing any older pending save for the same file.
     *
     * @param path The player's save file.
     * @param json The complete player state captured on the game thread.
     */
    fun enqueue(path: Path, json: String) {
        if (pending.put(path, Snapshot(json)) == null) writer.execute { drain(path) }
    }

    private fun drain(path: Path) {
        val snapshot = pending[path] ?: return
        try {
            if (!write(path, snapshot)) writer.execute { drain(path) }
        } catch (failure: Exception) {
            logger.log(Level.SEVERE, "Could not save $path. Retrying in 10 seconds.", failure)
            writer.schedule({ drain(path) }, 10, TimeUnit.SECONDS)
        }
    }

    private fun write(path: Path, snapshot: Snapshot): Boolean {
        val directory = Files.createDirectories(path.toAbsolutePath().parent)
        val temp = Files.createTempFile(directory, ".player-", ".tmp")
        try {
            Files.writeString(temp, snapshot.json, Charset.defaultCharset())
            Files.move(temp, path, ATOMIC_MOVE, REPLACE_EXISTING)
            return pending.remove(path, snapshot)
        } finally {
            Files.deleteIfExists(temp)
        }
    }

    /**
     * Reads the latest queued save or the last completed file.
     *
     * @param path The player's save file.
     * @return The saved JSON, or null for a new player.
     */
    fun read(path: Path): String? =
        pending[path]?.json ?: if (Files.notExists(path)) null else Files.readString(path, Charset.defaultCharset())

    /**
     * Waits for queued writes and retries outstanding saves before shutdown or an explicit save.
     *
     * @param path The file to flush, or null to flush every pending player.
     */
    fun flush(path: Path? = null) {
        writer.submit {
            val paths = if (path == null) pending.keys.toList() else listOf(path)
            var error: Exception? = null
            for (file in paths) {
                val snapshot = pending[file] ?: continue
                try {
                    write(file, snapshot)
                } catch (failure: Exception) {
                    logger.log(Level.SEVERE, "Could not flush $file", failure)
                    error = failure
                }
            }
            error?.let { throw it }
        }.get()
    }
}
