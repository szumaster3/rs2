package content.region.kandarin.gnome_stronghold.quest.makinghistory.dialogue

import content.data.Quests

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
 * Represents the Melina dialogue.
 */
@Initializable
class MelinaDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        val questStage = getQuestStage(player, Quests.MAKING_HISTORY.questName)
        val droalakProgress = getVarbit(player, MHUtils.DROALAK_PROGRESS)

        if (!inEquipment(player, Items.GHOSTSPEAK_AMULET_552)) {
            npcl(Chathead.FRIENDLY, "wooo wooo")
            return true
        }

        if (questStage >= 1 && inInventory(player, Items.SAPPHIRE_AMULET_1694) && droalakProgress == 2) {
            playerl(Chathead.FRIENDLY, "If you don't mind me asking, are you Melina?")
            stage = 4
            return true
        }

        else if (questStage >= 1) {
            playerl(Chathead.FRIENDLY, "Hi.")
            stage = 1
        }

        else {
            npcl(Chathead.HALF_GUILTY, "Leave me be.")
            stage = END_DIALOGUE
        }

        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> sendDialogue(player, "You cannot understand the ghost.").also { stage = END_DIALOGUE }
            1 -> npcl(Chathead.FRIENDLY, "Oh why did he leave me? Did he truly love me?").also { stage++ }
            2 -> playerl(Chathead.FRIENDLY, "Erm. I think you're talking about Droalak. I believe he did love you and he's very sorry for leaving you!").also { stage++ }
            3 -> npcl(Chathead.FRIENDLY, "You're giving me empty words. That is all.").also { stage = END_DIALOGUE }
            4 -> npcl(Chathead.FRIENDLY, "That I am. What's it to you?").also { stage++ }
            5 -> playerl(Chathead.FRIENDLY, "I've been talking to Droalak. I believe he left you but never returned.").also { stage++ }
            6 -> npcl(Chathead.FRIENDLY, "He did. I suppose he has asked you to tell me he's sorry. What an empty gesture!").also { stage++ }
            7 -> playerl(Chathead.FRIENDLY, "Well actually he told me to give you this amulet.").also { stage++ }
            8 -> npcl(Chathead.FRIENDLY, "A sapphire amulet! He remembers! It's just like the one he gave me before he left.").also { stage++ }
            9 -> playerl(Chathead.FRIENDLY, "I honestly believe he's sorry.").also { stage++ }
            10 -> npcl(Chathead.FRIENDLY, "I'm so glad. Please, tell him I forgive him!").also { stage++ }
            11 -> playerl(Chathead.FRIENDLY, "I will.").also { stage++ }
            12 -> npcl(Chathead.FRIENDLY, "At last I feel complete. Farewell.").also { stage++ }
            13 -> playerl(Chathead.FRIENDLY, "Goodbye.").also { stage++ }
            14 -> {
                end()
                if (getVarbit(player, MHUtils.DROALAK_PROGRESS) == 2 && removeItem(player, Items.SAPPHIRE_AMULET_1694)) {
                    setVarbit(player, MHUtils.DROALAK_PROGRESS, 4, true)
                    transformNpc(npc, NPCs.MAKINGHISTORY_MELINA_FADE_NPC_2934, 10)
                }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.MAKINGHISTORY_MELINA_2935)
}
