package content.region.kandarin.gnome_stronghold.quest.makinghistory.dialogue

import content.data.Quests

import content.region.kandarin.east_ardougne.quest.biohazard.dialogue.KingLathasBiohazardQuestDialogue
import content.region.kandarin.gnome_stronghold.quest.makinghistory.MHUtils
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the King Lathas dialogue.
 */
@Initializable
class KingLathasDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args.getOrNull(0) as? NPC ?: return false

        val questStage = getQuestStage(player, Quests.BIOHAZARD.questName)
        val progress = getVarbit(player, MHUtils.PROGRESS)
        val historyStage = getQuestStage(player, Quests.MAKING_HISTORY.questName)

        when {
            questStage in 16..99 -> {
                end()
                openDialogue(player, KingLathasBiohazardQuestDialogue())
                return true
            }

            historyStage == 99 && hasAnItem(player, Items.LETTER_6757).exists() -> {
                npcl(Chathead.FRIENDLY, "Have you taken that letter to Jorral yet?")
                stage = 9
            }

            historyStage == 99 && !hasAnItem(player, Items.LETTER_6757).exists() -> {
                playerl(Chathead.FRIENDLY, "Excuse me sire, but I seem to have lost that letter you gave me.")
                stage = 10
            }

            historyStage in 1..98 && progress == 3 && inInventory(player, Items.LETTER_6756) -> {
                npcl(Chathead.FRIENDLY, "What would you like to talk about?")
            }

            else -> {
                end()
                stage = END_DIALOGUE
                sendMessage(player, "King Lathas is not interested in talking.")
            }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        npc = NPC(NPCs.KINGLATHAS_364)
        when (stage) {
            0 -> options("Jorral and the outpost", "West Ardougne").also { stage++ }
            1 -> when (buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "Jorral and the outpost").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "West Ardougne").also { stage++ }
            }
            2 -> playerl(Chathead.FRIENDLY, "Excuse me. I have been asked to hand you this from Jorral at the outpost.").also { stage++ }
            3 -> npcl(Chathead.FRIENDLY, "I see.").also { stage++ }
            4 -> sendItemDialogue(player, Items.LETTER_6756, "The King reads the letter.").also { stage++ }
            5 -> npcl(Chathead.FRIENDLY, "I had no idea that place had any value at all! All this about my great-grandfather and Jorral's plans to make it into a museum makes for a convincing case.").also { stage++ }
            6 -> playerl(Chathead.FRIENDLY, "I am sure he only wants what is best.").also { stage++ }
            7 -> npcl(Chathead.FRIENDLY, "Very well, I will comply with his request. Take this letter back to him with my kind regards.").also { stage++ }
            8 -> {
                if (getQuestStage(player, Quests.MAKING_HISTORY.questName) in 1..98 &&
                    getVarbit(player, MHUtils.PROGRESS) == 3 && removeItem(player, Items.LETTER_6756)) {
                    end()
                    playerl(Chathead.FRIENDLY, "Thank you.")
                    addItemOrDrop(player, Items.LETTER_6757)
                    setQuestStage(player, Quests.MAKING_HISTORY.questName, 99)
                }
            }
            9 -> playerl(Chathead.FRIENDLY, "I'm working on it!").also { stage = END_DIALOGUE }
            10 -> npcl(Chathead.FRIENDLY, "Very well, take another.").also { stage++ }
            11 -> {
                end()
                if (getQuestStage(player, Quests.MAKING_HISTORY.questName) == 99 && !hasAnItem(player, Items.LETTER_6757).exists()) {
                    addItemOrDrop(player, Items.LETTER_6757)
                }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.KINGLATHAS_364)
}
