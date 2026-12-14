package core.game.diary

import content.region.karamja.diary.KaramjaAchievementDiary
import content.region.fremennik.diary.FremennikAchievementDiary
import content.region.kandarin.seers_village.diary.SeersAchievementDiary
import core.game.node.entity.player.link.diary.DiaryType
import shared.consts.Vars

private const val SEERS_YEW_LOGS_PROGRESS_KEY = 5806

/**
 * Progress requirements and client completion flags for multi-step diary tasks.
 */
enum class DiaryProgress(
    val type: DiaryType,
    val level: DiaryLevel,
    val task: Int,
    val varbitId: Int,
    val target: Int,
    val completionOnly: Boolean = false,
    val progressKey: Int? = if (completionOnly) varbitId else null,
) {
    KARAMJA_BANANAS(DiaryType.KARAMJA, DiaryLevel.EASY, KaramjaAchievementDiary.Companion.EasyTasks.PICK_5_BANANAS, Vars.VARBIT_DIARY_KARAMJA_EASY_PICK_5_BANANAS_3566, 5),
    KARAMJA_SEAWEED(DiaryType.KARAMJA, DiaryLevel.EASY, KaramjaAchievementDiary.Companion.EasyTasks.PICK_5_SEAWEED, Vars.VARBIT_DIARY_KARAMJA_PICK_5_SEAWEED_3573, 5),
    KARAMJA_PALM_LEAVES(DiaryType.KARAMJA, DiaryLevel.HARD, KaramjaAchievementDiary.Companion.HardTasks.PICK_5_PALM_LEAVES, Vars.VARBIT_DIARY_KARAMJA_PICK_5_PALM_LEAVES_3607, 5),
    FREMENNIK_ROCK_CRABS(DiaryType.FREMENNIK, DiaryLevel.EASY, FremennikAchievementDiary.Companion.EasyTasks.KILL_5_ROCK_CRABS, Vars.VARBIT_DIARY_FREMENNIK_KILL_5_ROCK_CRABS_5649, 5, completionOnly = true),
    FREMENNIK_VIALS(DiaryType.FREMENNIK, DiaryLevel.MEDIUM, FremennikAchievementDiary.Companion.MediumTasks.MAKE_3_VIALS, Vars.VARBIT_DIARY_FREMENNIK_MAKE_3_VIALS_5661, 3, completionOnly = true),
    FREMENNIK_DAGANNOTHS(DiaryType.FREMENNIK, DiaryLevel.HARD, FremennikAchievementDiary.Companion.HardTasks.KILL_3_DAGANNOTHS, Vars.VARBIT_DIARY_FREMENNIK_KILL_3_DAGANNOTHS_5669, 3, completionOnly = true),
    FREMENNIK_SEAWEED(DiaryType.FREMENNIK, DiaryLevel.EASY, FremennikAchievementDiary.Companion.EasyTasks.PICK_3_SEAWEED, Vars.VARBIT_DIARY_FREMENNIK_PICK_3_SEAWEED_5653, 3, true),
    SEERS_FLAX(DiaryType.SEERS_VILLAGE, DiaryLevel.EASY, SeersAchievementDiary.Companion.EasyTasks.PICK_5_FLAX, Vars.VARBIT_DIARY_SEERS_PICK_5_FLAX_5782, 5),
    SEERS_YEW_LOGS(DiaryType.SEERS_VILLAGE, DiaryLevel.HARD, SeersAchievementDiary.Companion.HardTasks.CUT_5_YEW_LOGS, Vars.VARBIT_DIARY_SEERS_CUT_5_YEW_LOGS_5807, 5, progressKey = SEERS_YEW_LOGS_PROGRESS_KEY),
    SEERS_CATCH_SHARKS(DiaryType.SEERS_VILLAGE, DiaryLevel.HARD, SeersAchievementDiary.Companion.HardTasks.CATHERBY_CATCH_5_SHARKS, Vars.VARBIT_DIARY_SEERS_CATHERBY_CATCH_5_SHARKS_5814, 5),
    SEERS_COOK_SHARKS(DiaryType.SEERS_VILLAGE, DiaryLevel.HARD, SeersAchievementDiary.Companion.HardTasks.CATHERBY_COOK_5_SHARKS_WITH_COOKING_GAUNTLETS, Vars.VARBIT_DIARY_SEERS_CATHERBY_COOK_5_SHARKS_WITH_COOKING_GAUNTLETS_5815, 5),
    SEERS_BASS(DiaryType.SEERS_VILLAGE, DiaryLevel.MEDIUM, SeersAchievementDiary.Companion.MediumTasks.CATHERBY_CATCH_AND_COOK_BASS, Vars.VARBIT_DIARY_SEERS_CATHERBY_CATCH_AND_COOK_BASS_5801, 3, true),
    SEERS_ELEMENTALS(DiaryType.SEERS_VILLAGE, DiaryLevel.MEDIUM, SeersAchievementDiary.Companion.MediumTasks.DEFEAT_EACH_ELEMENTAL_TYPE, Vars.VARBIT_DIARY_SEERS_DEFEAT_EACH_ELEMENTAL_TYPE_5795, 15, true),
    SEERS_TOWER_GUARDS(DiaryType.SEERS_VILLAGE, DiaryLevel.MEDIUM, SeersAchievementDiary.Companion.MediumTasks.RANGING_GUILD_KILL_EACH_TOWER_GUARD, Vars.VARBIT_DIARY_SEERS_RANGING_GUILD_KILL_EACH_TOWER_GUARD_5796, 15, true);

    val levelIndex: Int = type.levelNames.indexOf(level.name.lowercase().replaceFirstChar { it.uppercase() })
    val completedValue: Int get() = if (completionOnly) 1 else target

    companion object {
        private val byDiary = values().groupBy { it.type }

        fun forDiary(type: DiaryType): List<DiaryProgress> = byDiary[type].orEmpty()
    }
}
