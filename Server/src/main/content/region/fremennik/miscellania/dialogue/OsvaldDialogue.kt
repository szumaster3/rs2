package content.region.fremennik.miscellania.dialogue

import content.region.fremennik.miscellania.plugin.MiscellaniaPlugin
import core.api.openNpcShop
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * @author qmqz
 */
class OsvaldDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npc(Chathead.FRIENDLY, "Welcome to the Miscellania food store.", "We've only opened recently.").also { stage++ }
            1 -> npc(Chathead.NEUTRAL, "Would you like to buy anything,", "${MiscellaniaPlugin.title(player!!)}?").also { stage++ }
            2 -> options("Could you show me what you have for sale?", "No thank you, I don't need food just now.", "What's it like living down here?").also { stage++ }
            3 -> when (buttonID) {
                1 -> player(Chathead.ASKING, "Could you show me what you have for sale?").also { stage++ }
                2 -> player(Chathead.NEUTRAL, "No thank you, I don't need food just now.").also { stage = END_DIALOGUE }
                3 -> player(Chathead.ASKING, "What's it like living down here?").also { stage = 5 }
            }
            4 -> {
                end()
                openNpcShop(player!!, NPCs.OSVALD_3923)
            }
            5 -> npc(Chathead.FRIENDLY, "The town's thriving.", "I'm sure it'll soon be as busy as Rellekka!").also { stage = END_DIALOGUE }
        }
    }
}