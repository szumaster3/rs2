package content.region.kandarin.west_ardougne.diary.dialogue

import content.data.GameAttributes
import core.api.*
import core.game.diary.DiaryLevel
import core.game.dialogue.DialogueFile
import core.game.dialogue.FaceAnim
import core.game.dialogue.IfTopic
import core.game.dialogue.Topic
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.Diary
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.item.Item
import core.tools.END_DIALOGUE
import shared.consts.Items

class AleckDiaryDialogue : DialogueFile() {
    private val eliteLevel = DiaryType.ARDOUGNE.levelIndex(DiaryLevel.ELITE)
    private var spareLevel = -1

    override fun handle(componentID: Int, buttonID: Int) {
        val p = player ?: return
        val diary = p.achievementDiaryManager.getDiary(DiaryType.ARDOUGNE) ?: run { end(); return }
        when (stage) {
            0 -> when {
                Diary.canClaimLevelRewards(p, DiaryType.ARDOUGNE, 2) ->
                    playerl("I've completed all of the Hard Tasks in the Ardougne set.").also { stage = 1 }
                Diary.canClaimLevelRewards(p, DiaryType.ARDOUGNE, eliteLevel) ->
                    playerl("I've completed all the Elite Tasks in the Ardougne set.").also { stage = 10 }
                Diary.canReplaceReward(p, DiaryType.ARDOUGNE, 2) ->
                    npc("How's the cloak?").also { stage = 20 }
                else -> showMenu(p, diary)
            }
            1 -> npcl(FaceAnim.FRIENDLY, "Oh! So you have, well done! I have a lovely cloak here for you.").also { stage = 2 }
            2 -> {
                if (!Diary.flagRewarded(p, DiaryType.ARDOUGNE, 2)) { end(); return }
                sendDoubleItemDialogue(p, Items.ARDOUGNE_CLOAK_3_15349, Items.ANTIQUE_LAMP_15350, "Aleck hands you a cloak and a lamp.")
                stage = 3
            }
            3 -> npcl(FaceAnim.FRIENDLY, "There you are. I think you'll find you can now, umm, shall we say 'expropriate' things around the world more easily while wearing that cloak.").also { stage = 4 }
            4 -> npcl(FaceAnim.FRIENDLY, "Also, you may find Cromperty can help you out with your runecrafting. There may be other effects, too; it's quite an enigma.").also { stage = 5 }
            5 -> player("Thanks!").also { stage = 6 }
            6 -> npc("You're welcome.").also { stage = 0 }
            10 -> npcl(FaceAnim.FRIENDLY, "My warmest congratulations! I expect you'll be wanting a reward, eh?").also { stage = 11 }
            11 -> player("Yes please.").also { stage = 12 }
            12 -> npcl(FaceAnim.FRIENDLY, "Well, it looks like you've explored pretty much everywhere! A suitable reward is in order.").also { stage = 13 }
            13 -> player("Great! Thanks.").also { stage = 14 }
            14 -> npcl(FaceAnim.HAPPY, "Wow, that is impressive! You've far surpassed my expectations, well done.").also { stage = 15 }
            15 -> {
                if (!Diary.flagRewarded(p, DiaryType.ARDOUGNE, eliteLevel)) { end(); return }
                sendItemDialogue(p, Items.ANTIQUE_LAMP_15351, "Aleck hands you four old lamps and does something to your cloak that you can't quite see.")
                stage = 16
            }
            16 -> npcl(FaceAnim.FRIENDLY, "There you are. That should help you with the cloak's reluctance to teleport you to the farming patch north of Ardougne more than once a day.").also { stage = 17 }
            17 -> player("Thanks!").also { stage = 18 }
            18 -> npc("You're welcome.").also { stage = 0 }
            20 -> player("I lost it.").also { stage = 21 }
            21 -> npcl(FaceAnim.FRIENDLY, "Really? Here, I found another in the storeroom.").also { stage = 22 }
            22 -> {
                if (!Diary.grantReplacement(p, DiaryType.ARDOUGNE, 2)) {
                    sendMessage(p, "You do not have enough space in your inventory for another cloak.")
                    end()
                    return
                }
                sendItemDialogue(p, Items.ARDOUGNE_CLOAK_3_15349, "Aleck hands you another cloak.")
                stage = 0
            }
            30 -> {
                if (!diary.unlockArdougneElite(p)) { end(); return }
                npcl(FaceAnim.FRIENDLY, "There are five more tasks for you to complete. I've added them to your Achievement Diary.")
                stage = 90
            }
            40 -> npcl(FaceAnim.FRIENDLY, "Very well: the Achievement System is a collection of deeds you may wish to complete while adventuring around the world.").also { stage = 41 }
            41 -> npc("You can earn special rewards for completing certain", "achievements.").also { stage = 42 }
            42 -> npcl(FaceAnim.FRIENDLY, "Some also give items that will help complete other achievements, and many count as progress towards the set for the area they're in.").also { stage = 43 }
            43 -> showTopics(
                Topic("Tell me about the set reward for this locality.", 44),
                Topic("How do I claim these rewards?", 47),
                Topic("Sorry, I was just leaving.", END_DIALOGUE)
            )
            44 -> npc("For completing the Ardougne set, you are presented", "with a cloak.").also { stage = 45 }
            45 -> npcl(FaceAnim.FRIENDLY, "This cloak will become increasingly useful with each difficulty level of the set that you complete.").also { stage = 46 }
            46 -> npcl(FaceAnim.FRIENDLY, "When you are presented with your rewards, you will be told of their uses.").also { stage = 43 }
            47 -> npcl(FaceAnim.FRIENDLY, "You need to complete all of the Tasks in a set of a particular difficulty, then you can claim your reward.").also { stage = 48 }
            48 -> npcl(FaceAnim.FRIENDLY, "Some of the Ardougne set's Tasks are simple, some will require certain skill levels, and some might require quests to be started or completed.").also { stage = 49 }
            49 -> npcl(FaceAnim.FRIENDLY, "To claim your Ardougne set rewards, speak to Ardougne's town crier, Doctor Orbon in East Ardougne church, or myself.").also { stage = 43 }
            50 -> showTopics(
                IfTopic("Ardougne cloak 1", 51, canBuySpare(p, 0), true),
                IfTopic("Ardougne cloak 2", 52, canBuySpare(p, 1), true),
                IfTopic("Ardougne cloak 3", 53, canBuySpare(p, 2), true),
                Topic("Sorry, I was just leaving.", END_DIALOGUE)
            )
            in 51..53 -> {
                spareLevel = stage - 51
                if (!canBuySpare(p, spareLevel)) { end(); return }
                npcl(FaceAnim.FRIENDLY, "Ardougne cloak ${spareLevel + 1}? Yes, but I'm afraid it would cost you ${prices[spareLevel]} coins.")
                stage = 54
            }
            54 -> {
                if (spareLevel !in cloakIds.indices || !canBuySpare(p, spareLevel)) { end(); return }
                showTopics(Topic("Yes", 55, true), Topic("No", 56, true), title = "Purchase another for ${prices[spareLevel]} coins?")
            }
            55 -> {
                if (!buySpare(p)) { end(); return }
                sendItemDialogue(p, cloakIds[spareLevel], "You're handed another Ardougne cloak ${spareLevel + 1}.")
                stage = 90
            }
            56 -> player("No thanks.").also { stage = END_DIALOGUE }
            60 -> {
                if (!Diary.hasClaimedLevelRewards(p, DiaryType.ARDOUGNE, 2)) { end(); return }
                val alternate = getAttribute(p, GameAttributes.ATTRIBUTE_WATCHTOWER_ALT_TELE, false)
                showTopics(Topic("Yes", 61, true), Topic("No", END_DIALOGUE, true), title = "Toggle Watchtower Teleport to ${if (alternate) "Watchtower" else "Yanille"}?")
            }
            61 -> {
                if (!Diary.hasClaimedLevelRewards(p, DiaryType.ARDOUGNE, 2)) { end(); return }
                val alternate = !getAttribute(p, GameAttributes.ATTRIBUTE_WATCHTOWER_ALT_TELE, false)
                setAttribute(p, GameAttributes.ATTRIBUTE_WATCHTOWER_ALT_TELE, alternate)
                sendMessage(p, "Watchtower Teleport will now teleport you to the ${if (alternate) "centre of Yanille" else "Watchtower"}.")
                end()
            }
            90 -> showMenu(p, diary)
        }
    }

    private fun showMenu(p: Player, diary: Diary) {
        showTopics(
            IfTopic("Are there any more tasks?", 30, diary.canUnlockArdougneElite()),
            Topic("Tell me about the Achievement System.", 40),
            IfTopic("Could I buy a spare of the reward?", 50, cloakIds.indices.any { canBuySpare(p, it) }),
            IfTopic("I'd like to change my teleport point.", 60, Diary.hasClaimedLevelRewards(p, DiaryType.ARDOUGNE, 2)),
            Topic("Sorry, I was just leaving.", END_DIALOGUE)
        )
    }

    private fun canBuySpare(p: Player, level: Int): Boolean =
        level in cloakIds.indices && (level..2).any { Diary.hasClaimedLevelRewards(p, DiaryType.ARDOUGNE, it) }

    private fun buySpare(p: Player): Boolean {
        if (!canBuySpare(p, spareLevel)) return false
        val price = costs[spareLevel]
        val coins = amountInInventory(p, Items.COINS_995)
        if (coins < price) {
            sendMessage(p, "You do not have enough coins to buy another cloak.")
            return false
        }
        if (!hasSpaceFor(p, cloakIds[spareLevel]) && coins != price) {
            sendMessage(p, "You do not have enough space in your inventory for another cloak.")
            return false
        }
        if (!removeItem(p, Item(Items.COINS_995, price))) return false
        if (addItem(p, cloakIds[spareLevel])) return true
        addItem(p, Items.COINS_995, price)
        sendMessage(p, "You do not have enough space in your inventory for another cloak.")
        return false
    }

    companion object {
        private val cloakIds = intArrayOf(Items.ARDOUGNE_CLOAK_1_15345, Items.ARDOUGNE_CLOAK_2_15347, Items.ARDOUGNE_CLOAK_3_15349)
        private val costs = intArrayOf(1500, 2500, 7500)
        private val prices = arrayOf("1,500", "2,500", "7,500")
    }
}
