package core.game.system.command.sets

import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import content.global.skill.construction.HousingStyle
import core.ServerConstants
import core.api.*
import core.cache.Cache
import core.cache.def.impl.*
import core.cache.misc.buffer.ByteBufferUtils
import core.game.node.scenery.Scenery
import core.game.system.command.Privilege
import core.game.system.config.XteaParser
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.map.RegionPlane
import core.plugin.Initializable
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileReader
import java.io.FileWriter
import java.nio.ByteBuffer
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Initializable
class CacheCommandSet : CommandSet(Privilege.ADMIN) {

    override fun defineCommands() {
        /*
         * Command for send item to interface with optional zoom.
         */

        define(
            name = "iitem",
            privilege = Privilege.ADMIN,
            usage = "::iitem <interface_id> <component_id> <item_id> [amount] [zoom]",
            description = "Send an item onto an iface component."
        ) { player, args ->

            if (args.size < 3) {
                reject(player, "Usage: ::iitem <interface_id> <component_id> <item_id> [amount] [zoom]")
                return@define
            }

            val iface     = args[1].toIntOrNull()
            val component = args[2].toIntOrNull()
            val itemId    = args[3].toIntOrNull() ?: -1
            val amount    = args.getOrNull(4)?.toIntOrNull() ?: 1
            val zoom      = args.getOrNull(5)?.toIntOrNull()

            if (iface == null || component == null || itemId < 0) {
                reject(player, "Iface, component and item id must be valid ints!")
                return@define
            }

            if (zoom != null) {
                player.packetDispatch.sendItemZoomOnInterface(itemId, amount, zoom, iface, component)
            } else {
                player.packetDispatch.sendItemOnInterface(itemId, amount, iface, component)
            }
        }

        /*
         * Command for looping incremental interface animation.
         */

        define(
            name = "ianimloop",
            privilege = Privilege.ADMIN,
            usage = "::ianimloop <interface_id> <component_id> <start_anim_id>",
            description = "Run incrementing animation loop on an iface comp every 2 ticks."
        ) { player, args ->
            if (args.size < 4) {
                reject(player, "Usage: ::ianimloop <interface_id> <component_id> <start_anim_id>")
                return@define
            }

            val iface     = args[1].toIntOrNull()
            val component = args[2].toIntOrNull()
            val startAnim = args[3].toIntOrNull()

            if (iface == null || component == null || startAnim == null || startAnim < 0) {
                reject(player, "Iface, component and anim Id must be valid ints!")
                return@define
            }

            GameWorld.Pulser.submit(
                object : Pulse(2, player) {
                    var currentAnim = startAnim

                    override fun pulse(): Boolean {
                        if (player == null) return true

                        currentAnim?.let { animateInterface(player, iface, component, it) }
                        player.debug("anim: $currentAnim")

                        currentAnim = currentAnim!! + 1

                        return false
                    }
                }
            )
        }

        /*
         * Command for animating interface component.
         */

        define(
            name = "ianim",
            privilege = Privilege.ADMIN,
            usage = "::ianim <interface_id> <component_id> <anim_id>",
            description = "Play an animation on an interface component."
        ) { player, args ->
            if (args.size < 4) {
                reject(player, "Usage: ::ianim <interface_id> <component_id> <anim_id>")
                return@define
            }

            val iface     = args[1].toIntOrNull()
            val component = args[2].toIntOrNull()
            val animId    = args[3].toIntOrNull()

            if (iface == null || component == null || animId == null || animId < 0) {
                reject(player, "Iface, component and anim Id must be valid ints!")
                return@define
            }

            animateInterface(player, iface, component, animId)
        }

        /*
         * Command for send model to interface.
         */

        define(
            name = "imodel",
            privilege = Privilege.ADMIN,
            usage = "::imodel <interface_id> <component_id> <model_id> [zoom]",
            description = "Send a model onto an iface component."
        ) { player, args ->
            if (args.size < 3) {
                reject(player, "Usage: ::imodel <interface_id> <component_id> <model_id> [zoom]")
                return@define
            }

            val iface     = args[1].toIntOrNull()
            val component = args[2].toIntOrNull()
            val modelId   = args[3].toIntOrNull() ?: -1
            val zoom      = args.getOrNull(4)?.toIntOrNull() ?: 170

            if (iface == null || component == null || modelId < 0) {
                reject(player, "Iface, component and model Id must be valid ints!")
                return@define
            }

            sendModelOnInterface(player, iface, component, modelId, zoom)
        }

        /*
         * Command for send model to interface.
         */

        define(
            name = "iangle",
            privilege = Privilege.ADMIN,
            usage = "::iangle <interface_id> <component_id> <model_id> [zoom]",
            description = "Send a model onto an iface component."
        ) { player, args ->
            if (args.size < 3) {
                reject(player, "Usage: ::imodel <interface_id> <component_id> <model_id> <zoom> <pitch> <yaw>")
                return@define
            }

            val iface     = args[1].toIntOrNull()
            val component = args[2].toIntOrNull()
            val zoom      = args.getOrNull(3)?.toIntOrNull() ?: 100
            val pitch      = args.getOrNull(4)?.toIntOrNull() ?: 0
            val yaw      = args.getOrNull(5)?.toIntOrNull() ?: 0

            if (iface == null || component == null) {
                reject(player, "Iface, component must be valid ints!")
                return@define
            }

            sendAngleOnInterface(player, iface, component, zoom, pitch, yaw)
        }

        /*
         * Command for send string to interface.
         */

        define(
            name = "istring",
            privilege = Privilege.ADMIN,
            usage = "::istring <interface_id> <component_id> <text>",
            description = "Send string on to iface component."
        ) { player, args ->
            if (args.size < 3) {
                reject(player, "Usage: ::istring <interface_id> <component_id> <text>")
                return@define
            }

            val iface = args[1].toIntOrNull()
            val component = args[2].toIntOrNull()
            val text = args.drop(3).joinToString(" ")

            if (iface == null || component == null) {
                reject(player, "Iface and component must be ints!")
                return@define
            }

            sendString(player, text, iface, component)
        }

        /*
         * Command for dumping unmodified landscape chunks from the cache.
         */

        define(
            name = "dumpchunks",
            privilege = Privilege.ADMIN,
            usage = "::dumpchunks [region_id]",
            description = "Dump all landscape chunks of the POH template regions or a specified region."
        ) { player, args ->
            val regionId = args.getOrNull(1)?.toIntOrNull()
            if (args.size > 2 || (args.size == 2 && (regionId == null || regionId !in 0..65535))) {
                reject(player, "Usage: ::dumpchunks [region_id (0-65535)]")
                return@define
            }

            val regionIds = if (regionId != null) listOf(regionId) else HousingStyle.values().map { it.regionId }.distinct()
            val index = Cache.getIndexes().getOrNull(5)
            if (index == null) {
                reject(player, "Map cache index 5 is unavailable.")
                return@define
            }
            val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss-SSS"))
            val exportDir = File("dumps/chunks_$timestamp")

            for (id in regionIds) {
                val name = "l${id shr 8}_${id and 0xff}"
                try {
                    val group = index.getArchiveId(name)
                    check(group >= 0) { "Landscape group $name is missing." }
                    val data = checkNotNull(index.getFileData(group, 0, XteaParser.getRegionXTEA(id))) {
                        "Cannot unpack $name (group $group). Check XTEA keys."
                    }
                    val buffer = ByteBuffer.wrap(data)
                    val chunks = Array(4) { Array(8) { Array(8) { StringBuilder() } } }
                    var objectId = -1
                    var count = 0

                    while (true) {
                        val idOffset = ByteBufferUtils.getBigSmart(buffer)
                        if (idOffset == 0) break
                        check(idOffset > 0 && objectId <= Int.MAX_VALUE - idOffset) { "Invalid scenery ID delta." }
                        objectId += idOffset
                        var position = 0
                        while (true) {
                            val offset = ByteBufferUtils.getSmart(buffer)
                            if (offset == 0) break
                            position += offset - 1
                            check(position in 0 until 16384) { "Invalid landscape position: $position." }
                            val x = (position shr 6) and 63
                            val y = position and 63
                            val plane = position shr 12
                            val config = buffer.get().toInt() and 0xff
                            val type = config shr 2
                            val rotation = config and 3
                            chunks[plane][x shr 3][y shr 3].append(
                                "LandscapeObject [id=$objectId, getType()=$type, getRotation()=$rotation, getX()=${x and 7}, getY()=${y and 7}]\n"
                            )
                            count++
                        }
                    }
                    check(!buffer.hasRemaining()) { "Unexpected trailing landscape data (${buffer.remaining()} bytes)." }

                    val regionDir = File(exportDir, "region_$id")
                    for (plane in 0..3) {
                        val planeDir = File(regionDir, "plane_$plane")
                        check(planeDir.isDirectory || planeDir.mkdirs()) { "Cannot create ${planeDir.path}." }
                        for (x in 0..7) for (y in 0..7) {
                            File(planeDir, "Chunk${x}_${y}.txt").writeText(chunks[plane][x][y].toString())
                        }
                    }
                    File(regionDir, "landscape.txt").writeText("region=$id\narchive=$name\ngroup=$group\nobjects=$count\n")
                    notify(player, "Dumped region $id: $count objects in 256 chunks -> ${regionDir.path}")
                } catch (e: Exception) {
                    player.debug("Region $id dump failed: ${e.message ?: e.javaClass.simpleName}")
                }
            }
        }

        /*
         * Command for dumping all region objects directly from the cache.
         */

        define(
            name = "dumpregionobjects",
            privilege = Privilege.ADMIN,
            usage = "::dumpregionobjects (all)",
            description = "Dump scenery objects within the current region. Use 'all' to include every object from the landscape archive."
        ) { player, args ->

            val all = args.getOrNull(1)?.equals("all", ignoreCase = true) == true
            val regionId = player.location.regionId

            val exportDir = File("dumps")
            if (!exportDir.exists()) exportDir.mkdirs()

            val timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd-MM_HH-mm"))

            val suffix = if (all) "_all" else ""
            val dump = File(exportDir, "objects_region=${regionId}${suffix}_$timestamp.txt")

            if (all) {
                val regionX = regionId shr 8
                val regionY = regionId and 0xFF

                val baseX = regionX shl 6
                val baseY = regionY shl 6

                val archiveName = "l${regionX}_${regionY}"
                val index = Cache.getIndexes()[5]!!
                val archiveId = index.getArchiveId(archiveName)

                if (archiveId == -1) {
                    reject(player, "Landscape archive $archiveName does not exist.")
                    return@define
                }

                GlobalScope.launch {
                    try {
                        val landscape = index.getFileData(
                            archiveId,
                            0,
                            XteaParser.getRegionXTEA(regionId)
                        )

                        if (landscape == null || landscape.size < 4) {
                            player.debug("Failed to unpack landscape $archiveName.")
                            return@launch
                        }

                        val buffer = ByteBuffer.wrap(landscape)
                        val namePattern = Regex("[^A-Z0-9]+")

                        var found = 0
                        var objectId = -1

                        dump.bufferedWriter().use { writer ->
                            writer.write("Region: $regionId")
                            writer.newLine()
                            writer.write("Landscape: $archiveName")
                            writer.newLine()
                            writer.write("Archive ID: $archiveId")
                            writer.newLine()
                            writer.newLine()

                            while (true) {
                                val idOffset = ByteBufferUtils.getBigSmart(buffer)
                                if (idOffset == 0) break

                                objectId += idOffset
                                var packedLocation = 0

                                while (true) {
                                    val locationOffset = ByteBufferUtils.getSmart(buffer)
                                    if (locationOffset == 0) break

                                    packedLocation += locationOffset - 1

                                    val localY = packedLocation and 0x3F
                                    val localX = (packedLocation shr 6) and 0x3F
                                    val z = packedLocation shr 12

                                    val configuration = buffer.get().toInt() and 0xFF
                                    val type = configuration shr 2
                                    val rotation = configuration and 0x3

                                    val location = Location.create(
                                        baseX + localX,
                                        baseY + localY,
                                        z
                                    )

                                    val scenery = Scenery(
                                        objectId,
                                        location,
                                        type,
                                        rotation
                                    )

                                    val name = scenery.name.uppercase()
                                        .replace(namePattern, "_")
                                        .trim('_')

                                    val category = when (type) {
                                        in 0..3 -> "WALL"
                                        in 4..8 -> "WALL_DECORATION"
                                        in 9..21 -> "SCENERY"
                                        22 -> "GROUND_DECORATION"
                                        else -> "UNKNOWN"
                                    }

                                    writer.write(
                                        "[region=$regionId] | " +
                                                "Scenery.${name}_$objectId | " +
                                                "Type=$type | " +
                                                "Rotation=$rotation | " +
                                                "Category=$category | " +
                                                "Location.create(${location.x},${location.y},${location.z})"
                                    )

                                    writer.newLine()
                                    found++
                                }
                            }

                            writer.newLine()
                            writer.write("Total objects: $found")
                            writer.newLine()
                        }

                        player.debug("Saved $found objects from region $regionId -> ${dump.path}")
                    } catch (e: Exception) {
                        player.debug("Failed to dump region $regionId: ${e.message}")
                        e.printStackTrace()
                    }
                }
            } else {
                val region = RegionManager.regionCache.values.firstOrNull { it.id == regionId }

                if (region == null) {
                    reject(player, "Region $regionId is not loaded.")
                    return@define
                }

                GlobalScope.launch {
                    var found = 0

                    dump.bufferedWriter().use { writer ->
                        for (z in 0..3) {
                            val plane = region.planes[z] ?: continue
                            val grid = plane.objects ?: continue

                            for (x in 0 until RegionPlane.REGION_SIZE) {
                                for (y in 0 until RegionPlane.REGION_SIZE) {
                                    val scenery = grid[x][y] ?: continue
                                    val loc = Scenery(scenery)

                                    writer.write(
                                        "[region=$regionId] | " +
                                                "Scenery.${loc.name.uppercase()}_${scenery.id} | " +
                                                "Location.create(${loc.location.x},${loc.location.y},${loc.location.z})"
                                    )

                                    writer.newLine()
                                    found++
                                }
                            }
                        }
                    }

                    player.debug("Saved $found objects from region $regionId -> ${dump.path}")
                }
            }
        }

        /*
         * Command for finding all object with given name.
         */

        define(
            name = "findobjectname",
            privilege = Privilege.ADMIN,
            usage = "::findobjectname <name>",
            description = "Scan regions for all instances of objects matching the given name."
        ) { player, args ->

            val nameQuery = args
                ?.drop(1)
                ?.joinToString(" ")
                ?.takeIf { it.isNotBlank() }
                ?.lowercase()
                ?: run {
                    reject(player, "Usage: ::findobjectname <name>")
                    return@define
                }

            val exportDir = File("dumps")
            if (!exportDir.exists()) exportDir.mkdirs()

            val timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd-MM_HH-mm"))

            val dump = File(exportDir, "objects_name=${nameQuery}_$timestamp.txt")

            GlobalScope.launch {
                var found = 0

                dump.bufferedWriter().use { writer ->
                    for (region in RegionManager.regionCache.values) {
                        for (z in 0..3) {
                            val plane = region.planes[z] ?: continue
                            val grid = plane.objects ?: continue

                            for (x in 0 until RegionPlane.REGION_SIZE) {
                                for (y in 0 until RegionPlane.REGION_SIZE) {

                                    val scenery = grid[x][y] ?: continue
                                    val def = SceneryDefinition.forId(scenery.id) ?: continue
                                    val defName = def.name?.lowercase() ?: continue

                                    if (!defName.contains(nameQuery)) continue

                                    val loc = scenery.location

                                    writer.write(
                                        "[${scenery.id}] - (${loc.x}, ${loc.y}, ${loc.z}) " +
                                                "[region=${region.id}, name=${def.name}]\n"
                                    )

                                    found++
                                }
                            }
                        }
                    }
                }

                player.debug("Saved $found objects matching '$nameQuery' -> ${dump.path}")
            }
        }

        /*
         * Command for finding all object with given id.
         */

        define(
            name = "findobjectid",
            privilege = Privilege.ADMIN,
            usage = "::findobjectid <id>",
            description = "Scan regions for all instances of the given object ID."
        ) { player, args ->

            val id = args?.getOrNull(1)?.toIntOrNull() ?: run {
                reject(player, "Usage: ::findobjectid id")
                return@define
            }

            val exportDir = File("dumps")
            if (!exportDir.exists()) exportDir.mkdirs()

            val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM_HH-mm"))
            val dump = File(exportDir, "objects_id=${id}_$timestamp.txt")

            GlobalScope.launch {
                var found = 0
                dump.bufferedWriter().use { writer ->
                    for (region in RegionManager.regionCache.values) {
                        for (z in 0..3) {
                            val plane = region.planes[z] ?: continue
                            val grid = plane.objects ?: continue
                            for (x in 0 until RegionPlane.REGION_SIZE) {
                                for (y in 0 until RegionPlane.REGION_SIZE) {
                                    val scenery = grid[x][y] ?: continue
                                    if (scenery.id != id) continue

                                    val def = SceneryDefinition.forId(scenery.id)
                                    val loc = scenery.location
                                    writer.write(
                                        "[${scenery.id}] - (${loc.x}, ${loc.y}, ${loc.z}) " +
                                                "[region=${region.id}, name=${def?.name ?: "Unknown"}]\n"
                                    )
                                    found++
                                }
                            }
                        }
                    }
                }
                player.debug("Saved $found instances of object ID $id -> ${dump.path}")
            }
        }

        define(
            name = "ifaceitem",
            privilege = Privilege.ADMIN,
            usage = "::ifaceitem <sceneryId>",
            description = "Find item definitions that use any model used by a scenery object."
        ) { player, args ->

            val sceneryId = args?.getOrNull(1)?.toIntOrNull()

            if (sceneryId == null) {
                reject(player, "Usage: ::ifaceitem <sceneryId>")
                return@define
            }

            val sceneryDef = SceneryDefinition.forId(sceneryId)
            if (sceneryDef == null) {
                reject(player, "Scenery definition $sceneryId not found.")
                return@define
            }

            val sceneryModels: List<Int> = when {
                sceneryDef.modelIds != null -> sceneryDef.modelIds!!.toList()
                else -> emptyList()
            }

            if (sceneryModels.isEmpty()) {
                reject(player, "Scenery $sceneryId has no model IDs.")
                return@define
            }
            player.debug("[loc_$sceneryId] name=${sceneryDef.name}")

            GlobalScope.launch {

                val results = mutableMapOf<Int, MutableList<String>>()

                for (modelId in sceneryModels) {
                    results[modelId] = mutableListOf()
                }

                for (itemId in 0 until Cache.getItemDefinitionsSize()) {
                    val def = ItemDefinition.forId(itemId) ?: continue

                    val itemModels: List<Int> = buildList {
                        def.interfaceModelId?.let { add(it) }
                    }

                    for (modelId in sceneryModels) {
                        if (modelId in itemModels) {
                            results[modelId]!!.add("[obj_${def.id}] name=${def.name}")
                        }
                    }
                }

                var foundAny = false

                for ((modelId, items) in results) {
                    if (items.isNotEmpty()) {
                        foundAny = true
                        player.debug("model=model_$modelId")
                        items.forEach { player.debug("--->$it") }
                    }
                }
                if (!foundAny) {
                    player.debug("No items found using any model from scenery $sceneryId.")
                }
            }
        }

        define(
            name = "finditembymodel",
            privilege = Privilege.ADMIN,
            usage = "::finditembymodel <modelId>",
            description = "Find item definitions that use the given model ID."
        ) { player, args ->

            val modelId = args?.getOrNull(1)?.toIntOrNull()

            if (modelId == null) {
                reject(player, "Usage: ::finditembymodel <modelId>")
                return@define
            }

            player.debug("Searching for items using model_$modelId...")

            GlobalScope.launch {

                val matches = mutableListOf<String>()

                val total = Cache.getItemDefinitionsSize()
                for (itemId in 0 until total) {
                    val def = ItemDefinition.forId(itemId) ?: continue

                    val itemModel = def.interfaceModelId ?: continue
                    if (itemModel == modelId) {
                        matches.add("[obj_${def.id}] name=${def.name}")
                    }
                }

                if (matches.isEmpty()) {
                    player.debug("No items found using model_$modelId.")
                    return@launch
                }

                player.debug("Items using model_$modelId:")
                matches.forEach { player.debug("---> $it") }
            }
        }

        define(
            name = "dumpquests",
            privilege = Privilege.ADMIN,
            usage = "::dumpquests",
            description = "Dump all registered quests to a text file."
        ) { player, _ ->

            player.debug("Dumping all quests to file...")

            GlobalScope.launch {
                try {
                    val quests = core.game.node.entity.player.link.quest.QuestRepository
                        .getQuests()
                        .values

                    val exportDir = File("dumps")
                    if (!exportDir.exists()) exportDir.mkdirs()

                    val file = File(exportDir, "quests_dump.txt")

                    file.bufferedWriter().use { writer ->
                        writer.write("Total quests: ${quests.size}\n\n")
                        writer.write(" \n")
                        for (quest in quests) {
                            writer.write("Name: ${quest.name}\n")
                            writer.write("Index: ${quest.index}\n")
                            writer.write("QuestPoints: ${quest.questPoints}\n")
                            writer.write("Configs: ${quest.configs.joinToString(", ")}\n")
                            writer.write(" \n")
                        }
                    }

                    player.debug("Dumped [${quests.size}] quests -> [${file.path}]")

                } catch (e: Exception) {
                    player.debug("Error while dumping quests: ${e.message}")
                    e.printStackTrace()
                }
            }
        }

        /*
         * Command for exporting scenery definitions to a CSV file.
         */

        define(
            name = "dumpscenery",
            privilege = Privilege.ADMIN,
            usage = "::dumpscenery",
            description = "Exports scenery IDs and names to CSV."
        ) { player, _ ->
            val exportDir = File("dumps")
            exportDir.mkdirs()

            val definitions = SceneryDefinition.getDefinitions()
                .map { (id, def) -> id to def.name }
                .filter { (_, name) ->
                    name.isNotBlank() && !name.equals("null", ignoreCase = true)
                }
                .sortedBy { it.first }

            val dump = File(exportDir, "scenery_definitions.csv")

            dump.bufferedWriter(Charsets.UTF_8).use { writer ->
                writer.write("id,name\n")

                for ((id, name) in definitions) {
                    val escapedName = name.replace("\"", "\"\"")
                    writer.write("$id,\"$escapedName\"\n")
                }
            }

            player.debug("Exported [${definitions.size}] scenery definitions -> [${dump.path}]")
        }

        /*
         * Command for listing all object options in-game.
         */

        define(
            name = "findobjects_all",
            privilege = Privilege.ADMIN,
            usage = "::findobjects_all",
            description = "Export scenery objects grouped by their available options, including morph information."
        ) { player, _ ->

            val ops = arrayOf("activate", "add", "adjust-temperature", "admire", "ascend", "attack", "bait", "bang", "bank", "block", "block-stream", "board", "board ( pay 10 )", "break", "build", "buy", "call", "call-through", "capture", "cast", "cast-alchemy", "cast-teleport", "change", "check", "choose", "chop", "chop down", "chop-down", "churn", "clear", "climb", "climb down", "climb up", "climb-aboard", "climb-across", "climb-down", "climb-into", "climb-off", "climb-on", "climb-out", "climb-over", "climb-through", "climb-under", "climb-up", "close", "collapse", "collect", "collect-from", "construct", "continue-trek", "control", "convert", "count", "count-plunder", "crack", "craft", "craft-rune", "crawl", "crawl-down", "crawl-through", "crawl-under", "create statue", "cross", "cross-bridge", "cut", "cut down", "cut-branch", "cut-down", "cut-planks", "cut-wood", "deposit", "deposit-all", "deposit-logs", "descend", "dig", "dig-below", "dig-up", "dip-egg", "dive", "dive in", "drink from", "drink-from", "dunk", "empty", "enter", "enter-cloud", "escape", "escape-event", "evade-event", "examine", "exit", "exit-cave", "exit-room", "exit-through", "fill", "fill-bucket", "fill-buckets", "fire", "fire-at", "fish-in", "fix", "flag", "flush", "follow", "forfeit", "free", "get in", "get-spikes", "go-down", "go-through", "go-through-wall", "go-up", "grab", "grapple", "hack", "hide-behind", "hide-in", "hit", "infuse-pouch", "insert-globe", "inspect", "investigate", "j-mod options", "join-team", "jump", "jump off", "jump-across", "jump-down", "jump-from", "jump-on", "jump-onto", "jump-over", "jump-through", "jump-to", "jump-up", "knock", "knock-at", "lean against", "leave", "leave through", "leave tomb", "leave-area", "leave-cave", "leave-game", "leave-tutorial", "leave-warren", "levitate", "light", "listen", "listen-at", "listen-to", "load", "load-log", "load-logs(many)", "look", "look at", "look in", "look-at", "look-in", "look-inside", "look-into", "look-over", "look-under", "look-up", "loot", "lure", "make-canoe", "make-wish", "milk", "mine", "mine-through", "move", "move-creature", "net", "observe", "open", "operate", "order", "paint-bauble", "pan", "pass", "pass through", "pass-through", "pay-fare", "pay-toll(2-ecto)", "pedal", "peek-in", "pick", "pick-from", "pick-fruit", "pick-leaf", "pick-lock", "pick-up", "place jar", "place-globe", "play", "plunder", "pray", "pray at", "pray-at", "press", "process", "prod", "prospect", "pull", "pull up", "pull-down", "pump", "push", "push through", "push-through", "push-up", "put-inside", "put-ore-on", "quick-pass", "quick-pay(100)", "raise", "reach", "read", "read-book", "refuel", "remove", "remove-room", "renew-points", "repair", "replace", "rescue", "return-logs", "return-to-burgh", "revert-crystal", "ride", "ring", "ring-bell", "rotate", "rummage", "run-across", "say-name", "scale", "search", "search for traps", "set-trap", "settings", "shake", "shoot", "shoot-at", "shout-in", "shout-through", "shut", "sing-glass", "slash", "slide", "slide-down", "smash", "smash-to-bits", "smelt", "smelt-ore", "spectate", "spin", "squeeze-past", "squeeze-through", "squeeze-under", "status", "steal", "steal from", "steal-cowbell", "steal-from", "step", "step-into", "step-off", "step-on", "step-over", "stock-up", "store", "store-plunder", "study", "swim", "swim to", "swing", "swing across", "swing-across", "swing-on", "swing-to", "tag", "take", "take from", "take treasure", "take-armour", "take-arrows", "take-axe", "take-barrier", "take-beam", "take-beer", "take-bow", "take-bowl", "take-bucket", "take-clay", "take-coffin", "take-crackers", "take-decoration", "take-egg", "take-food", "take-from", "take-hatchet", "take-honey", "take-job(large)", "take-job(quick)", "take-log", "take-logs(many)", "take-meat", "take-potion", "take-pouch", "take-powder", "take-pulley-beam", "take-rock", "take-rope", "take-runes", "take-saw", "take-seed", "take-sigil", "take-stone", "take-tofu", "take-tool", "take-vial", "take-weapon", "take-worms", "take-x", "talk to", "talk-into", "talk-through", "talk-to", "taunt-through", "teeth-grip", "teleport", "throw", "touch", "travel", "tread-softly", "turn", "turn-left", "turn-right", "unlock", "untie", "use", "use-quickly", "vent", "view", "walk through", "walk-across", "walk-down", "walk-here", "walk-on", "walk-through", "walk-to", "walk-up", "watch", "weave", "weed", "wind", "worship")

            val exportDir = File("dumps/scenery/")
            if (!exportDir.exists()) exportDir.mkdirs()

            GlobalScope.launch {
                val namePattern = Regex("[^A-Z0-9]+")
                val optionMap = ops.associateWith { mutableListOf<String>() }
                var scannedObjects = 0
                var totalEntries = 0

                for (region in RegionManager.regionCache.values) {
                    for (z in 0..3) {
                        val plane = region.planes[z] ?: continue
                        val grid = plane.objects ?: continue
                        for (x in 0 until RegionPlane.REGION_SIZE) {
                            for (y in 0 until RegionPlane.REGION_SIZE) {
                                val scenery = grid[x][y] ?: continue
                                scannedObjects++
                                val def = SceneryDefinition.forId(scenery.id)
                                val options = def.options

                                val loc = scenery.location
                                val name = def.name.uppercase().replace(namePattern, "_").trim('_')
                                val entry = buildString {
                                    append("[region=${region.id}] | ")
                                    append("Scenery.${name}_${scenery.id} | ")
                                    append("Location.create(${loc.x},${loc.y},${loc.z})")

                                    if (def.varbitID != -1) {
                                        append(" | Varbit=${def.varbitID}")
                                    }

                                    if (def.configId != -1) {
                                        append(" | Varp=${def.configId}")
                                    }

                                    def.childrenIds?.let { children ->
                                        val morphs = children.filter { it != -1 }.distinct()
                                        if (morphs.isNotEmpty()) {
                                            append(" | Morphs=$morphs")
                                        }
                                    }
                                }
                                for (option in options) {
                                    if (option == null) continue
                                    optionMap[option.lowercase()]?.add(entry)
                                }
                            }
                        }
                    }
                }
                val allDump = File(exportDir, "objects_all_[2009scape].txt")
                allDump.bufferedWriter().use { allWriter ->
                    optionMap.forEach { (option, entries) ->
                        if (entries.isEmpty()) return@forEach

                        val dump = File(exportDir, "objects_opt=${option}_[2009scape].txt")
                        dump.bufferedWriter().use { writer ->
                            entries.forEach { entry ->
                                writer.write(entry)
                                writer.newLine()
                                val parts = entry.split(" | ", limit = 3)
                                allWriter.write(
                                    "${parts[0]} | ${parts[1]} | Option=\"$option\" | ${parts[2]}"
                                )
                                allWriter.newLine()
                            }
                        }
                        totalEntries += entries.size
                    }
                }
                player.debug("Scanned [$scannedObjects] scenery objects and saved [$totalEntries] object entries -> [${allDump.path}]")
            }
        }

        /*
         * Command for listing all object options in-game.
         */

        define(
            name = "listobjectoptions",
            privilege = Privilege.ADMIN,
            usage = "::listobjectoptions",
            description = "List unique scenery options in loaded regions."
        ) { player, _ ->

            val exportDir = File("dumps")
            if (!exportDir.exists()) exportDir.mkdirs()

            val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM_HH-mm"))
            val dumpCsv = File(exportDir, "object_options_$timestamp.csv")

            GlobalScope.launch {
                val optionsSet = mutableSetOf<String>()

                for (region in RegionManager.regionCache.values) {
                    for (z in 0..3) {
                        val plane = region.planes[z] ?: continue
                        val grid = plane.objects ?: continue
                        for (x in 0 until RegionPlane.REGION_SIZE) {
                            for (y in 0 until RegionPlane.REGION_SIZE) {
                                val scenery = grid[x][y] ?: continue
                                val def = SceneryDefinition.forId(scenery.id) ?: continue
                                def.options?.filterNotNull()?.forEach { optionsSet.add(it.lowercase()) }
                            }
                        }
                    }
                }

                dumpCsv.bufferedWriter().use { writer ->
                    writer.write("Options:\n")
                    optionsSet.sorted().forEach { writer.write("\"$it\"\n") }
                }

                player.debug("Saved [${optionsSet.size}] unique object options -> [${dumpCsv.path}]")
            }
        }

        /*
         * Command for finding objects with given option.
         */

        define(
            name = "findobjects",
            privilege = Privilege.ADMIN,
            usage = "::findobjects <option>",
            description = "Scan regions for all objects with the given option."
        ) { player, args ->

            val option = args?.getOrNull(1)?.lowercase() ?: run {
                reject(player, "Usage: ::findobjects option")
                return@define
            }

            val exportDir = File("dumps")
            if (!exportDir.exists()) exportDir.mkdirs()

            val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM_HH-mm"))
            val dump = File(exportDir, "objects_list_opt=${option}_$timestamp.txt")

            GlobalScope.launch {
                val namePattern = Regex("[^A-Z0-9]+")
                var found = 0
                dump.bufferedWriter().use { writer ->
                    for (region in RegionManager.regionCache.values) {
                        for (z in 0..3) {
                            val plane = region.planes[z] ?: continue
                            val grid = plane.objects ?: continue
                            for (x in 0 until RegionPlane.REGION_SIZE) {
                                for (y in 0 until RegionPlane.REGION_SIZE) {
                                    val scenery = grid[x][y] ?: continue
                                    val def = SceneryDefinition.forId(scenery.id) ?: continue

                                    val matchedOption = def.options?.firstOrNull { it.equals(option, ignoreCase = true) }
                                    if (matchedOption != null) {
                                        found++
                                        val loc = scenery.location
                                        val name = def.name.uppercase().replace(namePattern, "_").trim('_')
                                        writer.write(
                                            "[Region=${region.id}] | Scenery.${name}_${scenery.id} | Option=$matchedOption | Location(${loc.x},${loc.y},${loc.z})\n"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                player.debug("Saved [$found] objects with option [$option] -> [${dump.path}]")
            }
        }

        define(
            name = "droptabledesc",
            privilege = Privilege.ADMIN,
            usage = "::droptabledesc",
            description = "Fill descriptions for drop tables."
        ) { player, _ ->

            val gson = GsonBuilder()
                .disableHtmlEscaping()
                .setPrettyPrinting()
                .create()

            val sourceFile = File(ServerConstants.CONFIG_PATH + "drop_tables.json")
            val outputFile = File(ServerConstants.CONFIG_PATH + "drop_table_descriptions.json")

            if (!sourceFile.exists()) {
                player.debug("drop_tables.json not found.")
                return@define
            }

            val configs = gson.fromJson(FileReader(sourceFile), JsonArray::class.java)
            var filledCount = 0

            for (element in configs) {
                val e = element.asJsonObject
                val currentDescription = e.get("description")?.asString ?: ""

                if (currentDescription.isEmpty()) {
                    val ids = e.get("ids")?.asString
                        ?.split(",")
                        ?.mapNotNull { it.trim().toIntOrNull() }
                        ?: continue

                    val firstNpcDescription = ids.mapNotNull { npcId ->
                        NPCDefinition.forId(npcId)
                    }.firstOrNull()?.let { "${it.name} (level: ${it.combatLevel})" }

                    if (firstNpcDescription != null) {
                        e.addProperty("description", firstNpcDescription)
                        filledCount++
                    }
                }
            }

            FileWriter(outputFile).use { writer ->
                gson.toJson(configs, writer)
            }

            player.debug("Filled empty descriptions for [$filledCount] drop table entries. Output: [${outputFile.name}]")
        }

        /*
         * Split npc spawns.
         */

        define(
            name = "splitspawns",
            privilege = Privilege.ADMIN,
            usage = "::splitspawns",
            description = "Splits npc_spawns.json into region-based json (merged loc_data)."
        ) { player, _ ->

            val gson = GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create()
            val sourceFile = File(ServerConstants.CONFIG_PATH + "npc_spawns.json")
            val outputDir = File(ServerConstants.CONFIG_PATH + "npc_spawns/")
            outputDir.mkdirs()

            if (!sourceFile.exists()) {
                player.debug("npc_spawns.json not found.")
                return@define
            }

            val configs = gson.fromJson(FileReader(sourceFile), JsonArray::class.java)
            val regionMap = mutableMapOf<Int, MutableMap<Int, JsonObject>>() // region -> npc_id -> object

            for (configElement in configs) {
                val e = configElement.asJsonObject
                val npcId = e.get("npc_id").asInt
                val npcName = NPCDefinition.forId(npcId)?.name ?: "null"

                val locData = e.get("loc_data").asString
                val points = locData.split("-").map { it.trim() }.filter { it.isNotEmpty() }

                for (point in points) {
                    val tokens = point.removePrefix("{").removeSuffix("}").split(",").map { it.trim() }
                    if (tokens.size < 5) continue

                    val x = tokens[0].toInt()
                    val y = tokens[1].toInt()
                    val regionId = (x shr 6 shl 8) or (y shr 6)

                    val regionEntries = regionMap.computeIfAbsent(regionId) { mutableMapOf() }
                    val npcEntry = regionEntries.computeIfAbsent(npcId) {
                        JsonObject().apply {
                            addProperty("name", npcName)
                            addProperty("npc_id", npcId.toString())
                            addProperty("loc_data", "")
                        }
                    }

                    val updatedLocData = npcEntry.get("loc_data").asString + "$point-"
                    npcEntry.addProperty("loc_data", updatedLocData)
                }
            }

            for ((regionId, npcMap) in regionMap) {
                val outFile = File(outputDir, "region_$regionId.json")
                FileWriter(outFile).use { writer ->
                    gson.toJson(npcMap.values.toList(), writer)
                }
            }

            player.debug("Split [${configs.size()}] NPC spawns into [${regionMap.size}] regions.")
        }

        /*
         * Dump RangeWeapon definitions.
         */

        define(
            name = "dumpranged",
            privilege = Privilege.ADMIN,
            usage = "::dumpranged",
            description = "Dumps all RangeWeapon definitions to a .txt file."
        ) { player, _ ->

            val dump = File("dumps/ranged_weapons_config.txt")
            dump.parentFile.mkdirs()

            val builder = StringBuilder()

            core.game.node.entity.combat.equipment.RangeWeapon.getAll().forEach { weapon ->
                builder.appendLine(weapon.toString())
            }

            dump.writeText(builder.toString())

            player.debug("RangeWeapon definitions dumped to $dump.")
        }

        /*
         * Dump ammunition definitions.
         */

        define(
            name = "dumpammo",
            privilege = Privilege.ADMIN,
            usage = "::dumpammo",
            description = "Dumps all Ammunition definitions to a .txt file."
        ) { player, _ ->

            val dump = File("dumps/ammunition_config.txt")
            dump.parentFile.mkdirs()

            val builder = StringBuilder()

            core.game.node.entity.combat.equipment.Ammunition.getAll().forEach { ammo ->
                builder.appendLine(ammo.toString())
            }

            dump.writeText(builder.toString())

            player.debug("Ammunition definitions dumped to [$dump].")
        }
    }
}
