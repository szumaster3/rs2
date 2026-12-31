package core.integration.community

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonParser
import com.sun.net.httpserver.HttpServer
import com.sun.net.httpserver.HttpExchange
import core.ServerConstants
import core.game.node.entity.player.Player
import core.game.node.entity.player.PlayerPlayTime
import core.game.node.entity.skill.Skills
import core.game.node.entity.player.link.quest.QuestRepository
import core.tools.SystemLogger.logAdventureLog
import java.net.InetSocketAddress
import java.net.URLDecoder
import java.nio.file.*
import java.time.Instant
import java.util.Locale
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.ExecutorService
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

object AdventurerLogService {
    private val gson = Gson()
    private val jsonFileLock = Any()
    private val savedProfiles = AtomicInteger()
    private var server: HttpServer? = null
    private var httpPool: ExecutorService? = null

    @Volatile
    private var writer: ExecutorService? = null
    private lateinit var store: Path
    private lateinit var site: Path
    private fun key(name: String): String? =
        name.trim().lowercase(Locale.ROOT).takeIf { it.matches(Regex("[a-z0-9 _-]{1,32}")) }

    @Synchronized
    fun start() {
        if (!ServerConstants.ADVENTURERS_LOG || server != null) return
        try {
            site = Paths.get(ServerConstants.ADVENTURERS_LOG_PATH).toRealPath()
            require(Files.isRegularFile(site.resolve("index.html")))
            store = Paths.get(requireNotNull(ServerConstants.STORE_PATH)).toAbsolutePath().normalize()
            Files.createDirectories(store.resolve("adventurers_log"))
            val port = ServerConstants.ADVENTURERS_LOG_PORT
            require(port in 1..65535)
            server = HttpServer.create(InetSocketAddress("127.0.0.1", port), 0)
            httpPool = Executors.newFixedThreadPool(2)
            val logWriter = Executors.newSingleThreadScheduledExecutor()
            writer = logWriter
            server!!.executor = httpPool
            server!!.createContext("/") { exchange ->
                try {
                    handle(exchange)
                } catch (e: Exception) {
                    runCatching { respond(exchange, 500, "text/plain", "Request failed".toByteArray()) }
                } finally {
                    exchange.close()
                }
            }
            server!!.start()
            savedProfiles.set(0)
            logAdventureLog("Started at http://127.0.0.1:$port")
            logWriter.scheduleAtFixedRate({
                logAdventureLog("Profile saves in the last 30 seconds: ${savedProfiles.getAndSet(0)}")
            }, 30, 30, TimeUnit.SECONDS)
        } catch (e: Exception) {
            stop()
            System.err.println("Adventurer's Log unavailable: ${e.message}")
        }
    }

    @Synchronized
    fun stop() {
        server?.stop(0); server = null
        httpPool?.shutdownNow(); httpPool = null
        val pending = writer; writer = null
        pending?.shutdown()
        pending?.awaitTermination(5, TimeUnit.SECONDS)
    }

    @JvmStatic
    fun enterWorld(player: Player) {
        if (player.isArtificial) return
        PlayerPlayTime.enterWorld(player)
        refreshProfile(player)
    }

    @JvmStatic
    fun tick(player: Player) {
        if (PlayerPlayTime.update(player)) refreshProfile(player)
    }

    @JvmStatic
    fun leaveWorld(player: Player) {
        if (PlayerPlayTime.leaveWorld(player)) refreshProfile(player)
    }

    fun record(player: Player, category: String, title: String, description: String) {
        val queue = writer ?: return
        if (player.isArtificial) return
        val name = key(player.name) ?: return
        val event = mapOf(
            "id" to UUID.randomUUID().toString(),
            "category" to category,
            "title" to title,
            "description" to description,
            "created" to Instant.now().toString()
        )
        refreshProfile(player)
        enqueue(queue) {
            val path = store.resolve("adventurers_log").resolve("$name.json")
            val events =
                if (Files.exists(path)) JsonParser.parseString(Files.readString(path)).asJsonArray else JsonArray()
            val updated = JsonArray()
            updated.add(gson.toJsonTree(event))
            for (i in 0 until minOf(events.size(), 199)) updated.add(events[i])
            atomic(path, gson.toJson(updated))
        }
    }

    private fun refreshProfile(player: Player) {
        val queue = writer ?: return
        val name = key(player.name) ?: return
        val skills = Skills.SKILL_NAME.mapIndexed { i, skill -> skill to player.skills.getStaticLevel(i) }.toMap()
        val questsByStage = QuestRepository.getQuests().values.groupBy {
            val stage = player.questRepository.getStage(it)
            if (stage >= 100) "completed" else if (stage > 0) "started" else "notStarted"
        }.mapValues { (_, entries) -> entries.map { it.name } }
        val quests = listOf("completed", "started", "notStarted").associateWith { questsByStage[it].orEmpty() }
        val hours = TimeUnit.MILLISECONDS.toHours(PlayerPlayTime.elapsedMillis(player))
        val profile = mapOf(
            "gender" to if (player.isMale) "Male" else "Female",
            "timePlayed" to "${hours / 24} days ${hours % 24} hours",
            "skills" to skills,
            "totalLevel" to skills.values.sum(),
            "totalXp" to Skills.SKILL_NAME.indices.sumOf { player.skills.getExperience(it) }.toLong(),
            "questPoints" to player.questRepository.points,
            "quests" to quests
        )
        enqueue(queue) {
            atomic(store.resolve("adventurers_log").resolve("$name.profile.json"), gson.toJson(profile))
            savedProfiles.incrementAndGet()
        }
    }

    private fun enqueue(queue: ExecutorService, save: () -> Unit) {
        runCatching {
            queue.execute {
                try {
                    save()
                } catch (e: Exception) {
                    System.err.println("Adventurer's Log save failed: ${e.message}")
                }
            }
        }.onFailure { System.err.println("Adventurer's Log queue failed: ${it.message}") }
    }

    private fun atomic(path: Path, data: String) {
        val temp = Files.createTempFile(path.parent, "log-", ".tmp")
        try {
            Files.writeString(temp, data)
            // On Windows an HTTP read can keep the destination open during the rename.
            synchronized(jsonFileLock) {
                Files.move(temp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            }
        } finally {
            Files.deleteIfExists(temp)
        }
    }

    private fun handle(x: HttpExchange) {
        if (x.requestMethod != "GET") {
            respond(x, 405, "text/plain", byteArrayOf()); return
        }
        val path = x.requestURI.path
        if (path.startsWith("/api/")) {
            val params = x.requestURI.rawQuery.orEmpty().split('&').mapNotNull {
                val pair = it.split('=', limit = 2)
                if (pair.size == 2) pair[0] to URLDecoder.decode(pair[1], "UTF-8") else null
            }.toMap()
            val name = key(params["player"].orEmpty())
            if (name == null) {
                respond(x, 400, "text/plain", byteArrayOf()); return
            }
            val dir = store.resolve("adventurers_log")
            when (path) {
                "/api/events" -> json(x, dir.resolve("$name.json"), "[]")
                "/api/profile" -> json(x, dir.resolve("$name.profile.json"), "{}")
                "/api/avatar" -> file(
                    x,
                    store.resolve("player_avatars"),
                    "$name/" + if (params["type"] == "body") "full.gif" else "chat.gif"
                )

                else -> respond(x, 404, "text/plain", byteArrayOf())
            }
        } else if (path == "/" || path == "/index.html") file(x, site, "index.html")
        else if (path.startsWith("/img/") || path.startsWith("/css/") || path.startsWith("/js/")) file(
            x, site, path.removePrefix("/")
        )
        else respond(x, 404, "text/plain", byteArrayOf())
    }

    private fun json(x: HttpExchange, path: Path, fallback: String) = respond(
        x,
        200,
        "application/json; charset=utf-8",
        synchronized(jsonFileLock) {
            if (Files.isRegularFile(path)) Files.readAllBytes(path) else fallback.toByteArray()
        }
    )

    private fun file(x: HttpExchange, root: Path, relative: String) {
        val path = root.resolve(relative).normalize()
        if (!path.startsWith(root) || !Files.isRegularFile(path) || !path.toRealPath().startsWith(root.toRealPath())) {
            respond(x, 404, "text/plain", byteArrayOf()); return
        }
        val type = when (path.fileName.toString().substringAfterLast('.').lowercase()) {
            "html" -> "text/html; charset=utf-8"; "css" -> "text/css"; "js" -> "application/javascript"
            "gif" -> "image/gif"; "png" -> "image/png"; "jpg", "jpeg" -> "image/jpeg"
            "ico" -> "image/vnd.microsoft.icon"; else -> "application/octet-stream"
        }
        respond(x, 200, type, Files.readAllBytes(path))
    }

    private fun respond(x: HttpExchange, status: Int, type: String, bytes: ByteArray) {
        x.responseHeaders.set("Content-Type", type)
        x.responseHeaders.set("Cache-Control", "no-store")
        x.responseHeaders.set("X-Content-Type-Options", "nosniff")
        x.sendResponseHeaders(status, bytes.size.toLong())
        x.responseBody.use { it.write(bytes) }
    }
}
