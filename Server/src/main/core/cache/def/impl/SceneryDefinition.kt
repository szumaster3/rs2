package core.cache.def.impl

import core.api.getVarp
import core.cache.Cache
import core.cache.def.Definition
import core.cache.misc.buffer.ByteBufferUtils
import core.game.interaction.OptionHandler
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.world.GameWorld
import java.nio.ByteBuffer
import java.util.HashMap

/**
 * @author Emperor
 */
class SceneryDefinition : Definition<Scenery>() {
    private var cacheParams: MutableMap<Int, Any>? = null

    fun getParam(key: Int, defaultValue: Int): Int = cacheParams?.get(key) as? Int ?: defaultValue
    fun getParam(key: Int, defaultValue: String?): String? = cacheParams?.get(key) as? String ?: defaultValue
    fun getCacheParams(): Map<Int, Any> = cacheParams?.toMap() ?: emptyMap()

    override val examine: String get() = super.examine!!
    var originalColors: ShortArray? = null
        private set
    @JvmField var childrenIds: IntArray? = null
    var animationIds: IntArray? = null
        private set
    var animationWeights: IntArray? = null
        private set
    var firstCursorOption: Int = -1
        private set
    var firstCursorId: Int = -1
        private set
    var secondCursorOption: Int = -1
        private set
    var secondCursorId: Int = -1
        private set
    var animationWeightTotal: Int = 0
        private set
    var hideInSceneModeOne: Boolean = false
        private set
    var dynamicShadows: Boolean = true
        private set
    var sceneKeyFlag: Boolean = false
        private set
    var rotateMapScene: Boolean = false
        private set
    var forceDynamic: Boolean = false
        private set
    var flipMapScene: Boolean = false
        private set
    var mapSceneRotationOffset: Int = 0
        private set
    var backgroundSoundVolume: Int = 255
        private set
    var mapSceneId: Int = -1
        private set
    var mapElementId: Int = -1
        private set
    var questIds: IntArray? = null
        private set
    var modelIds: IntArray? = null
        private set
    var modelConfiguration: IntArray? = null
    var mirrored: Boolean = false
    var contrast: Int = 0
        private set
    var resizeY: Int = 128
        private set
    @JvmField var secondBool: Boolean = false
    var supportsItems: Int = -1
        private set
    @JvmField var notClipped: Boolean = false
    private var recolourPaletteIndices: ByteArray? = null
    var backgroundSoundIds: IntArray? = null
        private set
    var backgroundSoundId: Int = -1
        private set
    var varbitID: Int = -1
        private set
    var modifiedColors: ShortArray? = null
        private set
    var shareLight: Boolean = false
    @JvmField var projectileClipped: Boolean = true
    var sceneEntityFlag: Boolean = false
    @JvmField var sizeY: Int = 1
    var castsShadow: Boolean = true
    var membersOnly: Boolean = false
    var occlusionMode: Int = -1
        private set
    @JvmField var animationId: Int = -1
    var ambient: Int = 0
        private set
    @JvmField var clipType: Int = 2
    var terrainContourValue: Int = -1
        private set
    var offsetX: Int = 0
        private set
    var offsetY: Int = 0
        private set
    @JvmField var sizeX: Int = 1
    var wallWidth: Int = 16
        private set
    @JvmField var interactable: Int = -1
    var randomAnimationFrame: Boolean = true
    var configId: Int = -1
        private set
    var backgroundSoundMinDelay: Int = 0
        private set
    var resizeX: Int = 128
        private set
    var backgroundSoundRange: Int = 0
        private set
    var backgroundSoundMaxDelay: Int = 0
        private set
    private var terrainContourMode: Byte = 0.toByte()
    var offsetZ: Int = 0
        private set
    var resizeZ: Int = 128
        private set
    private var retextureDestination: ShortArray? = null
    private var retextureSource: ShortArray? = null
    var walkingFlag: Int = 0
        private set
    val configFile: ConfigFileDefinition?
        get() {
            if (varbitID != -1) {
                return ConfigFileDefinition.forSceneryId(varbitID)
            }
            return null
        }

    init {
        options = arrayOfNulls<String>(5)
        name = "null"
        walkingFlag = 0
    }
    internal fun configureObject(allowMembers: Boolean = true) {
        if (interactable == -1) {
            interactable = 0
            if (modelIds != null && (modelConfiguration == null || modelConfiguration!![0] == 10)) {
                interactable = 1
            }
            for (i in 0..4) {
                if (options[i] != null) {
                    interactable = 1
                    break
                }
            }
        }
        if (supportsItems == -1) {
            supportsItems = if (clipType == 0) 0 else 1
        }
        if (notClipped) {
            if (name.equals("Bank booth", ignoreCase = true)) notClipped = false
            else clipType = 0
            projectileClipped = false
        }
        if (!allowMembers && membersOnly) {
            questIds = null
            // Definition.options is non-null on the server; empty slots represent no actions.
            options = arrayOfNulls(5)
        }
    }

    fun hasActions(): Boolean {
        if (interactable > 0) {
            return true
        }
        return hasMorphOptions(false)
    }

    // Map loading must retain the wrapper if any selectable definition has an option.
    // Static327 resolves one morph for the current menu; loading cannot assume varp=0 forever.
    fun hasMorphOptions(examine: Boolean): Boolean {
        if (hasOptions(examine)) return true
        return childrenIds?.any { it >= 0 && it != id && forId(it).hasOptions(examine) } == true
    }

    // Client LocType.method1533 returns null when both the indexed and fallback morph are absent.
    fun getVisibleMorphId(player: Player?): Int {
        if (childrenIds == null || childrenIds!!.isEmpty()) return id
        var configValue = -1
        if (player != null) {
            if (varbitID != -1) {
                configValue = ConfigFileDefinition.forSceneryId(varbitID).getValue(player)
            } else if (configId != -1) {
                configValue = getVarp(player, configId)
            }
        } else if (varbitID != -1 || configId != -1) {
            configValue = 0
        }
        return getMorphIdAtIndex(configValue)
    }

    fun getChildObject(player: Player?): SceneryDefinition {
        val childId = getVisibleMorphId(player)
        // Resolving a player's morph must not mutate the shared definition of another wrapper.
        return if (childId == -1 || childId == id) this else forId(childId)
    }

    private fun getMorphIdAtIndex(index: Int): Int {
        val ids = childrenIds ?: return id
        if (ids.isEmpty()) return id
        return if (index !in 0 until ids.lastIndex || ids[index] == -1) ids.last() else ids[index]
    }

    fun getChildObjectAtIndex(index: Int): SceneryDefinition {
        val childId = getMorphIdAtIndex(index)
        // Farming/map callers retain their historical non-null definition API.
        return if (childId == -1 || childId == id) this else forId(childId)
    }

    fun isMirrored(): Boolean = mirrored
    fun isCastsShadow(): Boolean = castsShadow
    fun isShareLight(): Boolean = shareLight
    fun isRandomAnimationFrame(): Boolean = randomAnimationFrame
    fun getTerrainContourMode(): Byte = terrainContourMode
    fun getRecolourPaletteIndices(): ByteArray? = recolourPaletteIndices
    fun getRetextureSource(): ShortArray? = retextureSource
    fun getRetextureDestination(): ShortArray? = retextureDestination

    fun hasAction(optionName: String?): Boolean = options.any { it?.equals(optionName, ignoreCase = true) == true }

    fun isSecondBool(): Boolean = secondBool

    fun isFirstBool(): Boolean = notClipped

    fun isProjectileClipped(): Boolean = projectileClipped

    fun getAddObjectCheck(): Int = animationId

    fun getChildrenIds(): IntArray? = childrenIds

    fun getSizeY(): Int = sizeY

    fun getSizeX(): Int = sizeX

    fun getInteractable(): Int = interactable

    fun getClipType(): Int = clipType

    companion object {
        private val definitions: MutableMap<Int, SceneryDefinition> = HashMap<Int, SceneryDefinition>()

        @JvmStatic
        fun getDefinitions(): MutableMap<Int, SceneryDefinition> = definitions
        private val OPTION_HANDLERS: MutableMap<String, OptionHandler?> = HashMap<String, OptionHandler?>()
        @Throws(Throwable::class)
        @JvmStatic
        fun parse() {
            definitions.clear()
            val allowMembers = GameWorld.settings?.isMembers ?: true
            for (objectId in 0 until Cache.getObjectDefinitionsSize()) {
                val data = Cache.getIndexes()[16]!!.getFileData(getContainerId(objectId), objectId and 0xff, null)
                if (data == null) {
                    SceneryDefinition.getDefinitions().put(objectId, SceneryDefinition().apply { id = objectId; configureObject(allowMembers) })
                    continue
                }
                var def = SceneryDefinition.parseDefinition(objectId, ByteBuffer.wrap(data), allowMembers)

                SceneryDefinition.getDefinitions().put(objectId, def)
            }
        }

        @JvmStatic
        fun forId(objectId: Int): SceneryDefinition {
            var def = definitions.get(objectId)
            if (def != null) {
                return def
            }
            def = SceneryDefinition()
            definitions[objectId] = def
            def.id = objectId
            def.configureObject(GameWorld.settings?.isMembers ?: true)
            return def
        }

        @JvmStatic
        @JvmOverloads
        fun parseDefinition(objectId: Int, buffer: ByteBuffer, allowMembers: Boolean = true, replaceModels: Boolean = false): SceneryDefinition {
            var def = SceneryDefinition()
            def.id = objectId
            while (true) {
                if (!buffer.hasRemaining()) {
                    error("Missing terminator for object $objectId")
                }
                var opcode = buffer.get().toInt() and 0xFF
                if (opcode == 1 || opcode == 5) {
                    var length = buffer.get().toInt() and 0xff
                    if (length == 0) continue
                    if (def.modelIds == null || replaceModels) {
                        def.modelIds = IntArray(length)
                        def.modelConfiguration = if (opcode == 1) IntArray(length) else null
                        for (i in 0 until length) {
                            def.modelIds!![i] = buffer.getShort().toInt() and 0xFFFF
                            if (opcode == 1) {
                                def.modelConfiguration!![i] = buffer.get().toInt() and 0xFF
                            }
                        }
                    } else {
                        buffer.position(buffer.position() + (length * (if (opcode == 1) 3 else 2)))
                    }
                } else if (opcode == 2) {
                    def.name = ByteBufferUtils.getString(buffer)
                } else if (opcode == 14) {
                    def.sizeX = buffer.get().toInt() and 0xFF
                } else if (opcode == 15) {
                    def.sizeY = buffer.get().toInt() and 0xFF
                } else if (opcode == 17) {
                    def.projectileClipped = false
                    def.clipType = 0
                } else if (opcode == 18) {
                    def.projectileClipped = false
                } else if (opcode == 19) {
                    def.interactable = buffer.get().toInt() and 0xFF
                } else if (opcode == 21) {
                    def.terrainContourMode = 1.toByte()
                } else if (opcode == 22) {
                    def.shareLight = true
                } else if (opcode == 23) {
                    def.occlusionMode = 1
                } else if (opcode == 24) {
                    def.animationId = buffer.getShort().toInt() and 0xFFFF
                    if (def.animationId == 65535) {
                        def.animationId = -1
                    }
                } else if (opcode == 27) {
                    def.clipType = 1
                } else if (opcode == 28) {
                    def.wallWidth = buffer.get().toInt() and 0xFF
                } else if (opcode == 29) {
                    def.ambient = buffer.get().toInt()
                } else if (opcode == 39) {
                    def.contrast = buffer.get() * 5
                } else if (opcode in 30..34 || opcode in 150..154) {
                    val slot = if (opcode >= 150) opcode - 150 else opcode - 30
                    def.options[slot] = ByteBufferUtils.getString(buffer)
                    if (opcode >= 150 && !allowMembers) def.options[slot] = null
                } else if (opcode == 40) {
                    var length = buffer.get().toInt() and 0xFF
                    def.originalColors = ShortArray(length)
                    def.modifiedColors = ShortArray(length)
                    for (i in 0 until length) {
                        def.originalColors!![i] = buffer.getShort()
                        def.modifiedColors!![i] = buffer.getShort()
                    }
                } else if (opcode == 41) {
                    var length = buffer.get().toInt() and 0xFF
                    def.retextureSource = ShortArray(length)
                    def.retextureDestination = ShortArray(length)
                    for (i in 0 until length) {
                        def.retextureSource!![i] = buffer.getShort()
                        def.retextureDestination!![i] = buffer.getShort()
                    }
                } else if (opcode == 42) {
                    var length = buffer.get().toInt() and 0xFF
                    def.recolourPaletteIndices = ByteArray(length)
                    for (i in 0 until length) {
                        def.recolourPaletteIndices!![i] = buffer.get()
                    }
                } else if (opcode == 62) {
                    def.mirrored = true
                } else if (opcode == 64) {
                    def.castsShadow = false
                } else if (opcode == 65) {
                    def.resizeX = buffer.getShort().toInt() and 0xFFFF
                } else if (opcode == 66) {
                    def.resizeY = buffer.getShort().toInt() and 0xFFFF
                } else if (opcode == 67) {
                    def.resizeZ = buffer.getShort().toInt() and 0xFFFF
                } else if (opcode == 69) {
                    def.walkingFlag = buffer.get().toInt() and 0xFF
                } else if (opcode == 70) {
                    def.offsetX = buffer.getShort().toInt()
                } else if (opcode == 71) {
                    def.offsetY = buffer.getShort().toInt()
                } else if (opcode == 72) {
                    def.offsetZ = buffer.getShort().toInt()
                } else if (opcode == 73) {
                    def.secondBool = true
                } else if (opcode == 74) {
                    def.notClipped = true
                } else if (opcode == 75) {
                    def.supportsItems = buffer.get().toInt() and 0xFF
                } else if (opcode == 77 || opcode == 92) {
                    def.varbitID = buffer.getShort().toInt() and 0xFFFF
                    if (def.varbitID == 65535) {
                        def.varbitID = -1
                    }
                    def.configId = buffer.getShort().toInt() and 0xFFFF
                    if (def.configId == 65535) {
                        def.configId = -1
                    }
                    var defaultId = -1
                    if (opcode == 92) {
                        defaultId = buffer.getShort().toInt() and 0xFFFF
                        if (defaultId == 65535) {
                            defaultId = -1
                        }
                    }
                    var childrenAmount = buffer.get().toInt() and 0xFF
                    def.childrenIds = IntArray(childrenAmount + 2)
                    var index = 0
                    while (childrenAmount >= index) {
                        def.childrenIds!![index] = buffer.getShort().toInt() and 0xFFFF
                        if (def.childrenIds!![index] == 65535) {
                            def.childrenIds!![index] = -1
                        }
                        index++
                    }
                    def.childrenIds!![childrenAmount + 1] = defaultId
                } else if (opcode == 78) {
                    def.backgroundSoundId = buffer.getShort().toInt() and 0xFFFF
                    def.backgroundSoundRange = buffer.get().toInt() and 0xFF
                } else if (opcode == 79) {
                    def.backgroundSoundMinDelay = buffer.getShort().toInt() and 0xFFFF
                    def.backgroundSoundMaxDelay = buffer.getShort().toInt() and 0xFFFF
                    def.backgroundSoundRange = buffer.get().toInt() and 0xFF
                    var length = buffer.get().toInt() and 0xFF
                    def.backgroundSoundIds = IntArray(length)
                    for (i in 0 until length) {
                        def.backgroundSoundIds!![i] = buffer.getShort().toInt() and 0xFFFF
                    }
                } else if (opcode == 81) {
                    def.terrainContourMode = 2.toByte()
                    def.terrainContourValue = (256 * (buffer.get().toInt() and 0xFF)).toShort().toInt()
                } else if (opcode == 82) {
                    def.hideInSceneModeOne = true
                } else if (opcode == 88) {
                    def.dynamicShadows = false
                } else if (opcode == 89) {
                    def.randomAnimationFrame = false
                } else if (opcode == 90) {
                    def.sceneEntityFlag = true
                } else if (opcode == 91) {
                    def.membersOnly = true
                } else if (opcode == 93) {
                    def.terrainContourMode = 3.toByte()
                    def.terrainContourValue = buffer.getShort().toInt()
                } else if (opcode == 94) {
                    def.terrainContourMode = 4.toByte()
                } else if (opcode == 95) {
                    def.terrainContourMode = 5.toByte()
                } else if (opcode == 96) {
                    def.sceneKeyFlag = true
                } else if (opcode == 97) {
                    def.rotateMapScene = true
                } else if (opcode == 98) {
                    def.forceDynamic = true
                } else if (opcode == 99) {
                    def.firstCursorOption = buffer.get().toInt() and 0xff
                    def.firstCursorId = buffer.short.toInt() and 0xffff
                } else if (opcode == 100) {
                    def.secondCursorOption = buffer.get().toInt() and 0xff
                    def.secondCursorId = buffer.short.toInt() and 0xffff
                } else if (opcode == 101) {
                    def.mapSceneRotationOffset = buffer.get().toInt() and 0xff
                } else if (opcode == 103) {
                    def.occlusionMode = 0
                } else if (opcode == 104) {
                    def.backgroundSoundVolume = buffer.get().toInt() and 0xff
                } else if (opcode == 105) {
                    def.flipMapScene = true
                } else if (opcode == 102) {
                    def.mapSceneId = buffer.short.toInt() and 0xffff
                } else if (opcode == 107) {
                    def.mapElementId = buffer.short.toInt() and 0xffff
                } else if (opcode == 106) {
                    val count = buffer.get().toInt() and 0xff
                    val ids = IntArray(count)
                    val weights = IntArray(count)
                    for (index in ids.indices) {
                        ids[index] = buffer.short.toInt() and 0xffff
                        weights[index] = buffer.get().toInt() and 0xff
                        def.animationWeightTotal += weights[index]
                    }
                    def.animationIds = ids
                    def.animationWeights = weights
                } else if (opcode == 160) {
                    def.questIds = IntArray(buffer.get().toInt() and 0xff) { buffer.short.toInt() and 0xffff }
                } else if (opcode == 249) {
                    def.cacheParams = DefinitionParams.read(buffer, def.cacheParams)
                } else {
                    if (opcode != 0) {
                        error("Object $objectId: unknown opcode $opcode at ${buffer.position() - 1}")
                    }
                    break
                }
            }
            def.configureObject(allowMembers)
            return def
        }

        @JvmStatic
        fun findMorphVarbit(objectId: Int, acceptedVarbits: Set<Int>): Int {
            val direct = forId(objectId).varbitID
            if (direct in acceptedVarbits) return direct
            val candidates = definitions.values.asSequence()
                .filter { it.varbitID in acceptedVarbits && it.childrenIds?.contains(objectId) == true }
                .map { it.varbitID }.distinct().take(2).toList()
            return candidates.singleOrNull() ?: -1
        }

        @JvmStatic
        fun getOptionHandler(nodeId: Int, name: String?): OptionHandler? =
            forId(nodeId).getConfiguration<OptionHandler>("option:$name") ?: OPTION_HANDLERS[name]

        @JvmStatic
        fun setOptionHandler(name: String, handler: OptionHandler?): Boolean = OPTION_HANDLERS.put(name, handler) != null

        @JvmStatic
        fun getContainerId(id: Int): Int = id.ushr(8)
    }
}
