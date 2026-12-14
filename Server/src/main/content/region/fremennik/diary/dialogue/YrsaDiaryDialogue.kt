package content.region.fremennik.diary.dialogue

import core.game.diary.DiaryLevel
import core.game.dialogue.DialogueFile
import core.game.dialogue.FaceAnim
import core.game.node.entity.player.link.diary.Diary
import core.game.node.entity.player.link.diary.DiaryType
import core.game.world.GameWorld
import core.tools.END_DIALOGUE

/**
 * Represents the Yrsa diary dialogue.
 */
class YrsaDiaryDialogue : DialogueFile() {

    private val level = DiaryType.FREMENNIK.levelIndex(DiaryLevel.MEDIUM)

    override fun handle(componentID: Int, buttonID: Int) {
        val adventurer = player ?: return
        when (stage) {
            0 -> {
                if (Diary.canClaimLevelRewards(adventurer, DiaryType.FREMENNIK, level)) {
                    player(FaceAnim.FRIENDLY, "I have a question about my Achievement Diary").also { stage = 10 }
                } else if (Diary.canReplaceReward(adventurer, DiaryType.FREMENNIK, level)) {
                    player(FaceAnim.FRIENDLY, "I need a new pair of boots.").also { stage = 12 }
                } else {
                    player(FaceAnim.FRIENDLY, "About the Achievement Diary...").also { stage = 13 }
                }
            }
            10 -> player("I've completed all of the medium tasks in my Fremennik", "Achievement Diary.").also { stage++ }
            11, 12 -> {
                val claim = stage == 11
                val eligible = if (claim) Diary.canClaimLevelRewards(adventurer, DiaryType.FREMENNIK, level)
                    else Diary.canReplaceReward(adventurer, DiaryType.FREMENNIK, level)
                if (!eligible) {
                    end()
                    return
                }
                val received = if (claim) Diary.flagRewarded(adventurer, DiaryType.FREMENNIK, level)
                    else Diary.grantReplacement(adventurer, DiaryType.FREMENNIK, level)
                if (!received) {
                    npc(FaceAnim.FRIENDLY, "Although, you'll have to come back when you've the space", "to take them.")
                    stage = END_DIALOGUE
                    return
                }
                if (claim) {
                    npc("There you go. They're powerful things in their own", "way, so take care to study them and find all the ways", "they can help you.")
                } else {
                    npc("So you have. I have some special boots I've kept aside", "for you.")
                }
                stage = 21
            }
            13 -> options("What is the Achievement Diary?", "What are the rewards?", "How do I claim the rewards?", "See you later.").also { stage++ }
            14 -> when (buttonID) {
                1 -> playerl(FaceAnim.ASKING, "What is the Achievement Diary?").also { stage = 15 }
                2 -> playerl(FaceAnim.ASKING, "What are the rewards?").also { stage = 18 }
                3 -> playerl(FaceAnim.ASKING, "How do I claim the rewards?").also { stage = 20 }
                4 -> playerl(FaceAnim.ASKING, "See you later.").also { stage = END_DIALOGUE }
            }
            15 -> npc(FaceAnim.FRIENDLY, "Very well; the Achievements Diary is a collection of", "Tasks you may wish to complete while adventuring", "world of ${GameWorld.settings!!.name}. You can earn special rewards", "for completing Tasks.").also { stage++ }
            16 -> npc(FaceAnim.NEUTRAL, "Some also give items that will help to complete", "other tasks, and many count as progress towards", "the set for the area they're in.").also { stage++ }
            17 -> npc(FaceAnim.NEUTRAL, "Some of the Fremennik diary tasks are simple, some will", "require certain skill levels, and some might require", "quests to be started or completed.").also { stage = 13 }
            18 -> npc(FaceAnim.NEUTRAL, "For completing the Fremennik diaries, you are presented", "with a pair of sea boots. These boots will become increasingly", "useful with each difficulty level of the set that you complete.").also { stage++ }
            19 -> npc(FaceAnim.NEUTRAL, "When you are presented with your rewards,", "you will be told of their uses.").also { stage = 13 }
            20 -> npc("To claim your Fremennik diary rewards", "speak to Council Workman south of the Rellekka,", "Advisor Ghrim on Miscellania, or myself.").also { stage = 13 }
            21 -> playerl(FaceAnim.HAPPY, "Thanks!").also { stage = 13 }
            100 -> end()
        }
    }
}
