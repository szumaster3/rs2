package content.region.tirannwn.tyras_camp.dialogue

import content.data.Quests
import core.api.hasRequirement
import core.api.openNpcShop
import core.api.sendMessage
import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Quarter master dialogue.
 * @author Vexia
 */
class QuarterMasterDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npcl(Chathead.FRIENDLY, "Good day ${if (player!!.isMale) "Sir" else "Miss"}. I'm the quartermaster for King Tyras's camp. We have a little we could trade here. We have a new stock of dragon halberds.").also { stage++ }
            1 -> npc(Chathead.HALF_ASKING,"Would you like a look at what we have now?").also { stage++ }
            2 -> options("Yes please.", "No thanks.").also { stage++ }
            3 -> when (buttonID) {
                1 -> {
                    end()
                    if (hasRequirement(player!!, Quests.REGICIDE.questName, false)) {
                        openNpcShop(player!!, NPCs.QUARTERMASTER_1208)
                    } else {
                        sendMessage(player!!, "You need to have completed Regicide Quest to access this shop.")
                    }
                }
                2 -> playerl(Chathead.FRIENDLY, "No thanks.").also { stage = END_DIALOGUE }
            }
        }
    }
}