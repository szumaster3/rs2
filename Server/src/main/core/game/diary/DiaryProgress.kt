package core.game.diary

import content.region.karamja.diary.KaramjaAchievementDiary
import content.region.fremennik.diary.FremennikAchievementDiary
import content.region.kandarin.seers_village.diary.SeersAchievementDiary
import core.game.node.entity.player.link.diary.DiaryType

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
) {
    KARAMJA_BANANAS(DiaryType.KARAMJA, DiaryLevel.EASY, KaramjaAchievementDiary.Companion.EasyTasks.PICK_5_BANANAS, 3566, 5),
    KARAMJA_SEAWEED(DiaryType.KARAMJA, DiaryLevel.EASY, KaramjaAchievementDiary.Companion.EasyTasks.PICK_5_SEAWEED, 3573, 5),
    KARAMJA_PALM_LEAVES(DiaryType.KARAMJA, DiaryLevel.HARD, KaramjaAchievementDiary.Companion.HardTasks.PICK_5_PALM_LEAVES, 3607, 5),
    FREMENNIK_ROCK_CRABS(DiaryType.FREMENNIK, DiaryLevel.EASY, FremennikAchievementDiary.Companion.EasyTasks.KILL_5_ROCK_CRABS, 5649, 5, completionOnly = true),
    FREMENNIK_DAGANNOTHS(DiaryType.FREMENNIK, DiaryLevel.HARD, FremennikAchievementDiary.Companion.HardTasks.KILL_3_DAGANNOTHS, 5669, 3, completionOnly = true),
    FREMENNIK_SEAWEED(DiaryType.FREMENNIK, DiaryLevel.EASY, FremennikAchievementDiary.Companion.EasyTasks.PICK_3_SEAWEED, 5653, 3, true),
    SEERS_FLAX(DiaryType.SEERS_VILLAGE, DiaryLevel.EASY, SeersAchievementDiary.Companion.EasyTasks.PICK_5_FLAX, 5782, 5),
    SEERS_YEW_LOGS(DiaryType.SEERS_VILLAGE, DiaryLevel.HARD, SeersAchievementDiary.Companion.HardTasks.CUT_5_YEW_LOGS, 5806, 5, true),
    SEERS_CATCH_SHARKS(DiaryType.SEERS_VILLAGE, DiaryLevel.HARD, SeersAchievementDiary.Companion.HardTasks.CATHERBY_CATCH_5_SHARKS, 5814, 5),
    SEERS_COOK_SHARKS(DiaryType.SEERS_VILLAGE, DiaryLevel.HARD, SeersAchievementDiary.Companion.HardTasks.CATHERBY_COOK_5_SHARKS_WITH_COOKING_GAUNTLETS, 5815, 5),
    SEERS_ELEMENTALS(DiaryType.SEERS_VILLAGE, DiaryLevel.MEDIUM, SeersAchievementDiary.Companion.MediumTasks.DEFEAT_EACH_ELEMENTAL_TYPE, 5795, 15, true),
    SEERS_TOWER_GUARDS(DiaryType.SEERS_VILLAGE, DiaryLevel.MEDIUM, SeersAchievementDiary.Companion.MediumTasks.RANGING_GUILD_KILL_EACH_TOWER_GUARD, 5796, 15, true);

    val levelIndex: Int = type.levelNames.indexOf(level.name.lowercase().replaceFirstChar { it.uppercase() })
    val completedValue: Int get() = if (completionOnly) 1 else target

    companion object {
        private val byDiary = values().groupBy { it.type }

        fun forDiary(type: DiaryType): List<DiaryProgress> = byDiary[type].orEmpty()
    }
}
