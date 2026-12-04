package core.game.node.entity.player.link.quest

import com.google.gson.JsonObject
import content.global.plugins.iface.tab.ObjectiveInterface
import core.cache.def.impl.VarpDefinition
import core.cache.def.impl.ConfigFileDefinition
import core.api.log
import core.api.getVarp
import core.api.getVarbit
import core.cache.def.impl.QuestDefinition
import core.api.setVarbit
import core.api.setVarp
import core.game.node.entity.player.Player
import core.tools.Log

/**
 * Manages the systems/players quest repository.
 * @author Vexia
 */
class QuestRepository(private val player: Player) {

    companion object {
        private val QUESTS: MutableMap<String, Quest> = sortedMapOf()

        @JvmStatic
        fun register(quest: Quest) {
            val existing = QUESTS.values.firstOrNull { it.index == quest.index }
            if (existing === quest) return
            check(existing == null) { "Duplicate quest definition ${quest.index}" }
            QUESTS[quest.name] = quest
        }

        @JvmStatic
        fun getQuests(): Map<String, Quest> = QUESTS
    }

    private val quests: MutableMap<Int, Int> = HashMap()
    private val adminStages = mutableSetOf<Int>()
    var points: Int = 0

    init {
        for (quest in QUESTS.values) {
            quests[quest.index] = 0
        }
    }

    /**
     * Parse quest data.
     */
    fun parse(questData: JsonObject) {
        points = questData.get("points").asInt
        val questArray = questData.getAsJsonArray("questStages")

        for (i in 0 until questArray.size()) {
            val quest = questArray[i].asJsonObject
            val questId = quest.get("questId").asInt
            val questStage = quest.get("questStage").asInt
            quests[questId] = questStage
            if (quest.get("adminOverride")?.asBoolean == true && QuestDefinition.hasJournalEntry(questId)) {
                adminStages.add(questId)
            }
        }

        syncPoints()
    }

    /**
     * Synchronize the quest tab.
     */
    fun syncronizeTab(player: Player) {
        setVarp(player, 101, points)
        setVarp(player, 904, QuestDefinition.loadAll().values.sumOf { it.questPoints })

        for (quest in QUESTS.values) {
            val stage = getStage(quest)
            val definition = checkNotNull(quest.definition)
            val progress = definition.varps + definition.varbits
            // Shared/multi-variable quests require their existing explicit gameplay configuration.
            val native = progress.singleOrNull()
            val shared = native != null && QuestDefinition.loadAll().values.any { other ->
                other.id != definition.id && (if (definition.varbits.isNotEmpty()) other.varbits else other.varps).any { it.variable == native.variable }
            }
            val custom = quest.javaClass.getMethod("getConfig", Player::class.java, Int::class.javaPrimitiveType!!).declaringClass != Quest::class.java
            if (native != null && !shared && !custom) {
                val bit = definition.varbits.isNotEmpty()
                val current = if (bit) getVarbit(player, native.variable) else getVarp(player, native.variable)
                val value = when {
                    stage == 0 -> 0
                    stage >= 100 -> maxOf(current, native.completed)
                    current in native.started until native.completed -> current
                    else -> native.started
                }
                if (bit) setVarbit(player, native.variable, value) else setVarp(player, native.variable, value)
                quest.updateVarps(player)
                continue
            }
            val config = quest.getConfig(player, stage)

            // {questVarpId, questVarbitId, valueToSet}
            if (config.size == 3) {
                // Set quests with VARPBIT, ignoring the VARP value.
                setVarbit(player, config[1], config[2])
            } else {
                // Original VARP quests: {questVarpId, valueToSet}
                if (!VarpDefinition.exists(config[0])) {
                    log(javaClass, Log.WARN, "Quest ${quest.name}: unmapped varp ${config[0]}")
                } else {
                    setVarp(player, config[0], config[1])
                }
            }

            quest.updateVarps(player)
        }
        // Apply only explicit command overrides after normal quest-specific configuration.
        // Cache-only quests have no gameplay plugin, but their list status is still persisted.
        for (id in adminStages) {
            val definition = QuestDefinition.forId(id) ?: continue
            synchronizeStage(definition, getStage(id))
        }
        // ql4_init registers this varp as the quest list refresh trigger.
        setVarp(player, 1384, getVarp(player, 1384) xor 1)
        ObjectiveInterface.questChanged(player)
    }

    /**
     * Sets the quest stage, allowing only forward progression.
     */
    fun setStage(quest: Quest, stage: Int) {
        val oldStage = getStage(quest)

        if (oldStage < stage) {
            adminStages.remove(quest.index)
            quests[quest.index] = stage
        } else {
            log(
                this.javaClass,
                Log.WARN,
                "Nonmonotonic QuestRepository.setStage call for player " + "\"${player.name}\", quest \"${quest.name}\", " + "old stage $oldStage, new stage $stage"
            )
        }
    }

    /**
     * Sets the quest stage without progression restrictions.
     */
    fun setStageNonmonotonic(quest: Quest, stage: Int) {
        adminStages.remove(quest.index)
        quests[quest.index] = stage
    }

    private fun writeVarp(variable: Int, value: Int) {
        if (getVarp(player, variable) != value) {
            setVarp(player, variable, value, player.saveVarp[variable] == true)
        }
    }

    private fun writeVarbit(variable: Int, value: Int) {
        if (!ConfigFileDefinition.exists(variable) || getVarbit(player, variable) == value) return
        val definition = ConfigFileDefinition.forId(variable)
        setVarbit(player, definition, value, player.saveVarp[definition.varpId] == true)
    }

    /**
     * QuestDefinition is the source of progress data; only ql4_getprogress differences are handled here.
     */
    private fun synchronizeStage(definition: QuestDefinition, stage: Int) {
        val wanted = when {
            stage == 0 -> 0
            stage >= 100 -> 2
            else -> 1
        }
        if (definition.id !in setOf(8, 31, 63, 92)) {
            val config = (definition.varps + definition.varbits).singleOrNull() ?: return
            // In Aid of the Myreque: the quest list reads the packed progress bits of varp 705.
            val bit = definition.varbits.isNotEmpty() || definition.id == 21
            val variable = if (definition.id == 21) 1990 else config.variable
            val current = if (bit) getVarbit(player, variable) else getVarp(player, variable)
            // ql4_getprogress_detail uses a different minimum for a few quests.
            val listStarted = when (definition.id) {
                129 -> 9
                89, 115, 169 -> 3
                41, 18 -> 10
                122, 33 -> 2
                else -> 1
            }
            // The quest-list completion thresholds differ from QuestDefinition in these cases.
            val listCompleted = when (definition.id) {
                93 -> 10  // Waterfall Quest
                146 -> 280 // One Small Favour
                100 -> 15 // Regicide
                109 -> 150 // Perils of Ice Mountain
                4 -> 100 // Rocking Out
                14 -> 80 // Spirit of Summer
                35 -> 90 // Forgiveness of a Chaos Dwarf
                else -> config.completed
            }
            val started = maxOf(config.started, listStarted)
            val completed = maxOf(config.completed, listCompleted)
            val value = when (wanted) {
                0 -> 0
                1 -> if (current in started until minOf(config.completed, listCompleted)) current else started
                else -> maxOf(current, completed)
            }
            if (bit) writeVarbit(variable, value) else writeVarp(variable, value)
            return
        }
        // Special progress rules in ql4_getprogress. Preserve unrelated packed bits.
        when (definition.id) {
            63 -> { // Shield of Arrav: either gang's completion is sufficient.
                val phoenix = getVarp(player, 145)
                val blackArm = getVarp(player, 146)
                val status = when {
                    phoenix == 0 && blackArm == 0 -> 0
                    phoenix < 7 && blackArm < 4 -> 1
                    else -> 2
                }
                if (status != wanted) when (wanted) {
                    0 -> { writeVarp(145, 0); writeVarp(146, 0) }
                    1 -> {
                        if (blackArm > 0 && phoenix == 0) writeVarp(146, 1)
                        else { writeVarp(145, 1); if (blackArm >= 4) writeVarp(146, 0) }
                    }
                    2 -> if (blackArm > 0 && phoenix == 0) writeVarp(146, 4) else writeVarp(145, 7)
                    else -> Unit
                }
            }
            92 -> { // Creature of Fenkenstrain.
                val current = getVarp(player, 399)
                val status = when {
                    current > 6 -> 2
                    current == 0 && getVarbit(player, 203) == 0 -> 0
                    else -> 1
                }
                if (status != wanted) when (wanted) {
                    0 -> { writeVarp(399, 0); writeVarbit(203, 0) }
                    1 -> writeVarp(399, 1)
                    2 -> writeVarp(399, 8)
                    else -> Unit
                }
            }
            8 -> { // Elemental Workshop I: start bit 1, completion bit 20.
                val current = getVarp(player, 299)
                val started = 1 shl 1
                val completed = 1 shl 20
                val status = when {
                    current and completed != 0 -> 2
                    current and started != 0 -> 1
                    else -> 0
                }
                if (status != wanted) {
                    val cleared = current and (started or completed).inv()
                    writeVarp(299, cleared or when (wanted) {
                        0 -> 0
                        1 -> started
                        else -> started or completed
                    })
                }
            }
            31 -> { // Underground Pass: varp 161 and start bit 11 in varp 162.
                val current = getVarp(player, 161)
                val flags = getVarp(player, 162)
                val started = 1 shl 11
                val status = when {
                    current == 10 -> 2
                    flags and started == 0 -> 0
                    else -> 1
                }
                if (status != wanted) when (wanted) {
                    0 -> { writeVarp(161, 0); writeVarp(162, flags and started.inv()) }
                    1 -> { writeVarp(161, 1); writeVarp(162, flags or started) }
                    2 -> { writeVarp(161, 10); writeVarp(162, flags or started) }
                    else -> Unit
                }
            }
        }
    }

    /**
     * Administrative state change only; does not execute finish() or grant quest rewards.
     */
    fun setStageFromCommand(definition: QuestDefinition, stage: Int) {
        require(stage in 0..100 && QuestDefinition.hasJournalEntry(definition.id))
        val quest = forIndex(definition.id)
        adminStages.remove(definition.id)
        quests[definition.id] = stage
        if (stage == 0) quest?.reset(player)
        quests[definition.id] = stage
        adminStages.add(definition.id)
        syncPoints()
        syncronizeTab(player)
    }

    fun isAdminStage(questId: Int): Boolean = questId in adminStages

    /**
     * Increments quest points.
     */
    fun incrementPoints(value: Int) {
        points += value
    }

    /**
     * Synchronizes quest points with completed quests.
     */
    fun syncPoints() {
        var total = 0

        for (quest in QUESTS.values) {
            if (getStage(quest) >= 100) {
                total += quest.questPoints
            }
        }

        for (id in adminStages) {
            if (forIndex(id) == null && getStage(id) >= 100) {
                total += QuestDefinition.forId(id)?.questPoints ?: 0
            }
        }
        points = total
    }

    /**
     * Gets the total number of available quest points.
     */
    fun getAvailablePoints(): Int {
        var total = 0

        for (quest in QUESTS.values) {
            total += quest.questPoints
        }

        return total
    }


    /**
     * Finds a quest by its index.
     */
    fun forIndex(index: Int): Quest? {
        return QUESTS.values.firstOrNull {
            it.index == index
        }
    }

    /**
     * Checks whether all quests have been completed.
     */
    fun hasCompletedAll(): Boolean {
        return QUESTS.values.all { getStage(it) >= 100 }
    }

    /**
     * Checks whether a quest is complete.
     */
    fun isComplete(name: String): Boolean {
        val quest = getQuest(name)

        if (quest == null) {
            val definition = QuestDefinition.forName(name)
            if (definition != null && isAdminStage(definition.id)) return getStage(definition.id) >= 100
            log(
                this.javaClass, Log.ERR, "Error can't check if quest is complete for $name"
            )
            return false
        }

        return quest.getStage(player) >= 100
    }

    /**
     * Checks whether a quest has been started.
     */
    fun hasStarted(name: String): Boolean {
        val quest = getQuest(name)

        if (quest == null) {
            val definition = QuestDefinition.forName(name)
            if (definition != null && isAdminStage(definition.id)) return getStage(definition.id) > 0
            log(
                this.javaClass, Log.ERR, "Error can't check if quest is complete for $name"
            )
            return false
        }

        return quest.getStage(player) > 0
    }

    /**
     * Gets the stage of a quest by name.
     */
    fun getStage(name: String): Int {
        val quest = getQuest(name)
        if (quest != null) return getStage(quest)
        val definition = QuestDefinition.forName(name) ?: return 0
        return if (isAdminStage(definition.id)) getStage(definition.id) else 0
    }

    /**
     * Gets the stage of a quest.
     */
    fun getStage(quest: Quest): Int {
        return getStage(quest.index)
    }

    fun getStage(questId: Int): Int = quests[questId] ?: 0

    /**
     * Gets the saved quest stages.
     * @return A map of quest indices to their current stages.
     */
    fun getQuestStages(): Map<Int, Int> = quests

    /**
     * Gets a quest by name.
     */
    fun getQuest(name: String): Quest? {
        return QUESTS[name] ?: QuestDefinition.forName(name)?.let { forIndex(it.id) }
    }
}