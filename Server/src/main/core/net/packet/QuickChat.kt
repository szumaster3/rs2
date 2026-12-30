package core.net.packet

import core.api.getQuestPoints
import core.api.getVarbit
import core.api.setVarbit
import core.api.getAttribute
import content.data.GameAttributes
import content.global.activity.champions_challenge.plugin.ChampionDefinition
import core.cache.def.impl.ConfigFileDefinition
import core.cache.def.impl.DataMap
import core.cache.def.impl.ItemDefinition
import content.global.activity.penguin_hide_and_seek.PenguinManager
import content.global.skill.slayer.SlayerManager
import content.global.skill.slayer.Tasks
import core.cache.Cache
import core.cache.CacheFileManager
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import java.nio.ByteBuffer

/**
 * Phrase definitions and client/server parameter widths.
 */
object QuickChat {
    private const val LOCAL_PHRASE_INDEX = 24
    private const val GLOBAL_PHRASE_INDEX = 25
    private const val GLOBAL_PHRASE_FLAG = 0x8000
    private const val PHRASE_GROUP = 1
    private const val LAST_SKILL_VARBIT = 4759

    private val phraseDefinitions = HashMap<Int, PhraseDefinition>()
    private var definitionIndexes: Array<CacheFileManager?>? = null

    private val inputWidths = intArrayOf(2,2,4,0,1,8,0,0,0,0,2,0,0,0,0,0)
    private val outputWidths = intArrayOf(2,2,4,2,1,8,4,1,4,4,2,1,1,1,4,1)
    private val parameterCounts = intArrayOf(1,0,0,0,1,0,2,1,1,1,0,2,0,0,1,0)

    // Enum 1563 keys are independent of persisted Tasks.ordinal values.
    private val slayerKeys = mapOf(
        Tasks.ABERRANT_SPECTRES to 41,
        Tasks.ABYSSAL_DEMONS to 42,
        Tasks.ANKOU to 79,
        Tasks.BANSHEE to 38,
        Tasks.BASILISKS to 43,
        Tasks.BATS to 8,
        Tasks.BEARS to 13,
        Tasks.BIRDS to 5,
        Tasks.BLACK_DEMONS to 30,
        Tasks.BLACK_DRAGONS to 27,
        Tasks.BLOODVELDS to 48,
        Tasks.BLUE_DRAGONS to 25,
        Tasks.BRINE_RATS to 84,
        Tasks.BRONZE_DRAGONS to 58,
        Tasks.CATABLEPONS to 78,
        Tasks.CAVE_BUG to 63,
        Tasks.CAVE_CRAWLERS to 37,
        Tasks.CAVE_HORRORS to 80,
        Tasks.CAVE_SLIMES to 62,
        Tasks.COCKATRICES to 44,
        Tasks.COWS to 6,
        Tasks.CRAWLING_HAND to 39,
        Tasks.CROCODILES to 65,
        Tasks.DAGANNOTHS to 35,
        Tasks.DARK_BEASTS to 66,
        Tasks.DESERT_LIZARDS to 68,
        Tasks.DOG to 22,
        Tasks.DUST_DEVILS to 49,
        Tasks.DWARF to 57,
        Tasks.EARTH_WARRIORS to 54,
        Tasks.ELVES to 56,
        Tasks.FIRE_GIANTS to 16,
        Tasks.FLESH_CRAWLERS to 77,
        Tasks.GARGOYLES to 46,
        Tasks.GHOSTS to 12,
        Tasks.GHOULS to 23,
        Tasks.GOBLINS to 2,
        Tasks.GORAKS to 82,
        Tasks.GREATER_DEMONS to 29,
        Tasks.GREEN_DRAGONS to 24,
        Tasks.HARPIE_BUG_SWARMS to 70,
        Tasks.HELLHOUNDS to 31,
        Tasks.HILL_GIANTS to 14,
        Tasks.HOBGOBLINS to 21,
        Tasks.ICE_FIENDS to 75,
        Tasks.ICE_GIANTS to 15,
        Tasks.ICE_TROLLS to 18,
        Tasks.ICE_WARRIOR to 19,
        Tasks.INFERNAL_MAGES to 40,
        Tasks.IRON_DRAGONS to 59,
        Tasks.JELLIES to 50,
        Tasks.JUNGLE_HORRORS to 81,
        Tasks.KALPHITES to 53,
        Tasks.KURASKS to 45,
        Tasks.LESSER_DEMONS to 28,
        Tasks.MITHRIL_DRAGONS to 94,
        Tasks.MINOTAURS to 76,
        Tasks.MONKEYS to 1,
        Tasks.MOSS_GIANTS to 17,
        Tasks.NECHRYAELS to 52,
        Tasks.OGRES to 20,
        Tasks.OTHERWORDLY_BEING to 55,
        Tasks.PYREFIENDS to 47,
        Tasks.RATS to 3,
        Tasks.ROCK_SLUGS to 51,
        Tasks.SCORPIONS to 7,
        Tasks.SHADE to 64,
        Tasks.SKELETONS to 11,
        Tasks.SPIDERS to 4,
        Tasks.SPIRTUAL_MAGES to 91,
        Tasks.SPIRTUAL_RANGERS to 90,
        Tasks.SPIRTUAL_WARRIORS to 89,
        Tasks.STEEL_DRAGONS to 60,
        Tasks.TROLLS to 18,
        Tasks.TUROTHS to 36,
        Tasks.TZHAAR to 101,
        Tasks.ZYGOMITES to 74,
        Tasks.SHADES to 64,
        Tasks.MOGRES to 67,
        Tasks.SUQAHS to 83,
        Tasks.VAMPIRES to 34,
        Tasks.WATERFIENDS to 88,
        Tasks.WEREWOLFS to 33,
        Tasks.WOLVES to 9,
        Tasks.ZOMBIES to 10,
        Tasks.SKELETAL_WYVERN to 72,
    )

    internal fun slayerKey(task: Tasks?): Int? = if (task == null) 0 else slayerKeys[task]

    /**
     * Updates the context-sensitive skill category after an actual experience gain.
     * Enum 1482 maps server skill IDs to the keys used by enum 1483.
     * The client gives the active activity category precedence over this value.
     */
    fun skillTrained(player: Player, skill: Int) {
        if (skill !in 0 until Skills.NUM_SKILLS) return
        val key = DataMap.get(1482).dataStore[skill] as? Int ?: return
        if (key !in 1..Skills.NUM_SKILLS || DataMap.get(1483).dataStore[key] !is Int) return
        if (getVarbit(player, LAST_SKILL_VARBIT) != key) {
            setVarbit(player, LAST_SKILL_VARBIT, key)
        }
    }

    /**
     * Reuses decoded phrase layouts for the currently loaded cache.
     * Local and global IDs occupy separate namespaces. Missing definitions are
     * not cached, and reopening the cache invalidates all decoded layouts.
     */
    @Synchronized
    private fun phraseDefinition(id: Int): PhraseDefinition? {
        if (id !in 0..0xffff) return null
        val indexes = Cache.getIndexes()
        if (definitionIndexes !== indexes) {
            phraseDefinitions.clear()
            definitionIndexes = indexes
        }
        phraseDefinitions[id]?.let { return it }
        val index = if (id and GLOBAL_PHRASE_FLAG == 0) LOCAL_PHRASE_INDEX else GLOBAL_PHRASE_INDEX
        val data = indexes.getOrNull(index)?.getFileData(PHRASE_GROUP, id and (GLOBAL_PHRASE_FLAG - 1)) ?: return null
        val definition = decodeDefinition(data) ?: return null
        phraseDefinitions[id] = definition
        return definition
    }

    fun encode(player: Player, id: Int, input: ByteArray): ByteArray? {
        val definition = phraseDefinition(id) ?: return null
        return encodePhrase(id, definition, input, ::validateInput) { command, params ->
            when (command) {
                4, 11 -> resolveSkillParameter(player.skills, command, params)
                6 -> resolveSlayerParameter(player, params)
                7 -> if (params[0] == 1564) {
                    val clan = player.communication.clan
                    // The client casts the unsigned byte to int, so negative enum keys
                    // cannot be represented by this command. Do not send 254/255.
                    clan?.getRank(player)?.value?.takeIf { it >= 0 }?.toLong()
                } else null
                8, 9 -> resolveActivityParameter(player, command, params)
                15 -> player.properties.currentCombatLevel.takeIf { it in 3..255 }?.toLong()
                else -> null
            }
        }
    }

    /**
     * Resolves the active Slayer assignment using the native string enum.
     * Key zero selects its default, "nothing", when no assignment remains.
     * Custom assignments without a corresponding cache entry cannot be encoded.
     */
    private fun resolveSlayerParameter(player: Player, params: IntArray): Long? {
        if (params.size != 2 || params[0] != 1563 || params[1] != 395) return null
        val key = slayerKey(SlayerManager.getInstance(player).activeTask) ?: return null
        val names = DataMap.get(params[0])
        if (names.keyType != 'i' || names.valueType != 's') return null
        val name = if (key == 0) names.defaultString else names.dataStore[key] as? String
        return key.toLong().takeIf { !name.isNullOrBlank() && name != "null" }
    }

    /**
     * Resolves activity counters from server-owned state rather than relying on
     * client display variables that may not have been initialized.
     * Unimplemented activities and counters without a reliable source are rejected.
     */
    private fun resolveActivityParameter(player: Player, command: Int, params: IntArray): Long? {
        val id = params.singleOrNull() ?: return null
        val value = when (command) {
            8 -> when (id) {
                101 -> getQuestPoints(player)
                1405 -> player.savedData.activityData.fogRating
                // Mobilising Armies rank and reward credits have no server implementation.
                else -> return null
            }
            9 -> when (id) {
                5505 -> getAttribute(player, "sc:points", 0)
                5276 -> countSpiedPenguins(player)
                6764 -> countDefeatedChampions(player)
                // Fist of Guthix charges and Mobilising Armies investment credits
                // have no active authoritative counter in the current implementation.
                else -> return null
            }
            else -> return null
        }
        return value.toLong().takeIf { value >= 0 }
    }

    /**
     * Counts distinct penguins spotted in the current weekly spawn list.
     * Redeeming Penguin Hide and Seek points does not reset this count.
     */
    private fun countSpiedPenguins(player: Player): Int {
        val username = player.username.lowercase()
        return PenguinManager.penguins.distinct().count { ordinal ->
            PenguinManager.tagMapping[ordinal]?.any { it.asString == username } == true
        }
    }

    /**
     * Counts implemented Champion's Challenges using either saved victory flags
     * or their corresponding revision 578 banner flags, without double counting.
     */
    private fun countDefeatedChampions(player: Player): Int = ChampionDefinition.values().count { champion ->
        if (champion.varbitId == null) {
            getAttribute(player, GameAttributes.ACTIVITY_CHAMPIONS_COMPLETE, false)
        } else {
            listOfNotNull(champion.varbitId, champion.bannerVarbitId).any { id ->
                ConfigFileDefinition.exists(id) && getVarbit(player, id) == 1
            }
        }
    }

    /**
     * Resolves stat_base and enum_string_statbase from the player's unboosted skill level.
     * The latter transmits the level as an enum key, not the displayed text or XP amount.
     * Revision 578 uses enums 808 and 2140 for the next level and its XP interval;
     * their defaults also cover level 99.
     */
    private fun resolveSkillParameter(skills: Skills, command: Int, params: IntArray): Long? {
        val skill = when (command) {
            4 -> params.singleOrNull() ?: return null
            11 -> if (params.size == 2) params[1] else return null
            else -> return null
        }
        if (skill !in 0 until Skills.NUM_SKILLS) return null
        val level = skills.getStaticLevel(skill)
        if (level !in 1..99) return null
        if (command == 11) {
            val values = DataMap.get(params[0])
            if (values.keyType != 'i' || values.valueType != 's') return null
            val text = values.getString(level)
            if (text.isNullOrEmpty() || text == "null") return null
        }
        return level.toLong()
    }

    /**
     * Checks client-selected values against the native Quick Chat dialogs.
     * List entries stop at the first empty string and exclude the sorting marker.
     */
    private fun validateInput(command: Int, params: IntArray, value: Long): Boolean = when (command) {
        0 -> {
            // quickchat_phrase_listdialog exposes at most 249 consecutive entries.
            if (value !in 0L..248L) false else {
                val choices = DataMap.get(params[0])
                choices.valueType == 's' && (0..value.toInt()).all { !choices.getString(it).isNullOrEmpty() }
            }
        }
        1, 10 -> {
            val id = value.toInt()
            val item = ItemDefinition.getDefinitions()[id]
            item != null && item.id == id && item.name.isNotBlank() && !item.name.equals("null", ignoreCase = true) &&
                DataMap.get(1547).getInt(id) == 0 && (command != 10 || item.cacheTradeable)
        }
        // The native count dialog accepts non-negative signed integers.
        2 -> value in 0L..Int.MAX_VALUE.toLong()
        else -> true
    }

    private class Command(val id: Int, val params: IntArray)

    private class PhraseDefinition(
        val commands: List<Command>,
        val inputSize: Int,
        val outputSize: Int,
    )

    internal fun encodeDefinition(id: Int, data: ByteArray, input: ByteArray,
                                  resolve: (Int, IntArray) -> Long? = { _, _ -> null }): ByteArray? =
        encodeValidatedDefinition(id, data, input, { _, _, _ -> true }, resolve)

    /**
     * Encodes a supplied phrase definition without retaining it in the cache.
     */
    internal fun encodeValidatedDefinition(
        id: Int,
        data: ByteArray,
        input: ByteArray,
        validate: (Int, IntArray, Long) -> Boolean,
        resolve: (Int, IntArray) -> Long?,
    ): ByteArray? {
        if (id !in 0..65535) return null
        val definition = decodeDefinition(data) ?: return null
        return encodePhrase(id, definition, input, validate, resolve)
    }

    /**
     * Decodes the static command layout and calculates its wire sizes.
     */
    private fun decodeDefinition(data: ByteArray): PhraseDefinition? {
        return try {
            val buffer = ByteBuffer.wrap(data)
            var textSlots = -1
            var commands = emptyList<Command>()
            while (true) {
                when (buffer.get().toInt() and 255) {
                    0 -> break
                    1 -> {
                        textSlots = 0
                        while (true) {
                            val c = buffer.get().toInt() and 255
                            if (c == 0) break
                            if (c == 60) textSlots++
                        }
                    }
                    2 -> repeat(buffer.get().toInt() and 255) { buffer.short }
                    3 -> commands = List(buffer.get().toInt() and 255) {
                        val command = buffer.short.toInt() and 65535
                        if (command !in parameterCounts.indices) return null
                        Command(command, IntArray(parameterCounts[command]) { buffer.short.toInt() and 65535 })
                    }
                    4 -> Unit
                    else -> return null
                }
            }
            if (buffer.hasRemaining() || textSlots != commands.size) return null
            PhraseDefinition(commands, commands.sumOf { inputWidths[it.id] }, 2 + commands.sumOf { outputWidths[it.id] })
        } catch (_: java.nio.BufferUnderflowException) {
            null
        }
    }

    /**
     * Encodes current player values using the decoded command layout.
     * Only the layout is cached; validation and resolution run for every message.
     */
    private fun encodePhrase(
        id: Int,
        definition: PhraseDefinition,
        input: ByteArray,
        validate: (Int, IntArray, Long) -> Boolean,
        resolve: (Int, IntArray) -> Long?,
    ): ByteArray? {
        if (definition.inputSize != input.size) return null
        val result = ByteBuffer.allocate(definition.outputSize)
        result.putShort(id.toShort())
        var offset = 0
        for (entry in definition.commands) {
            val command = entry.id
            val params = entry.params
            val width = inputWidths[command]
            val outputWidth = outputWidths[command]
            // stat_base has one input byte in the protocol, but its value is server-derived.
            if (width == 0 || command == 4) {
                val value = resolve(command, params) ?: return null
                if (value < 0 || (outputWidth < 8 && value ushr (outputWidth * 8) != 0L)) return null
                for (shift in (outputWidth - 1) downTo 0) result.put((value ushr (shift * 8)).toByte())
            } else {
                var value = 0L
                for (index in offset until offset + width) {
                    value = (value shl 8) or (input[index].toLong() and 255L)
                }
                if (!validate(command, params, value)) return null
                repeat(outputWidth - width) { result.put(0.toByte()) }
                result.put(input, offset, width)
            }
            offset += width
        }
        return result.array()
    }
}
