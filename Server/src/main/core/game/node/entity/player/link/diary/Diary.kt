package core.game.node.entity.player.link.diary

import com.google.gson.JsonObject
import core.api.*
import core.cache.def.impl.NPCDefinition
import core.game.diary.DiaryLevel
import core.game.diary.DiaryProgress
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Components
import shared.consts.Vars
import java.util.*

/**
 * Represents an Achievement Diary.
 *
 * @property type The type of the diary.
 * @author Vexia (original AchievementDiary)
 */
class Diary(
    /**
     * The type of this diary.
     */
    val type: DiaryType
) {
    /**
     * Flags indicating whether each diary level has been started.
     * Indexed by level ordinal.
     */
    val levelStarted: BooleanArray = BooleanArray(type.achievements.size)

    /**
     * Flags indicating whether the reward for each diary level has been claimed.
     * Indexed by level ordinal.
     */
    val levelRewarded: BooleanArray = BooleanArray(type.achievements.size)

    /**
     * Flags indicating whether each task at each level has been completed.
     * Indexed as [level][taskIndex].
     */
    val taskCompleted: Array<BooleanArray> = Array(type.achievements.size) { BooleanArray(type.achievements[it].size) }

    // Reconstructed bit assignment; native server-side meanings are not available.
    var ardougneCrossbowMask: Int = 0
        private set

    enum class CrossbowStep(val bit: Int) {
        SINEW(1), STRING(2), STOCK(4), LIMBS(8), ASSEMBLE(16), STRING_CROSSBOW(32)
    }

    /** Call only after a successful production action in a verified task location. */
    fun recordArdougneCrossbowStep(player: Player, step: CrossbowStep) {
        if (type != DiaryType.ARDOUGNE || !isStarted(3) || isComplete(3, 4)) return
        if (ardougneCrossbowMask and step.bit != 0) return
        ardougneCrossbowMask = ardougneCrossbowMask or step.bit
        if (ardougneCrossbowMask == 63) finishTask(player, 3, 4)
        else updateTask(player, 3, 4, false)
    }

    fun canUnlockArdougneElite(): Boolean =
        type == DiaryType.ARDOUGNE && isComplete(2, cumulative = true) && !isStarted(3)

    fun unlockArdougneElite(player: Player): Boolean {
        if (!canUnlockArdougneElite()) return false
        levelStarted[3] = true
        drawStatus(player)
        return true
    }

    private val progressDefinitions = DiaryProgress.forDiary(type)
    private var partialProgress: MutableMap<Int, Int>? = null
    private var progressRestored = false

    internal fun getProgress(player: Player, progress: DiaryProgress): Int =
        progress.progressKey?.let { partialProgress?.get(it) ?: 0 }
            ?: getVarbit(player, progress.varbitId)

    internal fun setProgress(player: Player, progress: DiaryProgress, value: Int) {
        progress.progressKey?.let { key ->
            if (value == 0 || value == progress.target) {
                partialProgress?.remove(key)
            } else {
                val stored = partialProgress ?: HashMap<Int, Int>().also { partialProgress = it }
                stored[key] = value
            }
        }
        val clientValue = if (progress.completionOnly) {
            if (value == progress.target) 1 else 0
        } else value
        setStatusVarbit(player, progress.varbitId, clientValue)
    }

    internal fun savePartialProgress(data: JsonObject) {
        val stored = partialProgress ?: return
        if (stored.isEmpty()) return
        val progress = JsonObject()
        for ((id, value) in stored) progress.addProperty(id.toString(), value)
        data.add("partialProgress", progress)
    }

    private fun synchronizeTaskVarbit(player: Player, level: Int, task: Int, completed: Boolean) {
        val bit = TASK_VARBITS[type]?.getOrNull(level)?.getOrNull(task) ?: return
        val progress = progressDefinitions.firstOrNull { it.levelIndex == level && it.task == task }
        if (completed) progress?.progressKey?.let { partialProgress?.remove(it) }
        val value = when {
            type == DiaryType.ARDOUGNE && level == 3 && task == 4 -> if (completed) 63 else ardougneCrossbowMask
            !completed -> if (progress != null && !progress.completionOnly) {
                progress.progressKey?.let { partialProgress?.get(it) } ?: 0
            } else 0
            progress != null -> progress.completedValue
            else -> when (bit) {
                Vars.VARBIT_DIARY_FALADOR_PORT_SARIM_TO_ENTRANA_5705, Vars.VARBIT_DIARY_FALADOR_INCREASE_WHITE_KNIGHT_REPUTATION_5709 -> 3
                Vars.VARBIT_DIARY_SEERS_SINCLAIR_FLOUR_5788, Vars.VARBIT_DIARY_SEERS_CHARGE_5_WATER_ORBS_AT_ONCE_5816 -> 5
                Vars.VARBIT_DIARY_VARROCK_PERFORM_ALL_SOS_EMOTES_4012 -> 4
                else -> 1
            }
        }
        setStatusVarbit(player, bit, value)
    }

    private fun restoreProgress(player: Player) {
        for ((level, tasks) in taskCompleted.withIndex()) {
            for ((task, completed) in tasks.withIndex()) {
                val progress = progressDefinitions.firstOrNull { it.levelIndex == level && it.task == task }
                // Preserve genuine partial counters from the saved varp, but repair stale completion flags.
                if (!completed && progress != null && progress.progressKey == null) {
                    if (getVarbit(player, progress.varbitId) in 1 until progress.target) continue
                }
                synchronizeTaskVarbit(player, level, task, completed)
            }
        }
    }

    private fun setStatusVarbit(player: Player, id: Int, value: Int) {
        if (getVarbit(player, id) != value) setVarbit(player, id, value, true)
    }

    /**
     * Updates the diary interface with the current completion status of each level.
     *
     * @param player The player whose diary interface will be updated.
     */
    fun drawStatus(player: Player) {
        if (!progressRestored) {
            restoreProgress(player)
            progressRestored = true
        }
        val startedBit = when (type) {
            DiaryType.KARAMJA -> Vars.VARBIT_DIARY_KARAMJA_STARTED_3576
            DiaryType.VARROCK -> Vars.VARBIT_DIARY_VARROCK_STARTED_3981
            DiaryType.LUMBRIDGE -> Vars.VARBIT_DIARY_LUMBRIDGE_STARTED_4940
            DiaryType.FREMENNIK -> Vars.VARBIT_DIARY_FREMENNIK_STARTED_5644
            DiaryType.FALADOR -> Vars.VARBIT_DIARY_FALADOR_STARTED_5687
            DiaryType.SEERS_VILLAGE -> Vars.VARBIT_DIARY_SEERS_STARTED_5778
            DiaryType.ARDOUGNE -> Vars.VARBIT_DIARY_ARDOUGNE_STARTED_6597
        }
        setStatusVarbit(player, startedBit, if (isStarted) 1 else 0)
        // Aggregate completion flags are independent of individual task bits.
        val completionBits = when (type) {
            DiaryType.KARAMJA -> KARAMJA_COMPLETION_BITS
            DiaryType.VARROCK -> VARROCK_COMPLETION_BITS
            DiaryType.LUMBRIDGE -> LUMBRIDGE_COMPLETION_BITS
            DiaryType.FALADOR -> FALADOR_COMPLETION_BITS
            DiaryType.SEERS_VILLAGE -> SEERS_COMPLETION_BITS
            DiaryType.FREMENNIK, DiaryType.ARDOUGNE -> NO_COMPLETION_BITS
        }
        // Karamja's client expects a sum of six; other aggregate flags are one bit.
        for ((level, bit) in completionBits.withIndex()) {
            setStatusVarbit(player, bit, if (isComplete(level)) {
                if (type == DiaryType.KARAMJA) 2 else 1
            } else 0)
        }
        if (type == DiaryType.ARDOUGNE) {
            val eliteWasVisible = ARDOUGNE_COMPLETION_BITS.all { getVarbit(player, it) == 1 }
            setStatusVarbit(player, Vars.VARBIT_DIARY_ARDOUGNE_ELITE_UNLOCKED_6657, if (isStarted(3)) 1 else 0)
            for (level in ARDOUGNE_COMPLETION_BITS.indices) {
                setStatusVarbit(player, ARDOUGNE_COMPLETION_BITS[level], if (isComplete(level)) 1 else 0)
            }
            setStatusVarbit(player, Vars.VARBIT_DIARY_ARDOUGNE_ELITE_COMPLETED_6663, if (isComplete(3)) 1 else 0)
            if (eliteWasVisible != isComplete(2, cumulative = true)) {
                player.interfaceManager.refreshAreaTasksLayout()
            }
        }

    }

    /**
     * Opens the achievement diary interface for the given player and displays all tasks.
     *
     * @param player The player for whom the diary interface is opened.
     */
    fun open(player: Player, selectedLevel: Int? = null) {
        if (type == DiaryType.ARDOUGNE && selectedLevel == 3 && !isStarted(3)) {
            if (canUnlockArdougneElite()) {
                sendMessage(player, "Speak to Aleck in Yanille to unlock the Elite tasks.")
            }
            return
        }
        // Revision 578 journal has 300 text rows at components 16..315.
        val lines = mutableListOf<String>()
        if (type != DiaryType.LUMBRIDGE) {
            lines.add("")
            lines.add("${BLUE}Members only</col>")
            lines.add("")
        }
        lines.add("${JOURNAL_HEADING}${type.displayName} Area Tasks</col>")
        if (type.info.isNotEmpty() && !isStarted) {
            lines.addAll(type.info.split("<br><br>"))
        }
        lines.add("")
        type.achievements.forEachIndexed { level, achievements ->
            if (selectedLevel != null && selectedLevel != level) return@forEachIndexed
            if (type == DiaryType.ARDOUGNE && level == 3 && !isStarted(3)) return@forEachIndexed
            lines.add("${JOURNAL_HEADING}${getLevel(level)}</col>")
            lines.add("")
            achievements.forEachIndexed { index, task ->
                task.split("<br><br>").filter { it.isNotBlank() }.forEach { line ->
                    lines.add(if (isComplete(level, index)) "<str>$line</str>" else line)
                }
                lines.add("")
            }
        }
        require(lines.size <= 300) { "Diary journal exceeds revision 578 row capacity: ${type.name}" }
        if (player.interfaceManager.opened?.id != DIARY_COMPONENT) {
            openInterface(player, DIARY_COMPONENT)
        }
        if (player.interfaceManager.opened?.id != DIARY_COMPONENT) return
        sendString(player, "${RED}Achievement Diary - ${type.displayName}</col>", 2)
        setComponentVisibility(player, DIARY_COMPONENT, 11, true)
        setComponentVisibility(player, DIARY_COMPONENT, 316, true)
        for (row in 0 until 300) {
            sendString(player, lines.getOrElse(row) { "" }, 16 + row)
        }
        // Packet 87 serializes CS2 arguments in reverse order.
        player.packetDispatch.sendRunScript(1207, "ii", 1, lines.size)
    }

    /**
     * Parses saved diary data from JSON and updates the diary's internal state.
     *
     * @param data The JSON object containing startedLevels, completedLevels, and rewardedLevels.
     */
    fun parse(data: JsonObject) {
        data.getAsJsonArray("startedLevels")?.forEachIndexed { i, element ->
            if (i in levelStarted.indices) levelStarted[i] = element.asBoolean
        }

        data.getAsJsonArray("completedLevels")?.forEachIndexed { i, levelArray ->
            levelArray.asJsonArray.forEachIndexed { j, task ->
                if (i in taskCompleted.indices && j in taskCompleted[i].indices) taskCompleted[i][j] = task.asBoolean
            }

        }

        for ((level, tasks) in taskCompleted.withIndex()) {
            if (tasks.any { it }) levelStarted[level] = true
        }

        if (type == DiaryType.ARDOUGNE) {
            ardougneCrossbowMask = if (isComplete(3, 4)) 63 else
                (data.get("ardougneCrossbowMask")?.takeIf { it.isJsonPrimitive }?.asInt ?: 0) and 63
        }

        partialProgress = null
        progressRestored = false
        val stored = data.get("partialProgress")?.takeIf { it.isJsonObject }?.asJsonObject
        if (stored != null) {
            for (progress in progressDefinitions) {
                val key = progress.progressKey ?: continue
                if (isComplete(progress.levelIndex, progress.task)) continue
                val value = stored.get(key.toString())?.takeIf { it.isJsonPrimitive }
                    ?.asString?.toIntOrNull() ?: continue
                if (value in 1 until progress.target) {
                    val values = partialProgress ?: HashMap<Int, Int>().also { partialProgress = it }
                    values[key] = value
                }
            }
        }

        data.getAsJsonArray("rewardedLevels")?.forEachIndexed { i, element ->
            if (i in levelRewarded.indices) levelRewarded[i] = element.asBoolean
        }
    }

    /**
     * Updates the task status in the interface.
     *
     * @param player The player whose task is being updated.
     * @param level The level index of the task.
     * @param index The task index within the level.
     * @param complete True if the task has been completed, false if only updated.
     */
    fun updateTask(player: Player, level: Int, index: Int, complete: Boolean) {
        if (level !in taskCompleted.indices || index !in taskCompleted[level].indices) return
        if (complete && taskCompleted[level][index]) return
        if (type == DiaryType.ARDOUGNE && level == 3 && !isStarted(3)) return
        if (!levelStarted[level]) levelStarted[level] = true

        if (!complete) {
            if (type == DiaryType.ARDOUGNE && level == 3 && index == 4) {
                synchronizeTaskVarbit(player, level, index, false)
            }
            sendMessage(player, "Well done! A ${type.displayName} task has been updated.")
        } else {
            taskCompleted[level][index] = true
            synchronizeTaskVarbit(player, level, index, true)
            val tempLevel = if (type == DiaryType.LUMBRIDGE) level - 1 else level
            sendMessages(player,
                "Well done! You have completed ${
                    when (tempLevel) {
                        -1 -> "a beginner"
                        0 -> "an easy"
                        1 -> "a medium"
                        3 -> if (type == DiaryType.ARDOUGNE) "an elite" else "a hard"
                        else -> "a hard"
                    }
                } task in the ${type.displayName} area. Your", "Achievement Diary has been updated."
            )
        }

        if (isComplete(level)) {
            val npcName = if (type == DiaryType.ARDOUGNE && level == 1) "the Ardougne town crier" else NPCDefinition.forId(type.getNpc(level)).name
            val msg =
                "Congratulations! You have completed all of the ${getLevel(level).lowercase()} tasks in the ${type.displayName} area."
            sendMessage(player, "$msg Speak to $npcName to claim your reward.")
            sendDialogue(player, "$msg Speak to $npcName to claim your reward.")
        }
        drawStatus(player)
    }

    /**
     * Marks a task as finished for the player and updates the completion status of the level.
     *
     * @param player The player whose task is finished.
     * @param level The level index of the task.
     * @param index The task index within the level.
     */
    fun finishTask(player: Player, level: Int, index: Int) {
        if (!isComplete(level, index)) {
            updateTask(player, level, index, true)

        }
    }

    /**
     * Resets a specific task to incomplete and updates level start/reward status.
     *
     * @param player The player whose task is being reset.
     * @param level The level index of the task.
     * @param index The task index within the level.
     */
    fun resetTask(player: Player, level: Int, index: Int) {
        if (level !in taskCompleted.indices || index !in taskCompleted[level].indices) return
        if (type == DiaryType.ARDOUGNE && level == 3 && index == 4) ardougneCrossbowMask = 0
        progressDefinitions.firstOrNull { it.levelIndex == level && it.task == index }?.progressKey?.let {
            partialProgress?.remove(it)
        }
        if (type == DiaryType.SEERS_VILLAGE && level == 0) {
            when (index) {
                4 -> removeAttribute(player, "diary:seers:bowstrings-spun")
                5 -> removeAttribute(player, "diary:seers:sinclair-flour")
                6 -> removeAttribute(player, "diary:seers:pub-cider")
            }
        }
        taskCompleted[level][index] = false
        synchronizeTaskVarbit(player, level, index, false)
        if (taskCompleted[level].none { it } && !(type == DiaryType.ARDOUGNE && level == 3)) levelStarted[level] = false
        if (!isComplete(level)) levelRewarded[level] = false
        drawStatus(player)
    }

    /**
     * Sends a formatted string to the diary interface for a specific child component.
     *
     * @param player The player to whom the string will be sent.
     * @param string The text to display.
     * @param child The interface child component index.
     */
    private fun sendString(player: Player, string: String, child: Int) {
        sendString(player, string.replace("<blue>", BLUE).replace("<red>", RED), DIARY_COMPONENT, child)
    }

    /**
     * Checks if a level has been started.
     *
     * @param level The level index.
     * @return True if the level has been started, false otherwise.
     */
    fun isStarted(level: Int): Boolean = levelStarted.getOrNull(level) == true

    /**
     * Checks if any level in this diary has been started.
     */
    val isStarted: Boolean
        get() = type.levelNames.indices.any { isStarted(it) }

    /**
     * Checks if a specific task has been completed.
     *
     * @param level The level index.
     * @param index The task index.
     * @return True if the task is complete.
     */
    fun isComplete(level: Int, index: Int): Boolean = taskCompleted.getOrNull(level)?.getOrNull(index) == true

    /**
     * Checks if all tasks in a level are complete.
     *
     * @param level The level index.
     * @return True if the level is complete.
     */
    fun isComplete(level: Int): Boolean = taskCompleted.getOrNull(level)?.let { it.isNotEmpty() && it.all { done -> done } } == true

    /**
     * Checks if a level is complete, optionally checking cumulatively previous levels.
     *
     * @param level The level index.
     * @param cumulative Whether to include previous levels in the check.
     * @return True if the level (and optionally previous levels) are complete.
     */
    fun isComplete(level: Int, cumulative: Boolean): Boolean =
        isComplete(level) && (!cumulative || level <= 0 || isComplete(level - 1, true))


    /**
     * Checks if all levels in this diary are complete.
     */
    val isComplete: Boolean
        get() = taskCompleted.indices.all { isComplete(it) }

    /**
     * Returns the highest completed level, or -1 if none.
     */
    val level: Int
        get() = taskCompleted.indices.reversed().firstOrNull { isComplete(it) } ?: -1

    /**
     * Returns the highest rewarded level, or -1 if none.
     */
    val reward: Int
        get() = levelRewarded.indices.reversed().firstOrNull { isLevelRewarded(it) } ?: -1

    /**
     * Gets the name of a level.
     *
     * @param level The level index.
     * @return The display name of the level.
     */
    fun getLevel(level: Int): String = type.levelNames[level]

    /**
     * Returns the color code representing the status of a level.
     *
     * @param level The level index.
     * @return GREEN if complete, YELLOW if started, RED if not started.
     */
    fun getStatus(level: Int): String = when {
        !isStarted(level) -> RED
        isComplete(level) -> GREEN
        else -> YELLOW
    }

    /**
     * Marks a level as rewarded.
     *
     * @param level The level index.
     */
    fun setLevelRewarded(level: Int) {
        levelRewarded[level] = true
    }

    /**
     * Checks if a level has been rewarded.
     *
     * @param level The level index.
     * @return True if the level reward has been claimed.
     */
    fun isLevelRewarded(level: Int): Boolean = levelRewarded.getOrNull(level) == true

    companion object {
        private val TASK_VARBITS = mapOf(
            DiaryType.KARAMJA to arrayOf(
                intArrayOf(
                    Vars.VARBIT_DIARY_KARAMJA_EASY_PICK_5_BANANAS_3566,
                    Vars.VARBIT_DIARY_KARAMJA_MOSS_GIANT_ROPE_SWING_3567,
                    Vars.VARBIT_DIARY_KARAMJA_BRIMHAVEN_MINE_GOLD_3568,
                    Vars.VARBIT_DIARY_KARAMJA_MUSA_POINT_TO_PORT_SARIM_3569,
                    Vars.VARBIT_DIARY_KARAMJA_BRIMHAVEN_TO_ARDOUGNE_3570,
                    Vars.VARBIT_DIARY_KARAMJA_CAIRN_ISLE_VISIT_3571,
                    Vars.VARBIT_DIARY_KARAMJA_USE_FISHING_SPOTS_BANANA_PLANTATION_3572,
                    Vars.VARBIT_DIARY_KARAMJA_PICK_5_SEAWEED_3573,
                    Vars.VARBIT_DIARY_KARAMJA_ATTEMPT_TZHAAR_FIGHT_PITS_OR_FIGHT_CAVE_3574,
                    Vars.VARBIT_DIARY_KARAMJA_POTHOLE_DUNGEON_KILL_JOGRE_3575,
                ),
                intArrayOf(
                    Vars.VARBIT_DIARY_KARAMJA_BRIMHAVEN_CLAIM_AGILITY_ARENA_TICKET_3579,
                    Vars.VARBIT_DIARY_KARAMJA_FIND_HIDDEN_WALL_BELOW_VOLCANO_3580,
                    Vars.VARBIT_DIARY_KARAMJA_CRANDOR_ISLAND_VISIT_3581,
                    Vars.VARBIT_DIARY_KARAMJA_SHILO_CART_3582,
                    Vars.VARBIT_DIARY_KARAMJA_TAI_BWO_WANNAI_EARN_FULL_FAVOR_3583,
                    Vars.VARBIT_DIARY_KARAMJA_COOK_SPIDER_ON_STICK_3584,
                    Vars.VARBIT_DIARY_KARAMJA_CAIRN_ISLAND_TO_PORT_KHAZARD_3585,
                    Vars.VARBIT_DIARY_KARAMJA_CUT_TEAK_TREE_3586,
                    Vars.VARBIT_DIARY_KARAMJA_CUT_MAHOGANY_TREE_3587,
                    Vars.VARBIT_DIARY_KARAMJA_CATCH_KARAMBWAN_3588,
                    Vars.VARBIT_DIARY_KARAMJA_EXCHANGE_GEMS_TUBER_TRADING_STICKS_FOR_MACHETE_3589,
                    Vars.VARBIT_DIARY_KARAMJA_GANDIUS_GLIDER_3590,
                    Vars.VARBIT_DIARY_KARAMJA_BRIMHAVEN_FRUIT_TREE_HEALTH_3591,
                    Vars.VARBIT_DIARY_KARAMJA_PITFALL_HUNTING_3592,
                    Vars.VARBIT_DIARY_KARAMJA_BRIMHAVEN_DUNGEON_CHOP_VINES_3593,
                    Vars.VARBIT_DIARY_KARAMJA_BRIMHAVEN_DUNGEON_CROSS_LAVA_STEPPING_STONES_3594,
                    Vars.VARBIT_DIARY_KARAMJA_BRIMHAVEN_DUNGEON_CLIMB_STAIRS_3595,
                    Vars.VARBIT_DIARY_KARAMJA_SHIPYARD_CHARTER_3597,
                    Vars.VARBIT_DIARY_KARAMJA_MINE_RED_TOPAZ_3596,
                ),
                intArrayOf(
                    Vars.VARBIT_DIARY_KARAMJA_FIGHT_PITS_BECOME_CHAMPION_3600,
                    Vars.VARBIT_DIARY_KARAMJA_FIGHT_CAVE_KILL_KET_ZEK_3601,
                    Vars.VARBIT_DIARY_KARAMJA_EAT_OOMLIE_WRAP_3602,
                    Vars.VARBIT_DIARY_KARAMJA_CRAFT_NATURE_RUNES_3603,
                    Vars.VARBIT_DIARY_KARAMJA_COOK_KARAMBWAN_PROPERLY_3604,
                    Vars.VARBIT_DIARY_KARAMJA_KHARAZI_JUNGLE_KILL_DEATHWING_3605,
                    Vars.VARBIT_DIARY_KARAMJA_GRAPPLE_3606,
                    Vars.VARBIT_DIARY_KARAMJA_PICK_5_PALM_LEAVES_3607,
                    Vars.VARBIT_DIARY_KARAMJA_DURADEL_LAPALOK_GET_SLAYER_TASK_3608,
                    Vars.VARBIT_DIARY_KARAMJA_BRIMHAVEN_DUNGEON_KILL_METAL_DRAGON_3609,
                ),
            ),
            DiaryType.VARROCK to arrayOf(
                intArrayOf(
                    Vars.VARBIT_DIARY_VARROCK_THESSALIA_BROWSE_CLOTHES_3986,
                    Vars.VARBIT_DIARY_VARROCK_AUBURY_TELEPORT_ESSENCE_MINE_3987,
                    Vars.VARBIT_DIARY_VARROCK_MINE_IRON_SOUTHEAST_3988,
                    Vars.VARBIT_DIARY_VARROCK_MAKE_PLANK_3989,
                    Vars.VARBIT_DIARY_VARROCK_VISIT_SOS_LEVEL2_3990,
                    Vars.VARBIT_DIARY_VARROCK_JUMP_OVER_FENCE_SOUTH_3991,
                    Vars.VARBIT_DIARY_VARROCK_LUMBERYARD_CHOP_DYING_TREE_3992,
                    Vars.VARBIT_DIARY_VARROCK_BUY_VARROCK_HERALD_3993,
                    Vars.VARBIT_DIARY_VARROCK_GIVE_STRAY_DOG_A_BONE_3994,
                    Vars.VARBIT_DIARY_VARROCK_SPIN_BOWL_3995,
                    Vars.VARBIT_DIARY_VARROCK_EDGEVILLE_ENTER_DUNGEON_SOUTH_3996,
                    Vars.VARBIT_DIARY_VARROCK_ESTATE_AGENT_EASY_3997,
                    Vars.VARBIT_DIARY_VARROCK_SPEAK_TO_HAIG_HALEN_50_KUDOS_3998,
                    Vars.VARBIT_DIARY_VARROCK_ENTER_EARTH_ALTAR_3999,
                    Vars.VARBIT_DIARY_VARROCK_ELSIE_TELL_A_STORY_4000,
                    Vars.VARBIT_DIARY_VARROCK_PATERDOMUS_MINE_LIMESTONE_4001,
                    Vars.VARBIT_DIARY_VARROCK_BARBARIAN_VILLAGE_CATCH_TROUT_4002,
                    Vars.VARBIT_DIARY_VARROCK_SEWERS_CUT_COBWEB_4005,
                    Vars.VARBIT_DIARY_VARROCK_FIND_HIGHEST_POINT_4004,
                ),
                intArrayOf(
                    Vars.VARBIT_DIARY_VARROCK_APOTHECARY_POTION_4003,
                    Vars.VARBIT_DIARY_VARROCK_CHAMPIONS_GUILD_VISIT_4007,
                    Vars.VARBIT_DIARY_VARROCK_ENTER_CHAOS_PORTAL_4008,
                    Vars.VARBIT_DIARY_VARROCK_RAT_POLE_FULL_RAT_COMPLEMENT_4009,
                    Vars.VARBIT_DIARY_VARROCK_GATHER_RED_SPIDERS_EGGS_4010,
                    Vars.VARBIT_DIARY_VARROCK_USE_SPIRIT_TREE_NORTH_4011,
                    Vars.VARBIT_DIARY_VARROCK_PERFORM_ALL_SOS_EMOTES_4012,
                    Vars.VARBIT_DIARY_VARROCK_SELECT_KITTEN_COLOR_4013,
                    Vars.VARBIT_DIARY_VARROCK_GE_UNDER_WALL_SHORTCUT_4014,
                    Vars.VARBIT_DIARY_VARROCK_ENTER_SOULBANE_RIFT_4015,
                    Vars.VARBIT_DIARY_VARROCK_DIGSITE_PENDANT_TELEPORT_4016,
                    Vars.VARBIT_DIARY_VARROCK_CRAFT_EARTH_TIARA_4017,
                    Vars.VARBIT_DIARY_VARROCK_PALACE_PICKPOCKET_GUARD_4018,
                    Vars.VARBIT_DIARY_VARROCK_CAST_VARROCK_TELEPORT_SPELL_4019,
                    Vars.VARBIT_DIARY_VARROCK_VANNAKA_GET_SLAYER_TASK_4020,
                    Vars.VARBIT_DIARY_VARROCK_BUY_MAHOGANY_PLANKS_4021,
                    Vars.VARBIT_DIARY_VARROCK_PICK_FROM_WHITE_TREE_4022,
                    Vars.VARBIT_DIARY_VARROCK_BALLOON_TRAVEL_4023,
                    Vars.VARBIT_DIARY_VARROCK_GERTRUDE_GET_CAT_TRAINING_MEDAL_4024,
                    Vars.VARBIT_DIARY_VARROCK_DIAL_FAIRY_RING_WEST_4025,
                    Vars.VARBIT_DIARY_VARROCK_OZIACH_BROWSE_STORE_4026,
                ),
                intArrayOf(
                    Vars.VARBIT_DIARY_VARROCK_PICK_POISON_IVY_FARMING_PATCH_4028,
                    Vars.VARBIT_DIARY_VARROCK_USE_MOSS_GIANT_PIPE_SHORTCUT_4027,
                    Vars.VARBIT_DIARY_VARROCK_FANCY_DRESS_SELLER_TRADE_FURS_4029,
                    Vars.VARBIT_DIARY_VARROCK_SMITH_ADAMANT_MED_HELM_SOUTHEAST_4030,
                    Vars.VARBIT_DIARY_VARROCK_SPEAK_TO_ORLANDO_SMITH_153_KUDOS_4031,
                    Vars.VARBIT_DIARY_VARROCK_GIVE_WEAKLAX_A_PIE_4032,
                    Vars.VARBIT_DIARY_VARROCK_CRAFT_AIR_BATTLESTAFF_4033,
                    Vars.VARBIT_DIARY_VARROCK_ESTATE_AGENT_HARD_4034,
                    Vars.VARBIT_DIARY_VARROCK_MAKE_TELEPORT_TABLET_OR_LECTERN_4035,
                    Vars.VARBIT_DIARY_VARROCK_OBTAIN_NEW_SET_OF_FAMILY_CREST_GAUNTLETS_4036,
                    Vars.VARBIT_DIARY_VARROCK_EDGEVILLE_MAKE_WAKA_CANOE_4037,
                    Vars.VARBIT_DIARY_VARROCK_ANCIENT_SPELLBOOK_TELEPORT_4038,
                    Vars.VARBIT_DIARY_VARROCK_BARBARIAN_VILLAGE_TELEPORT_USING_SKULL_SCEPTRE_4039,
                ),
            ),
            DiaryType.LUMBRIDGE to arrayOf(
                intArrayOf(
                    Vars.VARBIT_DIARY_LUMBRIDGE_CASTLE_CLIMB_TO_HIGHEST_POINT_4949,
                    Vars.VARBIT_DIARY_LUMBRIDGE_CASTLE_RAISE_FLAG_ON_ROOF_4950,
                    Vars.VARBIT_DIARY_LUMBRIDGE_CASTLE_SPEAK_TO_DUKE_HORACIO_4951,
                    Vars.VARBIT_DIARY_LUMBRIDGE_SPEAK_TO_DOOMSAYER_4952,
                    Vars.VARBIT_DIARY_LUMBRIDGE_AL_KHARID_PASS_THROUGH_GATE_4953,
                    Vars.VARBIT_DIARY_LUMBRIDGE_CHAMPIONS_GUILD_MINE_CLAY_4954,
                    Vars.VARBIT_DIARY_LUMBRIDGE_DRAYNOR_MAKE_SOFT_CLAY_4955,
                    Vars.VARBIT_DIARY_LUMBRIDGE_DRAYNOR_MAKE_A_POT_4956,
                    Vars.VARBIT_DIARY_LUMBRIDGE_DRAYNOR_FIRE_A_POT_4957,
                    Vars.VARBIT_DIARY_LUMBRIDGE_DRAYNOR_ENTER_SPOOKY_MANSION_COURTYARD_4958,
                    Vars.VARBIT_DIARY_LUMBRIDGE_DRAYNOR_VISIT_MARKET_4959,
                    Vars.VARBIT_DIARY_LUMBRIDGE_DRAYNOR_TALK_TO_TOWNCRIER_ABOUT_RULES_4960,
                    Vars.VARBIT_DIARY_LUMBRIDGE_WIZARDS_TOWER_CLIMB_TO_TOP_4961,
                    Vars.VARBIT_DIARY_LUMBRIDGE_SWAMP_MINE_COPPER_ORE_4962,
                    Vars.VARBIT_DIARY_LUMBRIDGE_SWAMP_CATCH_SHRIMPS_4963,
                    Vars.VARBIT_DIARY_LUMBRIDGE_SELL_RAW_SHRIMP_TO_FISHING_SHOP_4964,
                    Vars.VARBIT_DIARY_LUMBRIDGE_BROWSE_FATHER_AERECK_GRAVES_4965,
                    Vars.VARBIT_DIARY_LUMBRIDGE_CHURCH_PLAY_ORGAN_4966,
                    Vars.VARBIT_DIARY_LUMBRIDGE_CHURCH_RING_BELL_4967,
                    Vars.VARBIT_DIARY_LUMBRIDGE_TALK_TO_LUMBRIDGE_GUIDE_4968,
                    Vars.VARBIT_DIARY_LUMBRIDGE_BROWSE_GENERAL_STORE_4969,
                    Vars.VARBIT_DIARY_LUMBRIDGE_VISIT_FRED_THE_FARMER_4970,
                    Vars.VARBIT_DIARY_LUMBRIDGE_WINDMILL_MAKE_FLOUR_4971,
                ),
                intArrayOf(
                    Vars.VARBIT_DIARY_LUMBRIDGE_AL_KHARID_MINE_IRON_4972,
                    Vars.VARBIT_DIARY_LUMBRIDGE_COWFIELD_OBTAIN_COW_HIDE_4973,
                    Vars.VARBIT_DIARY_LUMBRIDGE_SOFT_LEATHER_4974,
                    Vars.VARBIT_DIARY_LUMBRIDGE_CRAFT_LEATHER_GLOVES_4975,
                    Vars.VARBIT_DIARY_LUMBRIDGE_RIVER_CATCH_PIKE_4976,
                    Vars.VARBIT_DIARY_LUMBRIDGE_SMELT_STEEL_BAR_4977,
                    Vars.VARBIT_DIARY_LUMBRIDGE_SWAMP_SEARCH_SHED_4978,
                    Vars.VARBIT_DIARY_LUMBRIDGE_SWAMP_KILL_GIANT_RAT_4979,
                    Vars.VARBIT_DIARY_LUMBRIDGE_SWAMP_CUT_DEAD_TREE_4980,
                    Vars.VARBIT_DIARY_LUMBRIDGE_SWAMP_LIGHT_NORMAL_LOGS_4981,
                    Vars.VARBIT_DIARY_LUMBRIDGE_SWAMP_COOK_RAT_MEAT_ON_CAMPFIRE_4982,
                    Vars.VARBIT_DIARY_LUMBRIDGE_SWAMP_WATER_ALTAR_CRAFT_RUNE_4983,
                    Vars.VARBIT_DIARY_LUMBRIDGE_SWAMP_REPLACE_GHOSTSPEAK_AMULET_4984,
                    Vars.VARBIT_DIARY_LUMBRIDGE_TAUNT_DEMON_4985,
                    Vars.VARBIT_DIARY_LUMBRIDGE_WIZARDS_TOWER_TELEPORT_ESSENCE_MINE_4986,
                    Vars.VARBIT_DIARY_LUMBRIDGE_DRAYNOR_ACCESS_BANK_4987,
                    Vars.VARBIT_DIARY_LUMBRIDGE_DRAYNOR_WISEOLDMAN_CHECK_JUNK_4988,
                    Vars.VARBIT_DIARY_LUMBRIDGE_DRAYNOR_WISEOLDMAN_PEEK_TELESCOPE_4989,
                    Vars.VARBIT_DIARY_LUMBRIDGE_DRAYNOR_JAIL_SEWER_KILL_ZOMBIE_4991,
                ),
                intArrayOf(
                    Vars.VARBIT_DIARY_LUMBRIDGE_DRAYNOR_JAIL_SEWER_SMITH_STEEL_LONGSWORD_4992,
                    Vars.VARBIT_DIARY_LUMBRIDGE_BEEFY_BILL_BANK_ITEMS_4993,
                    Vars.VARBIT_DIARY_LUMBRIDGE_CAST_LUMBRIDGE_TELEPORT_4994,
                    Vars.VARBIT_DIARY_LUMBRIDGE_CASTLE_LIGHT_WILLOW_LOGS_4995,
                    Vars.VARBIT_DIARY_LUMBRIDGE_CASTLE_COOK_LOBSTER_ON_RANGE_4996,
                    Vars.VARBIT_DIARY_LUMBRIDGE_CASTLE_OBTAIN_ANTIDRAGON_SHIELD_4997,
                    Vars.VARBIT_DIARY_LUMBRIDGE_RIVER_GATHER_WILLOW_LOGS_4998,
                    Vars.VARBIT_DIARY_LUMBRIDGE_SMELT_SILVER_BAR_4999,
                    Vars.VARBIT_DIARY_LUMBRIDGE_CRAFT_HOLY_SYMBOL_5998,
                    Vars.VARBIT_DIARY_LUMBRIDGE_RIVER_CATCH_SALMON_5001,
                    Vars.VARBIT_DIARY_LUMBRIDGE_AL_KHARID_MINE_SILVER_5002,
                    Vars.VARBIT_DIARY_LUMBRIDGE_SWAMP_MINE_COAL_5003,
                ),
            ),
            DiaryType.FALADOR to arrayOf(
                intArrayOf(
                    Vars.VARBIT_DIARY_FALADOR_PORT_SARIM_SARAH_BUY_FARMING_AMULET_5691,
                    Vars.VARBIT_DIARY_FALADOR_RISING_SUN_BUY_A_STATBOOST_5692,
                    Vars.VARBIT_DIARY_FALADOR_WAYNE_BUY_AND_WEAR_BLACK_CHAINBODY_5693,
                    Vars.VARBIT_DIARY_FALADOR_WHITE_KNIGHTS_CASTLE_CLIMB_TO_TOP_5694,
                    Vars.VARBIT_DIARY_FALADOR_SIR_RENITEE_FAMILY_CREST_DISCOVER_5695,
                    Vars.VARBIT_DIARY_FALADOR_PARK_ENTER_MOLE_LAIR_5696,
                    Vars.VARBIT_DIARY_FALADOR_FEED_RIDGELEY_AT_HAIRDRESSERS_5697,
                    Vars.VARBIT_DIARY_FALADOR_FILL_BUCKET_FROM_NORTHERN_PUMP_5698,
                    Vars.VARBIT_DIARY_FALADOR_HEAL_ELEMENTAL_WIZARD_WITH_SPELL_5699,
                    Vars.VARBIT_DIARY_FALADOR_PARK_KILL_A_DUCK_5700,
                    Vars.VARBIT_DIARY_FALADOR_KILL_HIGHWAYMAN_5701,
                    Vars.VARBIT_DIARY_FALADOR_MAKE_MIND_TIARA_5702,
                    Vars.VARBIT_DIARY_FALADOR_TALK_TO_PARTY_PETE_5703,
                    Vars.VARBIT_DIARY_FALADOR_PORT_SARIM_RECHARGE_PRAYER_POINTS_5704,
                    Vars.VARBIT_DIARY_FALADOR_PORT_SARIM_TO_ENTRANA_5705,
                ),
                intArrayOf(
                    Vars.VARBIT_DIARY_FALADOR_WEAVING_5706,
                    Vars.VARBIT_DIARY_FALADOR_CRAWL_UNDER_SOUTHERN_WALL_5707,
                    Vars.VARBIT_DIARY_FALADOR_GRAPPLE_5723,
                    Vars.VARBIT_DIARY_FALADOR_INCREASE_WHITE_KNIGHT_REPUTATION_5709,
                    Vars.VARBIT_DIARY_FALADOR_ICE_DUNGEON_KILL_ICE_GIANT_5710,
                    Vars.VARBIT_DIARY_FALADOR_CHEMISTS_LIGHT_BULLSEYE_LANTERN_5711,
                    Vars.VARBIT_DIARY_FALADOR_PICKPOCKET_GUARD_5712,
                    Vars.VARBIT_DIARY_FALADOR_PORT_SARIM_NORTHERN_PATCH_PLACE_SCARECROW_5713,
                    Vars.VARBIT_DIARY_FALADOR_FREMENNIK_SALUTE_5714,
                    Vars.VARBIT_DIARY_FALADOR_SMITHING_5715,
                    Vars.VARBIT_DIARY_FALADOR_SEAMAN_TRAVEL_5716,
                    Vars.VARBIT_DIARY_FALADOR_PORT_SARIM_VISIT_RAT_PITS_5717,
                ),
                intArrayOf(
                    Vars.VARBIT_DIARY_FALADOR_DARK_WIZARDS_TOWER_ASCEND_IN_FULL_PROSELYTE_ARMOR_5718,
                    Vars.VARBIT_DIARY_FALADOR_CHANGE_FAMILY_CREST_TO_SARADOMIN_5719,
                    Vars.VARBIT_DIARY_FALADOR_CRAFT_140_MIND_RUNES_AT_ONCE_5720,
                    Vars.VARBIT_DIARY_FALADOR_CUT_DOWN_GROWN_YEW_OR_MAGIC_TREE_5721,
                    Vars.VARBIT_DIARY_FALADOR_DIAL_FAIRY_RING_MUDSKIPPER_POINT_5708,
                    Vars.VARBIT_DIARY_FALADOR_PORT_SARIM_BETTY_DYE_CAPE_PINK_5722,
                    Vars.VARBIT_DIARY_FALADOR_ENTER_MINING_GUILD_5724,
                    Vars.VARBIT_DIARY_FALADOR_MUDSKIPPER_POINT_KILL_MOGRE_5725,
                    Vars.VARBIT_DIARY_FALADOR_ICE_DUNGEON_KILL_SKELETAL_WYVERN_5726,
                    Vars.VARBIT_DIARY_FALADOR_IBIS_FAMILIAR_5727,
                ),
            ),
            DiaryType.FREMENNIK to arrayOf(
                intArrayOf(
                    Vars.VARBIT_DIARY_FREMENNIK_SLAYER_CAVE_KILL_CAVE_CRAWLER_5648,
                    Vars.VARBIT_DIARY_FREMENNIK_KILL_5_ROCK_CRABS_5649,
                    Vars.VARBIT_DIARY_FREMENNIK_MAINLAND_FIND_HIGHEST_TREE_5650,
                    Vars.VARBIT_DIARY_FREMENNIK_BARBARIAN_ASSAULT_VIEW_REWARDS_5651,
                    Vars.VARBIT_DIARY_FREMENNIK_OTTO_GODBLESSED_LEARN_BARBARIAN_FISHING_5652,
                    Vars.VARBIT_DIARY_FREMENNIK_PICK_3_SEAWEED_5653,
                    Vars.VARBIT_DIARY_FREMENNIK_FIND_HUNTING_EXPERT_5654,
                    Vars.VARBIT_DIARY_FREMENNIK_PIER_CATCH_FISH_5655,
                    Vars.VARBIT_DIARY_FREMENNIK_GATE_OBELISK_RECHARGE_POINTS_5656,
                    Vars.VARBIT_DIARY_FREMENNIK_KILL_ADULT_BLACK_UNICORN_5657,
                ),
                intArrayOf(
                    Vars.VARBIT_DIARY_FREMENNIK_LEARN_HISTORY_FROM_CHIEFTAIN_BRUNDT_5658,
                    Vars.VARBIT_DIARY_FREMENNIK_TOWER_GUARDS_WATCH_SHOUTING_MATCH_5659,
                    Vars.VARBIT_DIARY_FREMENNIK_INTERACT_WITH_PET_ROCK_5660,
                    Vars.VARBIT_DIARY_FREMENNIK_MAKE_3_VIALS_5661,
                    Vars.VARBIT_DIARY_FREMENNIK_ENCHANT_LYRE_WITH_BASS_5662,
                    Vars.VARBIT_DIARY_FREMENNIK_KILL_ICE_TROLL_WHILE_WEARING_YAK_ARMOR_5663,
                    Vars.VARBIT_DIARY_FREMENNIK_MAKE_CHEESE_WITH_CHURN_5664,
                    Vars.VARBIT_DIARY_FREMENNIK_DIAL_FAIRY_RING_MOUNTAINTOP_5665,
                    Vars.VARBIT_DIARY_FREMENNIK_BROWSE_BOOT_COLORS_YRSA_5666,
                    Vars.VARBIT_DIARY_FREMENNIK_HUNT_SABRE_TOOTHED_KYATT_5667,
                    Vars.VARBIT_DIARY_FREMENNIK_STEAL_FISH_FROM_STALL_5668,
                ),
                intArrayOf(
                    Vars.VARBIT_DIARY_FREMENNIK_KILL_3_DAGANNOTHS_5669,
                    Vars.VARBIT_DIARY_FREMENNIK_FREMENNIK_HONORIFIC_ARMOR_5670,
                    Vars.VARBIT_DIARY_FREMENNIK_COMPLETE_BARBARIAN_OUTPOST_AGILITY_COURSE_5671,
                    Vars.VARBIT_DIARY_FREMENNIK_LUNAR_ISLE_MINE_PURE_ESSENCE_5672,
                    Vars.VARBIT_DIARY_FREMENNIK_MAKE_BARBARIAN_PYRE_SHIP_ARCTIC_PINE_5673,
                    Vars.VARBIT_DIARY_FREMENNIK_CATCH_TUNA_WITHOUT_HARPOON_5674,
                    Vars.VARBIT_DIARY_FREMENNIK_LUNAR_SPELL_5675,
                    Vars.VARBIT_DIARY_FREMENNIK_KILL_MITHRIL_DRAGON_5676,
                    Vars.VARBIT_DIARY_FREMENNIK_GET_MAHOGANY_FROM_ETCETERIA_5677,
                ),
            ),
            DiaryType.ARDOUGNE to arrayOf(
                intArrayOf(
                    Vars.VARBIT_DIARY_ARDOUGNE_WIZARD_CROMPERTY_TELEPORT_TO_ESSENCE_MINE_6598,
                    Vars.VARBIT_DIARY_ARDOUGNE_STEAL_FROM_STALL_OR_GUARD_6599,
                    Vars.VARBIT_DIARY_ARDOUGNE_SELL_SILK_TO_TRADER_6600,
                    Vars.VARBIT_DIARY_ARDOUGNE_USE_ALTAR_IN_WEST_ARD_6601,
                    Vars.VARBIT_DIARY_ARDOUGNE_ENTER_CASTLE_WARS_WAITING_ROOM_6602,
                    Vars.VARBIT_DIARY_ARDOUGNE_FISH_ON_FISHING_TRAWLER_6603,
                    Vars.VARBIT_DIARY_ARDOUGNE_ENTER_COMBAT_TRAINING_CAMP_6604,
                    Vars.VARBIT_DIARY_ARDOUGNE_TALK_TO_CIVILIAN_ABOUT_CAT_6605,
                    Vars.VARBIT_DIARY_ARDOUGNE_KILL_UNICOW_IN_TOWER_OF_LIFE_6606,
                    Vars.VARBIT_DIARY_ARDOUGNE_GET_CIVILIAN_TO_THROW_TOMATO_6607,
                    Vars.VARBIT_DIARY_ARDOUGNE_SAIL_TO_KARAMJA_6608,
                    Vars.VARBIT_DIARY_ARDOUGNE_PICK_LOCK_DOOR_EAST_OF_GEM_STALL_6609,
                    Vars.VARBIT_DIARY_ARDOUGNE_SPEND_PENGUIN_POINTS_AT_ZOO_1421,
                    Vars.VARBIT_DIARY_ARDOUGNE_USE_SUMMONING_OBELISK_6611,
                    Vars.VARBIT_DIARY_ARDOUGNE_POP_BALLOON_IN_MONASTERY_6612,
                    Vars.VARBIT_DIARY_ARDOUGNE_BUY_WATER_VIAL_FROM_GENERAL_STORE_6613,
                    Vars.VARBIT_DIARY_ARDOUGNE_USE_NOTICEBOARD_NEAR_OBSERVATORY_6614,
                    Vars.VARBIT_DIARY_ARDOUGNE_KILL_SOMETHING_ON_KHAZARD_BATTLEFIELD_6615,
                    Vars.VARBIT_DIARY_ARDOUGNE_BUY_SKEWERED_KEBAB_AT_POISON_ARROW_6616,
                    Vars.VARBIT_DIARY_ARDOUGNE_VIEW_HUNTER_EQUIPMENT_IN_ALECKS_SHOP_6617,
                    Vars.VARBIT_DIARY_ARDOUGNE_TALK_TO_HEAD_SERVANT_AT_SERVANTS_GUILD_6618,
                    Vars.VARBIT_DIARY_ARDOUGNE_USE_RING_OF_DUELING_TO_CASTLE_WARS_6619,
                    Vars.VARBIT_DIARY_ARDOUGNE_TALK_TO_TINDEL_MERCHANT_ABOUT_SWORDS_6620,
                ),
                intArrayOf(
                    Vars.VARBIT_DIARY_ARDOUGNE_ENTER_UNICORN_PEN_USING_FAIRY_RINGS_6622,
                    Vars.VARBIT_DIARY_ARDOUGNE_TELEPORT_TO_WILDERNESS_USING_LEVER_6623,
                    Vars.VARBIT_DIARY_ARDOUGNE_GRAPPLE_OVER_YANILLE_SOUTHERN_WALL_6624,
                    Vars.VARBIT_DIARY_ARDOUGNE_CRAFT_RUNES_AT_OURANIA_ALTAR_6625,
                    Vars.VARBIT_DIARY_ARDOUGNE_SELL_RUBIUM_TO_EZEKIAL_LOVECRAFT_6626,
                    Vars.VARBIT_DIARY_ARDOUGNE_PICK_WATERMELONS_FROM_FARMING_PATCH_6627,
                    Vars.VARBIT_DIARY_ARDOUGNE_CAST_ARDOUGNE_TELEPORT_6650,
                    Vars.VARBIT_DIARY_ARDOUGNE_TRAVEL_TO_CASTLE_WARS_BY_BALLOON_6629,
                    Vars.VARBIT_DIARY_ARDOUGNE_CLAIM_BUCKETS_OF_SAND_FROM_BERT_6630,
                    Vars.VARBIT_DIARY_ARDOUGNE_RETURN_TO_PAST_AND_TALK_TO_SARAH_6631,
                    Vars.VARBIT_DIARY_ARDOUGNE_CATCH_FISH_AT_FISHING_PLATFORM_6632,
                    Vars.VARBIT_DIARY_ARDOUGNE_CROSS_RIVER_DOUGNE_USING_LOG_BALANCE_6633,
                    Vars.VARBIT_DIARY_ARDOUGNE_PICKPOCKET_MASTER_FARMER_6634,
                    Vars.VARBIT_DIARY_ARDOUGNE_STEAL_NATURE_RUNE_FROM_CHEST_6635,
                    Vars.VARBIT_DIARY_ARDOUGNE_MINE_COAL_EAST_OF_ARD_6636,
                    Vars.VARBIT_DIARY_ARDOUGNE_KILL_SWORDCHICK_IN_TOWER_OF_LIFE_6637,
                ),
                intArrayOf(
                    Vars.VARBIT_DIARY_ARDOUGNE_RECHARGE_BRACELET_OR_NECKLACE_AT_LEGENDS_GUILD_6639,
                    Vars.VARBIT_DIARY_ARDOUGNE_KILL_SHADOW_WARRIOR_IN_LEGENDS_GUILD_BASEMENT_6640,
                    Vars.VARBIT_DIARY_ARDOUGNE_ENTER_MAGIC_GUILD_IN_YANILLE_6641,
                    Vars.VARBIT_DIARY_ARDOUGNE_USE_MAGIC_GUILD_PORTAL_TO_THORMACS_TOWER_6642,
                    Vars.VARBIT_DIARY_ARDOUGNE_BE_ON_WINNING_SIDE_IN_CASTLE_WARS_6643,
                    Vars.VARBIT_DIARY_ARDOUGNE_CAST_OURANIA_TELEPORT_SPELL_6644,
                    Vars.VARBIT_DIARY_ARDOUGNE_PICKPOCKET_WATCHMAN_WHILE_WEARING_GLOVES_6645,
                    Vars.VARBIT_DIARY_ARDOUGNE_KILL_FROGEEL_IN_TOWER_OF_LIFE_6646,
                    Vars.VARBIT_DIARY_ARDOUGNE_ZOOKEEPER_PUT_YOU_IN_MONKEY_CAGE_6647,
                    Vars.VARBIT_DIARY_ARDOUGNE_KILL_OWN_JADE_VINE_AFTER_BACK_TO_MY_ROOTS_6648,
                    Vars.VARBIT_DIARY_ARDOUGNE_USE_AIR_GUITAR_EMOTE_NEAR_MUSICIAN_6649,
                    Vars.VARBIT_DIARY_ARDOUGNE_CAST_WATCHTOWER_TELEPORT_6628,
                    Vars.VARBIT_DIARY_ARDOUGNE_CROSS_MONKEY_BARS_IN_AGILITY_DUNGEON_6651,
                    Vars.VARBIT_DIARY_ARDOUGNE_CATCH_RED_SALAMANDER_OUTSIDE_OURANIA_ALTAR_6652,
                    Vars.VARBIT_DIARY_ARDOUGNE_PICK_PAPAYA_OR_COCONUT_NEAR_TREE_GNOME_VILLAGE_6653,
                    Vars.VARBIT_DIARY_ARDOUGNE_STEAL_BLOOD_RUNES_FROM_CHAOS_DRUID_TOWER_6654,
                    Vars.VARBIT_DIARY_ARDOUGNE_USE_CATAPULT_IN_CASTLE_WARS_AFTER_CONSTRUCTION_6655,
                ),
                intArrayOf(
                    Vars.VARBIT_DIARY_ARDOUGNE_CATCH_MANTA_RAY_6658,
                    Vars.VARBIT_DIARY_ARDOUGNE_CRAFT_RUNES_WITH_ABYSSAL_TITAN_6659,
                    Vars.VARBIT_DIARY_ARDOUGNE_PICKLOCK_YANILLE_DUNGEON_6660,
                    Vars.VARBIT_DIARY_ARDOUGNE_EMPTY_GIANT_POUCH_AT_OURANIA_6661,
                    Vars.VARBIT_DIARY_ARDOUGNE_MAKE_RUNE_CROSSBOW_IN_YANILLE_OR_WITCHAVEN_6662,
                ),
            ),
            DiaryType.SEERS_VILLAGE to arrayOf(
                intArrayOf(
                    Vars.VARBIT_DIARY_SEERS_PICK_5_FLAX_5782,
                    Vars.VARBIT_DIARY_SEERS_MYSTERIOUS_STATUE_5783,
                    Vars.VARBIT_DIARY_SEERS_SIR_GALAHAD_MAKE_TEA_5785,
                    Vars.VARBIT_DIARY_SEERS_TAKE_POISON_TO_KING_ARTHUR_5787,
                    Vars.VARBIT_DIARY_SEERS_SPIN_BOWSTRINGS_5786,
                    Vars.VARBIT_DIARY_SEERS_SINCLAIR_FLOUR_5788,
                    Vars.VARBIT_DIARY_SEERS_FORESTERS_ARMS_GIVE_5_LOCALS_GLASS_OF_CIDER_5790,
                    Vars.VARBIT_DIARY_SEERS_PLANT_JUTE_5789,
                    Vars.VARBIT_DIARY_SEERS_SINCLAIR_MANSION_USE_CHURN_5791,
                    Vars.VARBIT_DIARY_SEERS_BUY_CANDLE_5793,
                    Vars.VARBIT_DIARY_SEERS_PRAY_AT_ALTAR_5792,
                    Vars.VARBIT_DIARY_SEERS_CATCH_MACKEREL_5784,
                ),
                intArrayOf(
                    Vars.VARBIT_DIARY_SEERS_SINCLAIR_MANSION_USE_FREMENNIK_SHORTCUT_5799,
                    Vars.VARBIT_DIARY_SEERS_THORMAC_SORCERER_TALK_ABOUT_MYSTIC_STAVES_5805,
                    Vars.VARBIT_DIARY_SEERS_TRANSPORT_FULL_LOAD_OF_COAL_5794,
                    Vars.VARBIT_DIARY_SEERS_FIND_HIGHEST_POINT_5797,
                    Vars.VARBIT_DIARY_SEERS_DEFEAT_EACH_ELEMENTAL_TYPE_5795,
                    Vars.VARBIT_DIARY_SEERS_TELEPORT_TO_CAMELOT_5800,
                    Vars.VARBIT_DIARY_SEERS_RANGING_GUILD_KILL_EACH_TOWER_GUARD_5796,
                    Vars.VARBIT_DIARY_SEERS_ARCHERY_TICKETS_5798,
                    Vars.VARBIT_DIARY_SEERS_RANGING_GUILD_BUY_SOMETHING_FOR_TICKETS_5802,
                    Vars.VARBIT_DIARY_SEERS_FAMILIAR_FIREMAKING_5803,
                    Vars.VARBIT_DIARY_SEERS_FISHBOWL_CATCH_5804,
                    Vars.VARBIT_DIARY_SEERS_CATHERBY_CATCH_AND_COOK_BASS_5801,
                ),
                intArrayOf(
                    Vars.VARBIT_DIARY_SEERS_RANGING_GUILD_TELEPORT_5811,
                    Vars.VARBIT_DIARY_SEERS_CUT_5_YEW_LOGS_5807,
                    Vars.VARBIT_DIARY_SEERS_FLETCHING_5810,
                    Vars.VARBIT_DIARY_SEERS_ENTER_SEERS_COURTHOUSE_WITH_PIETY_5809,
                    Vars.VARBIT_DIARY_SEERS_DIAL_FAIRY_RING_MCGRUBORS_WOOD_5806,
                    Vars.VARBIT_DIARY_SEERS_LIGHT_MAGIC_LOG_5808,
                    Vars.VARBIT_DIARY_SEERS_HIGH_ALCH_MAGIC_SHORTBOW_INSIDE_BANK_5812,
                    Vars.VARBIT_DIARY_SEERS_CATHERBY_CATCH_5_SHARKS_5814,
                    Vars.VARBIT_DIARY_SEERS_CATHERBY_COOK_5_SHARKS_WITH_COOKING_GAUNTLETS_5815,
                    Vars.VARBIT_DIARY_SEERS_CHARGE_5_WATER_ORBS_AT_ONCE_5816,
                    Vars.VARBIT_DIARY_SEERS_GRAPPLE_FROM_WATER_OBELISK_TO_CATHERBY_SHORE_5813,
                ),
            ),
        )



        internal fun isDiaryVarp(id: Int): Boolean =
            id in Vars.VARP_KARAMJA_ACHIEVEMENT_DIARY_EASY_1000..Vars.VARP_KARAMJA_ACHIEVEMENT_DIARY_HARD_1002 || id in Vars.VARP_VARROCK_ACHIEVEMENT_DIARY_EASY_1071..Vars.VARP_VARROCK_ACHIEVEMENT_DIARY_HARD_1073 || id in Vars.VARP_LUMBRIDGE_ACHIEVEMENT_DIARY_BEGINNER_1256..Vars.VARP_LUMBRIDGE_ACHIEVEMENT_DIARY_MEDIUM_1258 ||
                id in Vars.VARP_FREMENNIK_ACHIEVEMENT_DIARY_1358..Vars.VARP_FALADOR_ACHIEVEMENT_DIARY_1361 || id in Vars.VARP_SEERS_ACHIEVEMENT_DIARY_EASY_1372..Vars.VARP_SEERS_ACHIEVEMENT_DIARY_HARD_1374 || id in Vars.VARP_ARDOUGNE_ACHIEVEMENT_DIARY_EASY_1562..Vars.VARP_ARDOUGNE_ACHIEVEMENT_DIARY_ELITE_1565

        private val KARAMJA_COMPLETION_BITS = intArrayOf(Vars.VARBIT_DIARY_KARAMJA_EASY_COMPLETED_3578, Vars.VARBIT_DIARY_KARAMJA_MEDIUM_COMPLETED_3599, Vars.VARBIT_DIARY_KARAMJA_HARD_COMPLETED_3611)
        private val VARROCK_COMPLETION_BITS = intArrayOf(Vars.VARBIT_DIARY_VARROCK_EASY_COMPLETED_3982, Vars.VARBIT_DIARY_VARROCK_MEDIUM_COMPLETED_3983, Vars.VARBIT_DIARY_VARROCK_HARD_COMPLETED_3984)
        private val LUMBRIDGE_COMPLETION_BITS = intArrayOf(Vars.VARBIT_DIARY_LUMBRIDGE_BEGINNER_COMPLETED_4942, Vars.VARBIT_DIARY_LUMBRIDGE_EASY_COMPLETED_4944, Vars.VARBIT_DIARY_LUMBRIDGE_MEDIUM_COMPLETED_4945)
        private val FALADOR_COMPLETION_BITS = intArrayOf(Vars.VARBIT_DIARY_FALADOR_EASY_COMPLETED_5688, Vars.VARBIT_DIARY_FALADOR_MEDIUM_COMPLETED_5689, Vars.VARBIT_DIARY_FALADOR_HARD_COMPLETED_5690)
        private val SEERS_COMPLETION_BITS = intArrayOf(Vars.VARBIT_DIARY_SEERS_EASY_COMPLETED_5779, Vars.VARBIT_DIARY_SEERS_MEDIUM_COMPLETED_5780, Vars.VARBIT_DIARY_SEERS_HARD_COMPLETED_5781)
        private val NO_COMPLETION_BITS = intArrayOf()
        private val ARDOUGNE_COMPLETION_BITS = intArrayOf(Vars.VARBIT_DIARY_ARDOUGNE_EASY_COMPLETED_6621, Vars.VARBIT_DIARY_ARDOUGNE_MEDIUM_COMPLETED_6638, Vars.VARBIT_DIARY_ARDOUGNE_HARD_COMPLETED_6656)

        /**
         * The interface component for the diary.
         * */
        const val DIARY_COMPONENT: Int = Components.QUESTJOURNAL_SCROLL_275


        private const val JOURNAL_HEADING = "<col=993300>"
        private const val RED = "<col=8A0808>"
        private const val BLUE = "<col=08088A>"
        private const val YELLOW = "<col=F7FE2E>"
        private const val GREEN = "<col=3ADF00>"

        /**
         * Removes the reward for a specific level from the player.
         *
         * @param player The player.
         * @param type The diary type.
         * @param level The level index.
         * @return True if a reward was removed.
         */
        fun removeRewardsFor(player: Player, type: DiaryType, level: Int): Boolean {
            val reward = type.rewards.getOrNull(level)?.firstOrNull() ?: return false // Only first reward is removable.
            val removed =
                removeItem(player,reward, Container.INVENTORY) || removeItem(player,reward, Container.BANK) || removeItem(player,reward, Container.EQUIPMENT)

            if (removed) player.debug("Removed previous reward")
            return removed
        }

        /**
         * Adds rewards for a specific level to the player's inventory.
         *
         * @param player The player.
         * @param type The diary type.
         * @param level The level index.
         * @return True if all rewards were successfully added.
         */
        fun addRewardsFor(player: Player, type: DiaryType, level: Int): Boolean {
            if (level !in type.rewards.indices) return false
            val rewards = type.getRewards(level)
            if (rewards.isEmpty() || rewards.any { it.amount <= 0 }) return false
            // Container.add may silently truncate a requested quantity. Preflight
            // all rewards together, including multiple non-stackable lamps.
            val quantities = rewards.groupBy { it.id }.mapValues { (_, items) ->
                items.sumOf { it.amount.toLong() }
            }
            var slots = 0L
            for ((id, amount) in quantities) {
                if (amount > Int.MAX_VALUE) return false
                val item = Item(id, amount.toInt())
                if (!player.inventory.hasSpaceFor(item)) return false
                slots += if (item.definition.isStackable) {
                    if (amountInInventory(player, id) > 0) 0L else 1L
                } else amount
            }
            if (slots > freeSlots(player)) return false

            val before = quantities.keys.associateWith { amountInInventory(player, it) }
            for (reward in rewards) {
                val previous = amountInInventory(player, reward.id)
                val success = addItem(player, reward.id, reward.amount)
                if (!success || amountInInventory(player, reward.id) - previous != reward.amount) {
                    for ((id, count) in before) {
                        val added = amountInInventory(player, id) - count
                        if (added > 0) removeItem(player, Item(id, added), Container.INVENTORY)
                    }
                    return false
                }
            }
            return true
        }

        /**
         * Flags a level as rewarded and handles reward replacement.
         *
         * @param player The player.
         * @param type The diary type.
         * @param level The level index.
         * @return True if the reward was successfully granted.
         */
        fun flagRewarded(player: Player, type: DiaryType, level: Int): Boolean {
            if (level !in type.rewards.indices) return false
            if (!canClaimLevelRewards(player, type, level)) return false

            return if (addRewardsFor(player, type, level)) {
                if (type != DiaryType.ARDOUGNE || level != type.levelIndex(DiaryLevel.ELITE)) {
                    for (previous in 0 until level) removeRewardsFor(player, type, previous)
                }
                player.achievementDiaryManager.getDiary(type)?.let {
                    it.setLevelRewarded(level)
                    it.drawStatus(player)
                }
                true
            } else {
                sendMessage(player, "You do not have enough space in your inventory to claim these rewards.")
                false
            }
        }

        /**
         * Checks if the reward for a level can be replaced.
         *
         * @param player The player.
         * @param type The diary type.
         * @param level The level index.
         * @return True if replacement is possible.
         */
        fun canReplaceReward(player: Player, type: DiaryType, level: Int): Boolean {
            if (type == DiaryType.ARDOUGNE && level == type.levelIndex(DiaryLevel.ELITE)) return false
            val reward = type.rewards.getOrNull(level)?.firstOrNull() ?: return false
            val claimed = hasCompletedLevel(player, type, level) && hasClaimedLevelRewards(
                player,
                type,
                level
            ) && !player.hasItem(reward)

            val replacementLimit = if (type == DiaryType.ARDOUGNE) type.levelIndex(DiaryLevel.ELITE) else type.rewards.size
            return claimed && (level + 1 until replacementLimit).none { hasClaimedLevelRewards(player, type, it) }
        }

        /**
         * Grants a replacement reward if possible.
         *
         * @param player The player.
         * @param type The diary type.
         * @param level The level index.
         * @return True if the replacement was successfully granted.
         */
        fun grantReplacement(player: Player, type: DiaryType, level: Int): Boolean {
            val reward = type.rewards.getOrNull(level)?.firstOrNull() ?: return false
            return canReplaceReward(player, type, level) && addItem(player, reward.id)
        }

        /**
         * Checks if a level has been completed.
         *
         * @param player The player.
         * @param type The diary type.
         * @param level The level index.
         * @return True if the level is complete.
         */
        fun hasCompletedLevel(player: Player, type: DiaryType, level: Int): Boolean {
            if (level !in type.levelNames.indices) return false
            return player.achievementDiaryManager.getDiary(type)?.isComplete(level, cumulative = true) == true
        }

        /**
         * Checks if a level's reward has been claimed.
         *
         * @param player The player.
         * @param type The diary type.
         * @param level The level index.
         * @return True if the reward has been claimed.
         */
        fun hasClaimedLevelRewards(player: Player, type: DiaryType?, level: Int): Boolean {
            return player.achievementDiaryManager.getDiary(type)?.isLevelRewarded(level) == true
        }

        /**
         * Checks if a level's rewards can be claimed.
         *
         * @param player The player.
         * @param type The diary type.
         * @param level The level index.
         * @return True if rewards can be claimed.
         */
        fun canClaimLevelRewards(player: Player, type: DiaryType, level: Int): Boolean {
            if (level !in type.rewards.indices) return false
            val eliteLevel = type.levelIndex(DiaryLevel.ELITE)
            if (type == DiaryType.ARDOUGNE && level == eliteLevel &&
                player.achievementDiaryManager.getDiary(type)?.isStarted(eliteLevel) != true) return false
            val replacementLimit = if (type == DiaryType.ARDOUGNE && level < eliteLevel) eliteLevel else type.rewards.size
            val nextLevelClaimed = (level + 1 until replacementLimit).any { hasClaimedLevelRewards(player, type, it) }
            val currentClaimed = hasClaimedLevelRewards(player, type, level)
            val completed = hasCompletedLevel(player, type, level)
            return completed && !currentClaimed && !nextLevelClaimed
        }

        /**
         * Returns the rewards for a given diary type and level.
         *
         * @param type The diary type.
         * @param level The level index.
         * @return Array of items rewarded at this level.
         */
        fun getRewards(type: DiaryType, level: Int): Array<Item> = type.getRewards(level)
    }
}
