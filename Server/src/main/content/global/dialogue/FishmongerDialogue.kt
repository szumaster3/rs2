package content.global.dialogue

import content.data.Quests

import content.global.skill.thieving.ThievingDefinition
import content.region.fremennik.rellekka.quest.viking.FremennikTrials
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.FaceAnim
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Fishmongers dialogue.
 * @author qmqz (original FishmongerMiscDialogue)
 */
@Initializable
class FishmongerDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        val canTrade = ThievingDefinition.Stall.handleStallCooldown(
            player = player,
            stallName = "FISH_STALL",
            shopNpc = npc,
            guardNpcIds = listOf(NPCs.VIKING_GUARD_1317, NPCs.WARRIOR_1318)
        )

        when (stage) {
            0 -> when (npc.id) {
                NPCs.MISC_FISH_MONGER_1393 -> {
                    if (player.getSavedData().globalData.getStallSteal("FISH_STALL")  > System.currentTimeMillis()) {
                        npc.sendChat("Get away from me!")
                        npc.sendChat("Guards, guards!", 2)
                        return true
                    }
                    val dialogue = if (!hasRequirement(player, Quests.THRONE_OF_MISCELLANIA.questName, false)) {
                        "Greetings, Sir. Get your fresh fish here!"
                    } else {
                        "Greetings, Your Highness. Have some fresh fish!"
                    }
                    npcl(FaceAnim.FRIENDLY, dialogue)
                    stage = 1
                }
                NPCs.VIKING_FISH_MONGER_1315 -> {
                    if (!isQuestComplete(player, Quests.THE_FREMENNIK_TRIALS.questName)) {
                        npc(FaceAnim.ANNOYED, "I don't sell to outerlanders.").also { stage = END_DIALOGUE }
                    } else {
                        if (!canTrade) return false
                        npcl(FaceAnim.HALF_ASKING, "Hello there, ${FremennikTrials.getFremennikName(player)}. Looking for fresh fish?")
                        stage = 3
                    }
                }
                NPCs.ETC_FISH_MONGER_1369 -> {
                    npcl(FaceAnim.FRIENDLY, "Welcome, ${FremennikTrials.getFremennikName(player)}. My fish is fresher than any in Miscellania.")
                    stage = 4
                }

            }

            1 -> {
                npcl(FaceAnim.HAPPY, "I've heard that the Etceterian fish is stored in a cow shed.")
                stage = 2
            }

            2 -> { end(); openNpcShop(player, NPCs.MISC_FISH_MONGER_1393) }
            3 -> { end(); openNpcShop(player, NPCs.VIKING_FISH_MONGER_1315) }
            4 -> { end(); openNpcShop(player, NPCs.ETC_FISH_MONGER_1369) }
        }

        return true
    }

    override fun getIds() = intArrayOf(
        NPCs.ETC_FISH_MONGER_1369,
        NPCs.MISC_FISH_MONGER_1393,
        NPCs.VIKING_FISH_MONGER_1315
    )
}