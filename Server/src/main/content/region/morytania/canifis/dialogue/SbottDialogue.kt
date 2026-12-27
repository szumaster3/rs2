package content.region.morytania.canifis.dialogue

import content.global.skill.crafting.TanningCraftingPlugin
import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.tools.END_DIALOGUE

/**
 * Represents the Sbott dialogue.
 */
class SbottDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npcl(Chathead.HAPPY, "Hello stranger. Would you like to me to tan any hides for you?").also { stage++ }
            1 -> npc(Chathead.HAPPY, "Soft leather - 1 gp per hide", "Hard leather - 3 gp per hide", "Snakeskins - 20 gp per hide", "Dragon leather - 20 gp per hide.").also { stage++ }
            2 -> {
                if (TanningCraftingPlugin.hasTannableHide(player!!)) {
                    npcl(Chathead.FRIENDLY, "I see you have brought me some hides. Would you like me to tan them for you?").also { stage = 10 }
                } else {
                    playerl(Chathead.HALF_GUILTY, "No thanks, I haven't any hides.").also { stage = END_DIALOGUE }
                }
            }

            10 -> options("Yes please.", "No thanks.").also { stage++ }
            11 -> when (buttonID) {
                1 -> playerl(Chathead.HAPPY, "Yes please.").also { stage++ }
                2 -> playerl(Chathead.NEUTRAL, "No thanks.").also { stage = 13 }
            }

            12 -> end().also { TanningCraftingPlugin.openTanningInterface(player!!) }
            13 -> npcl(Chathead.FRIENDLY, "Very well, @g[sir,madam], as you wish.").also { stage = END_DIALOGUE }
        }
    }
}
