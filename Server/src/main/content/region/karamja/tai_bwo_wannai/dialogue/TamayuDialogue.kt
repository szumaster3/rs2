package content.region.karamja.tai_bwo_wannai.dialogue

import content.data.Quests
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
 * Represents the Tamayu dialogue.
 */
@Initializable
class TamayuDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (npc.id != NPCs.TAMAYU_1168 && (npc.id != 2488 || !isQuestComplete(player, Quests.TAI_BWO_WANNAI_TRIO.questName))) {
            npc(Chathead.ANNOYED, randomConversation.random()).also { stage = END_DIALOGUE }
        } else {
            player("Hello, Tamayu, first son of Timfraku.")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.HALF_ASKING, "Stranger, why you have returned?").also { stage++ }
            1 -> player("I'm just passing through.").also { stage++ }
            2 -> npcl(Chathead.HALF_GUILTY, "Using your new karambwan poison I have been creating spears. Would you like to buy some?").also { stage++ }
            3 -> options("Yes.", "No.").also { stage++ }
            4 -> when (buttonId) {
                1 -> end().also { openNpcShop(player, NPCs.TAMAYU_1168) }
                2 -> npc(Chathead.FRIENDLY, "As you wish, stranger.").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(2487, 2488, NPCs.TBWT_TAMAYU_1167, NPCs.TAMAYU_1168, NPCs.TBWT_TAMAYU_HUNTER_1169, NPCs.TBWT_TAMAYU_FINAL_HUNTER_1170)

    companion object {
        private val randomConversation = arrayOf("Get out of my way! Argh! I'm hunting!", "Move, lest I slay not the beast but you!", "Die! Die!!")
    }
}
