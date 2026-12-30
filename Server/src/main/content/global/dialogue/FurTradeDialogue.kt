package content.global.dialogue

import content.global.skill.thieving.Stall
import content.data.Quests

import content.region.fremennik.rellekka.quest.fremennik_trials.FremennikTrials
import core.api.isQuestComplete
import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Fur trader dialogue.
 * @author qmqz (original FurTraderDialogue)
 */
@Initializable
class FurTradeDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        val canTrade = Stall.handleStallCooldown(
            player = player,
            stallName = "FUR_STALL",
            shopNpc = npc,
            guardNpcIds = listOf(NPCs.VIKING_GUARD_1317, NPCs.WARRIOR_1318)
        )

        when(npc.id) {
            NPCs.VIKING_FUR_MONGER_1316 -> if (!isQuestComplete(player, Quests.THE_FREMENNIK_TRIALS.questName)) {
                npc(Chathead.ANNOYED, "I don't sell to outerlanders.").also { stage = END_DIALOGUE }
            } else {
                if (!canTrade) return false
                npcl(Chathead.FRIENDLY, "Welcome back, ${FremennikTrials.getFremennikName(player)}. Have you seen the furs I have today?").also { stage = 2 }
            }
            else -> npc(Chathead.HALF_GUILTY, "Would you like to trade in fur?")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("Yes.", "No.").also { stage++ }
            1 -> when (buttonId) {
                1 -> {
                    end()
                    openNpcShop(player, NPCs.FUR_MERCHANT_573)
                }
                2 -> player(Chathead.HALF_GUILTY, "No, thanks.").also { stage = END_DIALOGUE }
            }
            2 -> {
                end()
                openNpcShop(player, NPCs.VIKING_FUR_MONGER_1316)
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = FurTradeDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.FUR_MERCHANT_573, NPCs.VIKING_FUR_MONGER_1316)
}
