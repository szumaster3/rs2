package core.game.system.config

import com.moandjiezana.toml.Toml
import core.ServerConstants
import core.api.log
import core.api.parseEnumEntry
import core.game.world.GameSettings
import core.game.world.GameWorld
import core.game.world.map.Location
import core.tools.Log
import core.tools.LogLevel
import core.tools.mysql.Database
import java.io.File
import java.net.URL
import kotlin.system.exitProcess

/**
 * Singleton object responsible for parsing the server configuration.
 * @author Ceikry
 */
object ServerConfigParser {
    /**
     * The configuration file as a [File] object after parsing the path.
     */
    var confFile: File? = null

    /**
     * The parsed TOML data from the configuration file.
     */
    var tomlData: Toml? = null

    /**
     * Parses the configuration from a file system path.
     *
     * @param path the file path of the configuration file to parse.
     */
    fun parse(path: String) {
        confFile = File(parsePath(path))
        parseFromFile(confFile)
    }

    /**
     * Parses the configuration from a URL pointing to a TOML file.
     *
     * @param path the URL of the configuration file to parse.
     */
    fun parse(path: URL?) {
        confFile = File(path!!.toURI())
        parseFromFile(confFile)
    }

    /**
     * Parses the configuration from the given [confFile].
     *
     * @param confFile the configuration file to parse.
     */
    private fun parseFromFile(confFile: File?) {
        if (!confFile!!.canonicalFile.exists()) {
            log(this::class.java, Log.ERR, "${confFile.canonicalFile} does not exist.")
            exitProcess(0)
        } else {
            try {
                tomlData = Toml().read(confFile)
                parseServerSettings()
                parseGameSettings()
                val jvmString = System.getProperty("java.version")
                if (jvmString.startsWith("1.")) {
                    ServerConstants.JAVA_VERSION = jvmString.substring(2, 3).toInt()
                } else if (!jvmString.startsWith("1.")) {
                    ServerConstants.JAVA_VERSION = jvmString.substring(0, 2).toInt()
                } else if (!jvmString.contains(".")) {
                    ServerConstants.JAVA_VERSION = jvmString.toInt()
                }
                log(
                    this::class.java,
                    Log.FINE,
                    "It seems we are in a Java ${ServerConstants.JAVA_VERSION} environment.",
                )
            } catch (e: java.lang.IllegalStateException) {
                log(this::class.java, Log.ERR, "Passed config file is not a TOML file. Path: ${confFile.canonicalPath}")
                log(this::class.java, Log.ERR, "Exception received: $e")
                exitProcess(0)
            }
        }
    }

    /**
     * Parses game settings from the loaded TOML data initializing
     * [GameWorld.settings] with the configured parameters.
     */
    private fun parseGameSettings() {
        tomlData ?: return
        val data = tomlData!!

        GameWorld.settings =
            GameSettings(
                name = ServerConstants.SERVER_NAME,
                isBeta = data.getBoolean("world.debug"),
                isDevMode = data.getBoolean("world.dev"),
                worldId = data.getString("world.world_id").toInt(),
                countryIndex = data.getString("world.country_id").toInt(),
                activity = data.getString("world.activity"),
                isMembers = data.getBoolean("world.members"),
                isPvp = data.getBoolean("world.pvp"),
                isQuickChat = false,
                isLootshare = false,
                msAddress = data.getString("server.msip"),
                default_xp_rate = data.getDouble("world.default_xp_rate"),
                enable_default_clan = data.getBoolean("world.enable_default_clan"),
                enable_bots = data.getBoolean("world.enable_bots"),
                autostock_ge = data.getBoolean("world.autostock_ge"),
                allow_token_purchase = data.getBoolean("world.allow_token_purchase"),
                enabled_botting = data.getBoolean("world.enable_botting"),
                wild_pvp_enabled = data.getBoolean("world.wild_pvp_enabled"),
                jad_practice_enabled = data.getBoolean("world.jad_practice_enabled"),
                ge_announcement_limit = data.getLong("world.ge_announcement_limit", 500L).toInt(),
                enable_castle_wars = data.getBoolean("world.enable_castle_wars", false),
                message_model = runCatching { data.getString("world.motw_identifier", "0").toIntOrNull() ?: 0 }
                    .getOrElse { runCatching { data.getLong("world.motw_identifier", 0L).toString().toIntOrNull() ?: 0 }.getOrDefault(0) },
                message_string = data.getString("world.motw_text", "").replace("@name", ServerConstants.SERVER_NAME),
                max_adv_bots = data.getLong("world.max_adv_bots", 50L).coerceIn(0L, 200L).toInt(),
                enable_doubling_money_scammers = data.getBoolean("world.enable_doubling_money_scammers", false),
            )
    }

    /**
     * Parses server-wide configuration settings from the loaded TOML data
     * and initializes the relevant constants in [ServerConstants].
     */
    private fun parseServerSettings() {
        tomlData ?: return
        val data = tomlData!!

        ServerConstants.DATA_PATH = data.getString("paths.data_path")
        ServerConstants.WRITE_LOGS = data.getBoolean("server.write_logs")
        ServerConstants.DATABASE_NAME = data.getString("database.database_name")
        ServerConstants.DATABASE_USER = data.getString("database.database_username")
        ServerConstants.DATABASE_PASS = data.getString("database.database_password")
        ServerConstants.DATABASE_ADDRESS = data.getString("database.database_address")
        ServerConstants.DATABASE_PORT = data.getString("database.database_port")
        ServerConstants.DATABASE =
            Database(
                ServerConstants.DATABASE_ADDRESS + ":" + ServerConstants.DATABASE_PORT,
                ServerConstants.DATABASE_NAME!!,
                ServerConstants.DATABASE_USER!!,
                ServerConstants.DATABASE_PASS!!,
            )
        ServerConstants.CACHE_PATH = data.getPath("paths.cache_path")
        ServerConstants.CONFIG_PATH = data.getPath("paths.configs_path")
        ServerConstants.PLAYER_SAVE_PATH = data.getPath("paths.save_path")
        ServerConstants.STORE_PATH = data.getPath("paths.store_path")
        ServerConstants.RDT_DATA_PATH = data.getPath("paths.rare_drop_table_path")
        ServerConstants.OBJECT_PARSER_PATH = data.getPath("paths.object_parser_path")
        ServerConstants.LOGS_PATH = data.getPath("paths.logs_path")
        ServerConstants.SERVER_NAME = data.getPath("world.name")
        ServerConstants.BOT_DATA_PATH = data.getPath("paths.bot_data")
        ServerConstants.MS_SECRET_KEY = data.getString("server.secret_key")
        ServerConstants.HOME_LOCATION = parseLocation(data.getString("world.home_location"))
        ServerConstants.START_LOCATION = parseLocation(data.getString("world.new_player_location"))
        ServerConstants.DAILY_RESTART = data.getBoolean("world.daily_restart")
        ServerConstants.LOG_CUTSCENE = data.getBoolean("world.verbose_cutscene", false)
        ServerConstants.GRAND_EXCHANGE_DATA_PATH = data.getPath("paths.eco_data")
        ServerConstants.CELEDT_DATA_PATH = data.getPath("paths.cele_drop_table_path")
        ServerConstants.USDT_DATA_PATH = data.getPath("paths.uncommon_seed_drop_table_path")
        ServerConstants.HDT_DATA_PATH = data.getPath("paths.herb_drop_table_path")
        ServerConstants.GDT_DATA_PATH = data.getPath("paths.gem_drop_table_path")
        ServerConstants.RSDT_DATA_PATH = data.getPath("paths.rare_seed_drop_table_path")
        ServerConstants.ASDT_DATA_PATH = data.getPath("paths.allotment_seed_drop_table_path")
        ServerConstants.SERVER_GE_NAME = data.getString("world.name_ge") ?: ServerConstants.SERVER_NAME
        ServerConstants.BOTS_INFLUENCE_PRICE_INDEX = data.getBoolean("world.bots_influence_ge_price", true)
        ServerConstants.PRELOAD_MAP = data.getBoolean("server.preload_map", false)
        ServerConstants.REVENANT_POPULATION = data.getLong("world.revenant_population", 30L).toInt()
        ServerConstants.BANK_BOOTH_QUICK_OPEN = data.getBoolean("world.bank_booth_quick_open", false)
        ServerConstants.BANK_BOOTH_NOTE_ENABLED = data.getBoolean("world.bank_booth_note_enabled", true)
        ServerConstants.DISCORD_GE_WEBHOOK = data.getString("integrations.discord_ge_webhook", "")
        ServerConstants.WATCHDOG_ENABLED = data.getBoolean("server.watchdog_enabled", true)
        ServerConstants.I_AM_A_CHEATER = data.getBoolean("world.i_want_to_cheat", false)
        ServerConstants.USE_AUTH = data.getBoolean("server.use_auth", true)
        ServerConstants.PERSIST_ACCOUNTS = data.getBoolean("server.persist_accounts", true)
        ServerConstants.DAILY_ACCOUNT_LIMIT = data.getLong("server.daily_accounts_per_ip", 3L).toInt()
        ServerConstants.DISCORD_MOD_WEBHOOK = data.getString("integrations.discord_moderation_webhook", "")
        ServerConstants.NOAUTH_DEFAULT_ADMIN = data.getBoolean("server.noauth_default_admin", false)
        ServerConstants.DISCORD_OPENRSC_HOOK = data.getString("integrations.openrsc_integration_webhook", "")
        ServerConstants.ENABLE_GLOBALCHAT = data.getBoolean("world.enable_globalchat", true)
        ServerConstants.MAX_PATHFIND_DISTANCE = data.getLong("server.max_pathfind_dist", 25L).toInt()
        ServerConstants.PLAYER_STOCK_CLEAR_INTERVAL = data.getLong("world.playerstock_clear_mins", 180L).toInt()
        ServerConstants.PLAYER_STOCK_RECIRCULATE = data.getBoolean("world.playerstock_bot_offers", true)
        ServerConstants.BOTSTOCK_LIMIT = data.getLong("world.botstock_limit", 5000L).toInt()
        ServerConstants.BETTER_AGILITY_PYRAMID_GP = data.getBoolean("world.better_agility_pyramid_gp", true)
        ServerConstants.GRAFANA_PATH = data.getPath("integrations.grafana_log_path")
        ServerConstants.GRAFANA_LOGGING = data.getBoolean("integrations.grafana_logging", false)
        ServerConstants.GRAFANA_TTL_DAYS = data.getLong("integrations.grafana_log_ttl_days", 7L).toInt()
        ServerConstants.BETTER_DFS = data.getBoolean("world.better_dfs", true)
        ServerConstants.HOLIDAY_EVENT_RANDOMS = data.getBoolean("world.holiday_event_randoms", true)
        ServerConstants.FORCE_HALLOWEEN_EVENTS = data.getBoolean("world.force_halloween_randoms", false)
        ServerConstants.FORCE_CHRISTMAS_EVENTS = data.getBoolean("world.force_christmas_randoms", false)
        ServerConstants.FORCE_EASTER_EVENTS = data.getBoolean("world.force_easter_randoms", false)
        ServerConstants.RUNECRAFTING_FORMULA_REVISION = data.getLong("world.runecrafting_formula_revision", 581).toInt()
        ServerConstants.CONNECTIVITY_CHECK_URL = data.getString("server.connectivity_check_url", "https://google.com")
        ServerConstants.CONNECTIVITY_TIMEOUT = data.getLong("server.connectivity_timeout", 500L).toInt()

        val logLevel = data.getString("server.log_level", "VERBOSE").uppercase()
        ServerConstants.LOG_LEVEL = parseEnumEntry<LogLevel>(logLevel) ?: LogLevel.VERBOSE
    }

    /**
     * Get a file path string from the TOML data,
     * normalized to absolute path if it starts with "./".
     *
     * @param path the key for the file path property
     * @return the normalized absolute path as a string
     */
    private fun Toml.getPath(key: String): String {
        try {
            return parsePath(getString(key, "@data/").replace("@data", ServerConstants.DATA_PATH!!))
        } catch (e: Exception) {
            log(this::class.java, Log.ERR, "Error parsing key: $key")
            exitProcess(0)
        }
    }

    /**
     * Parses a location from the format "x,y,z"
     * @param locString The string to parse
     * @return Location
     * @author Ceikry
     */
    @JvmStatic
    fun parseLocation(locString: String): Location {
        val locTokens = locString.split(",").map { it.toInt() }
        return Location(locTokens[0], locTokens[1], locTokens[2])
    }

    /**
     * Parses a location string of the form "x,y,z" into a [Location] object.
     * @param pathString The string to parse
     * @return a String with the proper file separators for the current OS.
     * @author Ceikry
     */

    @JvmStatic
    fun parsePath(pathString: String): String {
        var pathTokens: List<String>? = null
        if (pathString.contains("/")) {
            pathTokens = pathString.split("/")
        } else if (pathString.contains("\\")) {
            pathTokens = pathString.split("\\")
        }

        pathTokens ?: return pathString /*
                                         * return the initial pathString
                                         * if path does not contain file
                                         * separators.
                                         */
        var pathProduct = ""
        for (token in pathTokens) {
            if (token != "") {
                pathProduct += "$token${File.separator}"
            }
        }

        return pathProduct
    }
}
