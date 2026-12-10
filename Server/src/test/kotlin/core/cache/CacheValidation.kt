package core.cache

import core.cache.def.impl.*
import core.cache.misc.ContainersInformation
import core.cache.misc.buffer.ByteBufferUtils
import core.game.system.config.XteaParser
import core.tools.StringUtils
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer

object CacheValidation {
    @JvmStatic
    fun main(args: Array<String>) {
        val data = File(args.firstOrNull() ?: "data")
        val cacheDirectory = File(data, "cache")
        Cache.openIndexes(cacheDirectory.path)
        var failures = validateGroups(cacheDirectory)
        val configs = requireNotNull(Cache.getIndexes()[2])
        fun verifyQuests(ids: IntArray?) {
            ids?.forEach { check(configs.validFile(35, it)) { "missing quest definition $it" } }
        }

        fun scan(name: String, index: Int, onlyGroup: Int? = null, decode: (Int, Int, ByteBuffer) -> Unit) {
            val manager = requireNotNull(Cache.getIndexes()[index])
            val groups = onlyGroup?.let { intArrayOf(it) } ?: manager.information.containersIndexes
            var expected = 0
            var loaded = 0
            for (group in groups) {
                for (file in requireNotNull(manager.getFileIds(group))) {
                    expected++
                    var buffer: ByteBuffer? = null
                    try {
                        buffer = ByteBuffer.wrap(requireNotNull(manager.getFileData(group, file)))
                        decode(group, file, buffer)
                        check(!buffer.hasRemaining()) { "${buffer.remaining()} trailing bytes" }
                        loaded++
                    } catch (e: Exception) {
                        System.err.println("$name $index/$group/$file offset=${buffer?.position()}: $e")
                    }
                }
            }
            failures += expected - loaded
            println("$name $loaded/$expected")
        }

        scan("Item", 19) { g, f, b -> verifyQuests(ItemDefinition.parseDefinition(g shl 8 or f, b).questIds) }
        scan("NPC", 18) { g, f, b -> verifyQuests(NPCDefinition(g shl 7 or f).apply { parse(b) }.questIds) }
        scan("Loc", 16) { g, f, b -> verifyQuests(SceneryDefinition.parseDefinition(g shl 8 or f, b).questIds) }
        scan("Seq", 20) { _, _, b -> AnimationDefinition().readValueLoop(b) }
        scan("SpotAnim", 21) { _, _, b -> GraphicDefinition().readValueLoop(b) }
        scan("BAS", 2, 32) { _, _, b -> RenderAnimationDefinition().parse(b) }
        scan("IDK", 2, 3) { _, _, b -> ClothDefinition().load(b) }
        scan("Varbit", 22) { g, f, b ->
            val varbit = ConfigFileDefinition(g shl 10 or f).apply { decode(b) }
            check(configs.validFile(16, varbit.varpId)) { "missing varp ${varbit.varpId}" }
            check(varbit.startBit in 0..31 && varbit.endBit in varbit.startBit..31)
        }
        scan("Varp", 2, 16) { _, _, b -> VarpDefinition().decode(b) }
        // Byte-array APIs: verify decoding, not their internal buffer consumption.
        fun bytes(buffer: ByteBuffer): ByteArray = ByteArray(buffer.remaining()).also { buffer.get(it) }
        scan("Inv", 2, 5) { _, f, b -> InvDefinition.parse(f, bytes(b)) }
        scan("Param", 2, 11) { _, f, b -> ParamDefinition.parse(f, bytes(b)) }
        scan("Varc", 2, 19) { _, _, b -> VarcDefinition.parse(bytes(b)) }
        scan("Cursor", 2, 33) { _, f, b -> CursorDefinition.parse(f, bytes(b)) }
        scan("Quest", 2, 35) { _, f, b -> QuestDefinition.fromBytes(f, bytes(b)) }
        scan("Struct", 2, 26) { _, f, b -> Struct.decode(f, b) }
        scan("Enum", 17) { g, f, b -> DataMap.decode(g shl 8 or f, b) }
        scan("Interface", 3) { g, f, b ->
            IfaceDefinition.decodeComponent(IfaceDefinition().apply { id = g shl 16 or f }, b)
            val child = requireNotNull(IfaceDefinition.forId(g, f))
            check(child.id == (g shl 16 or f) && child.parent == g && child.type != null)
        }

        XteaParser.REGION_XTEA.clear()
        XteaParser().load(File(data, "configs/xteas.json").path)
        val maps = requireNotNull(Cache.getIndexes()[5])
        val info = maps.information
        val byHash = info.containersIndexes.associateBy { info.containers[it]!!.nameHash }
        var landscapes = 0
        var decoded = 0
        var terrainGroups = 0
        var decodedTerrain = 0
        var withoutKey = 0
        var unusedKeys = 0
        for (region in 0..0xffff) {
            val terrain = byHash[StringUtils.getNameHash("m${region ushr 8}_${region and 255}")]
            if (terrain != null) {
                terrainGroups++
                if (maps.getFileData(terrain, 0)?.isNotEmpty() == true) decodedTerrain++
                else System.err.println("terrain region=$region group=$terrain: cannot unpack")
            }
            val name = "l${region ushr 8}_${region and 255}"
            val group = byHash[StringUtils.getNameHash(name)]
            val key = XteaParser.REGION_XTEA[region]
            if (group == null) {
                if (key != null) unusedKeys++
                continue
            }
            landscapes++
            if (key == null) withoutKey++
            try {
                val content = requireNotNull(maps.getFileData(group, 0, key))
                val buffer = ByteBuffer.wrap(content)
                while (ByteBufferUtils.getBigSmart(buffer) != 0) {
                    while (ByteBufferUtils.getSmart(buffer) != 0) buffer.get()
                }
                check(!buffer.hasRemaining()) { "trailing landscape bytes: ${buffer.remaining()}" }
                decoded++
            } catch (e: Exception) {
                System.err.println("$name group=$group suppliedKey=${key != null}: $e")
            }
        }
        failures += landscapes - decoded + terrainGroups - decodedTerrain
        println("Terrain $decodedTerrain/$terrainGroups")
        println("Landscape $decoded/$landscapes (without key=$withoutKey, keys without group=$unusedKeys)")
        check(failures == 0) { "$failures records failed validation" }
    }

    private fun validateGroups(directory: File): Int {
        val master = ByteBuffer.wrap(Cache.generateReferenceData())
        val managers = Cache.getIndexes()
        check(master.remaining() == managers.size * 8) { "Invalid master index size" }
        var references = 0
        var groups = 0
        var validGroups = 0
        RandomAccessFile(File(directory, "main_file_cache.idx255"), "r").use { index ->
            RandomAccessFile(File(directory, "main_file_cache.dat2"), "r").use { data ->
                val reference = CacheFile(255, index, data, 500000, ByteArray(520))
                for ((id, manager) in managers.withIndex()) {
                    val table = ContainersInformation(requireNotNull(reference.getContainerData(id)) {
                        "Cannot read reference table 255/$id"
                    })
                    val crc = master.int
                    val revision = master.int
                    if (crc == table.informationContainer.crc && revision == table.revision) references++
                    else System.err.println("Master index $id: CRC or revision mismatch")
                    for (group in table.containersIndexes) {
                        groups++
                        if (manager?.cacheFile?.getContainerData(group) != null) validGroups++
                        else System.err.println("Group $id/$group: invalid sector chain, CRC, revision or missing data")
                    }
                }
            }
        }
        println("Reference tables $references/${managers.size}")
        println("Group integrity $validGroups/$groups")
        return managers.size - references + groups - validGroups
    }
}
