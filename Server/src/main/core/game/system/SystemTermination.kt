package core.game.system

import core.Server
import core.ServerConstants
import core.ServerStore
import core.api.log
import core.game.node.entity.player.info.PlayerMonitor.flushRemainingEventsImmediately
import core.game.node.entity.player.info.login.PlayerSaveQueue
import core.game.world.GameWorld.majorUpdateWorker
import core.game.world.GameWorld.shutdownListeners
import core.game.world.GameWorld.worldPersists
import core.game.world.repository.Repository.disconnectionQueue
import core.game.world.repository.Repository.players
import core.integration.community.AdventurerLogService
import core.storage.WorldStorageProvider
import core.tools.Log
import java.io.File

/**
 * Manages server termination and data saving.
 * @author Emperor
 */
class SystemTermination {
    /**
     * Runs the termination sequence: stops networking, bots, saves players and world data.
     */
    fun terminate() {
        log(javaClass, Log.INFO, "Initializing termination sequence - do not shutdown!")
        try {
            log(javaClass, Log.INFO, "Shutting down networking...")
            Server.running = false
            Server.reactor?.terminate()
            log(javaClass, Log.INFO, "Stopping all pulses...")
            majorUpdateWorker.stop()
            core.game.bots.AIRepository.clearAllBots()
            // Save players
            for (p in players) {
                try {
                    if (p != null && !p.isArtificial) {
                        p.details.save()
                        p.clear()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            // Shutdown listeners
            shutdownListeners.forEach { it.shutdown() }
            flushRemainingEventsImmediately()
            // Save world data
            var serverStore: ServerStore? = null
            for (wld in worldPersists) {
                if (wld is ServerStore) {
                    serverStore = wld
                } else {
                    wld.save()
                }
            }
            serverStore?.save()
            // Save to disk
            ServerConstants.DATA_PATH?.let { save(it) } ?: disconnectionQueue.clear()
        } catch (e: Throwable) {
            e.printStackTrace()
            return
        } finally {
            try {
                PlayerSaveQueue.flush()
                check(disconnectionQueue.isEmpty()) { "Some player saves could not be captured during shutdown." }
            } finally {
                AdventurerLogService.stop()
                WorldStorageProvider.stop()
            }
        }
        log(javaClass, Log.INFO, "Server successfully terminated!")
    }

    /**
     * Saves data to the specified directory and processes disconnection queue.
     * @param directory Path to save data.
     */
    fun save(directory: String) {
        val file = File(directory)
        log(javaClass, Log.INFO, "Saving data [dir=${file.absolutePath}]...")

        if (!file.isDirectory) {
            file.mkdirs()
        }
        Server.reactor?.terminate()
        val start = System.currentTimeMillis()
        while (!disconnectionQueue.isEmpty() &&
            System.currentTimeMillis() - start < 5000L)
        {
            disconnectionQueue.update()
            try {
                Thread.sleep(100)
            } catch (_: Exception) {
            }
        }
        disconnectionQueue.update()
        disconnectionQueue.clear()
    }
}
