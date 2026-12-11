package core.cache.def.impl

import core.cache.Cache
import core.cache.misc.buffer.ByteBufferUtils
import java.nio.ByteBuffer

class QuestDefinition private constructor(val id: Int) {
    var name: String? = null
        private set
    var sortName: String? = null
        private set
    var questPoints = 0
        private set
    var members = false
        private set
    var icon = -1
        private set
    data class Progress(val variable: Int, val started: Int, val completed: Int)
    data class SkillRequirement(val skill: Int, val level: Int)
    data class RangeRequirement(val variable: Int, val minimum: Int, val maximum: Int, val description: String)
    var varps = emptyList<Progress>()
        private set
    var varbits = emptyList<Progress>()
        private set
    var prerequisiteQuests = emptyList<Int>()
        private set
    var skills = emptyList<SkillRequirement>()
        private set
    var varpRequirements = emptyList<RangeRequirement>()
        private set
    var varbitRequirements = emptyList<RangeRequirement>()
        private set
    var requiredQuestPoints = 0
        private set
    var category = 0
        private set
    var difficulty = 0
        private set
    var opcode5Value = 0
        private set
    var opcode10Values = emptyList<Int>()
        private set
    var opcode12Value = 0
        private set
    private val parameters = mutableMapOf<Int, Any>()
    val params: Map<Int, Any> get() = parameters.toMap()

    /**
     * Quest-list metadata from enum 2252 and its referenced structs.
     * The journal slot is independent of the quest definition ID.
     */
    val journal: Journal? get() = journalsByQuestId[id]

    /**
     * Skill requirements from both config groups, using the highest level per skill.
     */
    val requiredSkills: List<SkillRequirement> by lazy {
        (skills + journal?.skills.orEmpty()).groupBy { it.skill }
            .map { (skill, requirements) -> SkillRequirement(skill, requirements.maxOf { it.level }) }
    }

    /**
     * Prerequisite quest IDs, resolving the struct's quest-list slots through enum 2252.
     */
    val requiredQuests: List<Int> by lazy {
        (prerequisiteQuests + journal?.prerequisiteSlots.orEmpty().mapNotNull { forSlot(it)?.id }).distinct()
    }

    val minimumQuestPoints: Int get() = maxOf(requiredQuestPoints, journal?.questPoints ?: 0)

    /**
     * Metadata used by the native quest list, overview and objective interfaces.
     * Seasonal entries may exist without a corresponding quest definition.
     */
    class Journal internal constructor(val slot: Int, struct: Struct) {
        val structId = struct.id
        val name = struct.getParam(845, null as String?)
        val sortName = struct.getParam(846, name)
        val category = struct.getParam(856, 0)
        val difficulty = struct.getParam(848, -1)
        val startLocation = struct.getParam(850, -1)
        val locations = (850..854).mapNotNull { param -> struct.getParam(param, -1).takeIf { it != -1 } }
        val hasOverview = struct.getParam(694, 0) == 1
        val overviewStart = struct.getParam(948, null as String?)
        val overviewItems = struct.getParam(949, null as String?)
        val overviewCombat = struct.getParam(950, null as String?)
        val overviewRewards = struct.getParam(951, null as String?)
        val overviewIcon = struct.getParam(952, -1)
        val overviewStartNpc = struct.getParam(691, -1)
        val questPoints = struct.getParam(895, 0)
        val combatLevel = struct.getParam(896, 0)
        val requiresAttackAndStrength = struct.getParam(897, 0) == 1
        val hasSpecialRequirements = struct.getParam(898, 0) == 1
        val requirementSlot = struct.getParam(847, slot)
        val prerequisiteSlots = (859..870).map { struct.getParam(it, -1) }.filter { it != -1 }
        val skills = (871..893 step 2).mapNotNull { param ->
            val skill = struct.getParam(param, -1)
            val level = struct.getParam(param + 1, 0)
            if (skill < 0 || level <= 0) null else SkillRequirement(skill, level)
        }
    }

    internal fun singleProgress(): Progress? {
        if (varps.size + varbits.size != 1) return null
        return varps.singleOrNull() ?: varbits.single()
    }

    internal fun unsharedProgress(): Progress? {
        val progress = singleProgress() ?: return null
        val shared = if (varbits.isNotEmpty()) sharedVarbits else sharedVarps
        return progress.takeUnless { it.variable in shared }
    }

    private fun decode(buffer: ByteBuffer) {
        fun u1() = buffer.get().toInt() and 255
        fun u2() = buffer.short.toInt() and 65535
        fun string() = ByteBufferUtils.getString(buffer)
        fun versionedString(): String { require(u1() == 0); return string() }
        fun progress() = List(u1()) { Progress(u2(), buffer.int, buffer.int) }
        fun ranges() = List(u1()) { RangeRequirement(buffer.int, buffer.int, buffer.int, string()) }
        while (true) {
            when (val opcode = u1()) {
                0 -> { if (sortName == null) sortName = name; require(!buffer.hasRemaining()); return }
                1 -> name = versionedString()
                2 -> sortName = versionedString()
                3 -> varps = progress()
                4 -> varbits = progress()
                5 -> opcode5Value = u2()
                6 -> category = u1()
                7 -> difficulty = u1()
                8 -> members = true
                9 -> questPoints = u1()
                10 -> opcode10Values = List(u1()) { buffer.int }
                12 -> opcode12Value = buffer.int
                13 -> prerequisiteQuests = List(u1()) { u2() }
                14 -> skills = List(u1()) { SkillRequirement(u1(), u1()) }
                15 -> requiredQuestPoints = u2()
                17 -> icon = u2()
                18 -> varpRequirements = ranges()
                19 -> varbitRequirements = ranges()
                249 -> DefinitionParams.read(buffer, parameters)
                else -> error("Unknown quest opcode $opcode for quest $id at ${buffer.position() - 1}")
            }
        }
    }

    companion object {
        @JvmStatic fun fromBytes(id: Int, data: ByteArray): QuestDefinition =
            QuestDefinition(id).apply { decode(ByteBuffer.wrap(data)) }

        @JvmStatic fun forId(id: Int): QuestDefinition? {
            if (id < 0) return null
            return definitions[id]
        }

        private val definitions by lazy { decodeAll() }

        internal val totalQuestPoints by lazy { definitions.values.sumOf { it.questPoints } }

        private val sharedVarps by lazy { sharedVariables { it.varps } }
        private val sharedVarbits by lazy { sharedVariables { it.varbits } }

        private fun sharedVariables(progress: (QuestDefinition) -> List<Progress>): Set<Int> =
            definitions.values.asSequence()
                .flatMap { quest -> progress(quest).asSequence().map { it.variable }.distinct() }
                .groupingBy { it }
                .eachCount()
                .filterValues { it > 1 }
                .keys

        private val definitionsByName by lazy {
            definitions.values.filter { it.name != null }.groupBy { it.name!! }
        }

        @JvmStatic fun forName(name: String): QuestDefinition? =
            definitionsByName[when (name) {
            "Elemental Workshop I" -> "The Elemental Workshop"
            "Elemental Workshop II" -> "The Elemental Workshop 2"
            "Romeo & Juliet" -> "Romeo and Juliet"
            "Watchtower" -> "The Watchtower"
            "Rum Deal" -> "A Rum Deal"
            "The Dig Site" -> "Dig Site"
            "The Fremennik Isles" -> "Fremennik Isles"
            "Darkness of Hallowvale" -> "The Darkness of Hallowvale"
            "Forgettable Tale..." -> "Forgettable Tale of a Drunken Dwarf"
            "Garden of Tranquillity" -> "Garden of Tranquility"
            "Ratcatchers" -> "Rat Catchers"
            "The Slug Menace" -> "Slug Menace"
            "The Great Brain Robbery" -> "Great Brain Robbery"
            "As a First Resort" -> "As A First Resort..."
            "The Tale of the Muspah" -> "Tale of the Muspah"
            "The Curse of Arrav" -> "Curse of Arrav"
            "The Chosen Commander" -> "Chosen Commander"
            else -> name
        }]?.singleOrNull()

        /**
         * Native quest-list slots, including entries without a matching quest config.
         */
        private val journals by lazy {
            DataMap.get(2252).dataStore.mapNotNull { (slot, value) ->
                val structId = value as? Int ?: return@mapNotNull null
                slot to Journal(slot, Struct.get(structId))
            }.toMap()
        }

        private val journalDefinitions by lazy {
            journals.mapNotNull { (slot, journal) ->
                val definition = journal.name?.let { forName(it) } ?: return@mapNotNull null
                slot to definition
            }.toMap()
        }

        private val journalsByQuestId by lazy {
            journalDefinitions.map { (slot, definition) -> definition.id to journals.getValue(slot) }.toMap()
        }

        @JvmStatic fun journalForSlot(slot: Int): Journal? = journals[slot]

        @JvmStatic fun journalSlots(): Set<Int> = journals.keys

        @JvmStatic fun forSlot(slot: Int): QuestDefinition? = journalDefinitions[slot]

        @JvmStatic fun hasJournalEntry(id: Int): Boolean = id in journalsByQuestId

        @JvmStatic fun nameOf(id: Int): String = requireNotNull(forId(id)?.name) { "Missing quest name for cache ID $id" }

        @JvmStatic fun loadAll(): Map<Int, QuestDefinition> = definitions

        private fun decodeAll(): Map<Int, QuestDefinition> {
            val index = checkNotNull(Cache.getIndexes().getOrNull(2)) { "Config index is unavailable" }
            val ids = checkNotNull(index.getFileIds(35)) { "Quest config group is unavailable" }
            return ids.associateWith { fromBytes(it, checkNotNull(index.getFileData(35, it)) { "Missing quest definition $it" }) }
        }
    }
}
