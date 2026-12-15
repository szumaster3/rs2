package content.region.fremennik.miscellania.dialogue

import content.region.fremennik.miscellania.plugin.MiscellaniaPlugin
import core.api.openNpcShop
import core.game.dialogue.DialogueFile
import core.game.dialogue.FaceAnim
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * @author qmqz
 */
class FinnDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npc(FaceAnim.FRIENDLY, "Can I help you, ${MiscellaniaPlugin.title(player!!)}?").also { stage++ }
            1 -> options("Yes please. What are you selling?", "No thanks.", "What's it like living down here?").also { stage++ }
            2 -> when (buttonID) {
                1 -> player(FaceAnim.ASKING, "Yes please. What are you selling?").also { stage++ }
                2 -> player(FaceAnim.NEUTRAL, "No thanks.").also { stage = END_DIALOGUE }
                3 -> player(FaceAnim.ASKING, "What's it like living down here?").also { stage = 4 }
            }
            3 -> {
                end()
                openNpcShop(player!!, NPCs.FINN_3922)
            }
            4 -> npc(FaceAnim.HALF_WORRIED, "A lot drier in the winter than it is above ground.").also { stage = END_DIALOGUE }
        }
    }
}