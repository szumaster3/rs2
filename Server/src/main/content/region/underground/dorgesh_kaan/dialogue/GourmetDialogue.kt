package content.region.underground.dorgesh_kaan.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Gourmet dialogue.
 */
@Initializable
class GourmetDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            START_DIALOGUE -> npcl(Chathead.OLD_NORMAL, "Ooh, a surface-dweller! Have you got any exotic surface foods to sell?").also { stage++ }
            1 -> options("Not at the moment.", "Yes!", "What kind of foods do you like?").also { stage++ }
            2 -> when (buttonId) {
                1 -> playerl(Chathead.NEUTRAL, "Not at the moment.").also { stage++ }
                2 -> playerl(Chathead.HAPPY, "Yes!").also { stage = 4 }
                3 -> playerl(Chathead.ASKING, "What kind of foods do you like?").also { stage = 5 }
            }
            3 -> npcl(Chathead.OLD_NORMAL, "A pity. Dorgeshuun food seems so dull now I've tasted surface food.").also { stage = END_DIALOGUE }
            4 -> npcl(Chathead.OLD_NORMAL, "Splendid! Show me what you've got!").also { stage = END_DIALOGUE }
            5 -> npcl(Chathead.OLD_NORMAL, "All kinds! I don't want to keep eating the same food, even if I like it. I want to try new tastes!").also { stage++ }
            6 -> npcl(Chathead.OLD_NORMAL, "Why not try something on me and see if I like it?").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray =
        intArrayOf(NPCs.DORGESH_GOURMET_MALE1_5788, NPCs.DORGESH_GOURMET_MALE2_5789, NPCs.DORGESH_GOURMET_FEMALE1_5790, NPCs.DORGESH_GOURMET_FEMALE2_5791)
}
