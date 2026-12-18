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
class RunaDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npc(Chathead.FRIENDLY, "Would you like to try some fine Miscellanian ale,", "${MiscellaniaPlugin.title(player!!)}?").also { stage++ }
            1 -> npc(Chathead.ASKING, "Well I say Miscellanian, but it's actually brewed", "on the mainland.").also { stage++ }
            2 -> npc(Chathead.FRIENDLY, "Would you like to try some anyway?").also { stage++ }
            3 -> options("Yes, please.", "No, thank you.", "What's it like living down here?").also { stage++ }
            4 -> when (buttonID) {
                1 -> player(Chathead.ASKING, "Yes please.").also { stage++ }
                2 -> player(Chathead.NEUTRAL, "No thank you.").also { stage = END_DIALOGUE }
                3 -> player(Chathead.ASKING, "What's it like living down here?").also { stage = 6 }
            }
            5 -> {
                end()
                openNpcShop(player!!, NPCs.RUNA_3920)
            }
            6 -> npc(Chathead.HALF_WORRIED, "Business is booming!").also { stage++ }
            7 -> npc(Chathead.HALF_WORRIED, "Now, if only I hadn't taken a loss to the beer I sold", "to those teenagers.").also { stage = END_DIALOGUE }
        }
    }
}