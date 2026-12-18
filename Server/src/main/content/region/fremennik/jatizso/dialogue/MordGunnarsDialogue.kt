package content.region.fremennik.jatizso.dialogue

import content.data.Quests
import content.region.fremennik.rellekka.plugin.FremennikBoat
import content.region.fremennik.rellekka.plugin.Travel
import core.api.requireQuest
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Mord Gunnars dialogue.
 */
@Initializable
class MordGunnarsDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (npc.id == NPCs.MORD_GUNNARS_5481) {
            npcl(Chathead.FRIENDLY, "Would you like to sail to Jatizso?")
        } else {
            npcl(Chathead.FRIENDLY, "Would you like to sail back to Rellekka?")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("Yes, please.", "No, thanks.").also { stage++ }
            1 -> when (buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "Yes, please!").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "No, thank you.").also { stage = END_DIALOGUE }
            }

            2 -> {
                val toJatizso = npc.id == NPCs.MORD_GUNNARS_5481
                end()
                if (toJatizso && !requireQuest(player, Quests.THE_FREMENNIK_TRIALS.questName, "")) return true
                FremennikBoat.sail(player, if (toJatizso) Travel.RELLEKKA_TO_JATIZSO else Travel.JATIZSO_TO_RELLEKKA)
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = MordGunnarsDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.MORD_GUNNARS_5482, NPCs.MORD_GUNNARS_5481)
}
