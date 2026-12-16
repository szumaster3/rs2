package core.net.lobby

import core.game.world.GameWorld
import core.net.IoSession
import core.tools.CP1252
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.util.zip.CRC32

/**
 * Handles the world list.
 * @author Emperor
 */
object WorldList {
    const val SUCCESS = 0
    const val REJECT = 1
    private const val PROTOCOL_VERSION = 1
    internal const val LOCAL_WORLD_ADDRESS = "127.0.0.1"
    const val CONTINENT_OCEANIA = "Oceania"
    const val CONTINENT_EUROPE = "Europe"
    const val CONTINENT_AMERICAS = "Americas"
    const val COUNTRY_USA = "United States"
    const val COUNTRY_AUSTRIA = "Austria"
    const val COUNTRY_AUSTRALIA = "Australia"
    const val COUNTRY_GERMANY = "Germany"
    const val COUNTRY_BRAZIL = "Brazil"
    const val COUNTRY_CANADA = "Canada"
    const val COUNTRY_SWITZERLAND = "Switzerland"
    const val COUNTRY_CHINA = "China"
    const val COUNTRY_DENMARK = "Denmark"
    const val COUNTRY_FINLAND = "Finland"
    const val COUNTRY_FRANCE = "France"
    const val COUNTRY_UK = "United Kingdom"
    const val COUNTRY_IRELAND = "Ireland"
    const val COUNTRY_INDIA = "India"
    const val COUNTRY_MEXICO = "Mexico"
    const val COUNTRY_NETHERLANDS = "Netherlands"
    const val COUNTRY_NORWAY = "Norway"
    const val COUNTRY_NEW_ZEALAND = "New Zealand"
    const val COUNTRY_PORTUGAL = "Portugal"
    const val COUNTRY_SWEDEN = "Sweden"
    const val COUNTRY_BELGIUM = "Belgium"
    const val COUNTRY_FLAG_USA = 225
    const val COUNTRY_FLAG_AUSTRIA = 15
    const val COUNTRY_FLAG_AUSTRALIA = 16
    const val COUNTRY_FLAG_GERMANY = 22
    const val COUNTRY_FLAG_BRAZIL = 31
    const val COUNTRY_FLAG_CANADA = 38
    const val COUNTRY_FLAG_SWITZERLAND = 43
    const val COUNTRY_FLAG_CHINA = 48
    const val COUNTRY_FLAG_DENMARK = 58
    const val COUNTRY_FLAG_FINLAND = 69
    const val COUNTRY_FLAG_FRANCE = 74
    const val COUNTRY_FLAG_UK = 77
    const val COUNTRY_FLAG_IRELAND = 101
    const val COUNTRY_FLAG_INDIA = 103
    const val COUNTRY_FLAG_MEXICO = 152
    const val COUNTRY_FLAG_NETHERLANDS = 161
    const val COUNTRY_FLAG_NORWAY = 162
    const val COUNTRY_FLAG_NEW_ZEALAND = 166
    const val COUNTRY_FLAG_PORTUGAL = 179
    const val COUNTRY_FLAG_SWEDEN = 191
    const val COUNTRY_FLAG_BELGIUM = 0
    const val FLAG_NON_MEMBERS = 0
    const val FLAG_MEMBERS = 0x1
    const val FLAG_QUICK_CHAT = 0x2
    const val FLAG_PVP = 0x4
    const val FLAG_LOOTSHARE = 0x8
    const val FLAG_DEDICATED_ACTIVITY = 0x10
    const val FLAG_HIGHLIGHT = FLAG_DEDICATED_ACTIVITY

    @JvmField
    val THEMED_WORLDS = arrayOf(
        "Trade - F2P",
        "Trade - Members",
        "Barbarian Assault",
        "Castle Wars",
        "Running - Air Runes",
        "Bounty Hunter",
        "Fist of Guthix",
        "House Parties",
        "Running - Nature Runes",
        "Role-Playing Server",
        "Burthorpe Games Room",
        "Vinesweeper",
        "High Lvl Duel - Tournaments",
        "Blast Furnace",
        "Great Orb Project",
        "Running - Law Runes",
        "Pest Control",
        "Runecrafting - ZMI Altar",
        "Shades of Mort'ton",
        "Tzhaar Fight Pits",
        "Duel - Tournaments",
        "Group Questing",
        "Falador Party Room",
        "Trouble Brewing",
        "Fishing Trawler",
        "Duel - Staked/Friendly",
        "Rat Pits"
    )

    private val worlds = ArrayList<WorldDefinition>()

    init {
        val settings = GameWorld.settings
        val id = settings?.worldId?.takeIf { it in 1..32767 } ?: 1
        val country = settings?.countryIndex?.takeIf { it in 0..32767 } ?: COUNTRY_FLAG_SWEDEN
        val flags = if (settings == null) FLAG_MEMBERS or FLAG_LOOTSHARE else {
            (if (settings.isMembers) FLAG_MEMBERS else 0) or
                (if (settings.isQuickChat) FLAG_QUICK_CHAT else 0) or
                (if (settings.isPvp) FLAG_PVP else 0) or
                (if (settings.isLootshare) FLAG_LOOTSHARE else 0)
        }
        addWorld(WorldDefinition(id, 0, flags, settings?.activity.orEmpty(), LOCAL_WORLD_ADDRESS, countryName(country), country))
    }

    private fun countryName(flag: Int): String = when (flag) {
        COUNTRY_FLAG_USA -> COUNTRY_USA
        COUNTRY_FLAG_AUSTRIA -> COUNTRY_AUSTRIA
        COUNTRY_FLAG_AUSTRALIA -> COUNTRY_AUSTRALIA
        COUNTRY_FLAG_GERMANY -> COUNTRY_GERMANY
        COUNTRY_FLAG_BRAZIL -> COUNTRY_BRAZIL
        COUNTRY_FLAG_CANADA -> COUNTRY_CANADA
        COUNTRY_FLAG_SWITZERLAND -> COUNTRY_SWITZERLAND
        COUNTRY_FLAG_CHINA -> COUNTRY_CHINA
        COUNTRY_FLAG_DENMARK -> COUNTRY_DENMARK
        COUNTRY_FLAG_FINLAND -> COUNTRY_FINLAND
        COUNTRY_FLAG_FRANCE -> COUNTRY_FRANCE
        COUNTRY_FLAG_UK -> COUNTRY_UK
        COUNTRY_FLAG_IRELAND -> COUNTRY_IRELAND
        COUNTRY_FLAG_INDIA -> COUNTRY_INDIA
        COUNTRY_FLAG_MEXICO -> COUNTRY_MEXICO
        COUNTRY_FLAG_NETHERLANDS -> COUNTRY_NETHERLANDS
        COUNTRY_FLAG_NORWAY -> COUNTRY_NORWAY
        COUNTRY_FLAG_NEW_ZEALAND -> COUNTRY_NEW_ZEALAND
        COUNTRY_FLAG_PORTUGAL -> COUNTRY_PORTUGAL
        COUNTRY_FLAG_SWEDEN -> COUNTRY_SWEDEN
        else -> ""
    }

    /**
     * Adds a world to the world list.
     */
    @JvmStatic
    @Synchronized
    fun addWorld(def: WorldDefinition) {
        require(def.worldId in 1..32767) { "Invalid world ID: ${def.worldId}" }
        require(worlds.none { it.worldId == def.worldId }) { "Duplicate world ID: ${def.worldId}" }
        worlds.add(def)
        worlds.sortBy { it.worldId }
    }

    /**
     * Removes a world from the world list.
     */
    @JvmStatic
    @Synchronized
    fun removeWorld(worldId: Int): Boolean = worlds.removeIf { it.worldId == worldId }

    /**
     * Selects an online advertised world, preferring the configured world.
     */
    @JvmStatic
    @Synchronized
    fun selectWorldId(preferredId: Int): Int {
        fun WorldDefinition.isOnline(): Boolean = countPlayers(this).let { it != -1 && it != 0xFFFF }
        return worlds.firstOrNull { it.worldId == preferredId && it.isOnline() }?.worldId
            ?: worlds.firstOrNull { it.isOnline() }?.worldId ?: -1
    }

    /**
     * Sends the world list response to the client.
     */
    @JvmStatic
    fun sendUpdate(session: IoSession, clientChecksum: Int) {
        val snapshot = synchronized(WorldList::class.java) { worlds.toList() }
        val minId = snapshot.firstOrNull()?.worldId ?: 0
        val maxId = snapshot.lastOrNull()?.worldId ?: 0
        val worldListData = encodeWorldList(snapshot, minId, maxId)
        val checksum = CRC32().apply { update(worldListData) }.value.toInt()
        val updated = clientChecksum == 0 || clientChecksum != checksum
        val payload = ByteArrayOutputStream()
        payload.putByte(PROTOCOL_VERSION)
        payload.putByte(if (updated) 1 else 0)
        if (updated) {
            payload.write(worldListData)
            payload.putInt(checksum)
        }
        for (world in snapshot) {
            payload.putSmart(world.worldId - minId)
            val players = countPlayers(world)
            payload.putShort(if (players == -1 || players == 0xFFFF) 0xFFFF else players.coerceIn(0, 2000))
        }
        val data = payload.toByteArray()
        check(data.size <= 0xFFFF) { "World list response exceeds maximum packet size." }
        val response = ByteBuffer.allocate(data.size + 3)
        response.put(SUCCESS.toByte()).putShort(data.size.toShort()).put(data)
        response.flip()
        session.queue(response)
    }

    private fun countPlayers(world: WorldDefinition): Int =
        if (GameWorld.settings == null) world.players else world.playerCount

    private fun encodeWorldList(worlds: List<WorldDefinition>, minId: Int, maxId: Int): ByteArray {
        val buffer = ByteArrayOutputStream()
        val countries = LinkedHashMap<Country, Int>()
        for (world in worlds) {
            val country = Country(world.country, world.region)
            countries.getOrPut(country) { countries.size }
        }
        check(countries.size <= 256) { "Too many countries in the world list." }
        buffer.putSmart(countries.size)
        for (country in countries.keys) {
            buffer.putSmart(country.flag)
            buffer.putJagString(country.name)
        }
        buffer.putSmart(minId)
        buffer.putSmart(maxId)
        buffer.putSmart(worlds.size)
        for (world in worlds) {
            val activity = world.activity.orEmpty()
            val flags = if (activity.isEmpty()) world.flag and FLAG_DEDICATED_ACTIVITY.inv() else world.flag
            buffer.putSmart(world.worldId - minId)
            buffer.putByte(countries.getValue(Country(world.country, world.region)))
            buffer.putInt(flags)
            buffer.putJagString(activity)
            buffer.putJagString(world.ip)
        }
        return buffer.toByteArray()
    }

    /**
     * Retained for compatibility; the checksum is calculated from the current configuration.
     */
    @JvmStatic
    fun flagUpdate() = Unit

    private fun ByteArrayOutputStream.putByte(value: Int) = write(value and 0xFF)

    private fun ByteArrayOutputStream.putShort(value: Int) {
        putByte(value ushr 8)
        putByte(value)
    }

    private fun ByteArrayOutputStream.putInt(value: Int) {
        putShort(value ushr 16)
        putShort(value)
    }

    private fun ByteArrayOutputStream.putSmart(value: Int) {
        require(value in 0..32767) { "Invalid smart value: $value" }
        if (value < 128) putByte(value) else putShort(value + 32768)
    }

    private fun ByteArrayOutputStream.putJagString(value: String?) {
        val text = value.orEmpty()
        require('\u0000' !in text) { "String contains a null character." }
        putByte(0)
        write(CP1252.toBytes(text))
        putByte(0)
    }

    private data class Country(val flag: Int, val name: String)
}
