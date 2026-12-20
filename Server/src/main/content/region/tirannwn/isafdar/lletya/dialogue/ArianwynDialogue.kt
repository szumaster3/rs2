package content.region.tirannwn.isafdar.lletya.dialogue

import core.api.sendDialogue
import core.game.dialogue.DialogueFile
import core.tools.END_DIALOGUE

/**
 * Represents the Arianwyn dialogue.
 */
class ArianwynDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> sendDialogue(player!!, "He doesn't seem interested in talking to you.").also { stage = END_DIALOGUE }
        }
    }
}