package content.region.asgarnia.burthorpe.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE

/**
 * Represents the Bernald dialogue.
 */
class BernaldDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            START_DIALOGUE -> npcl(Chathead.WORRIED, "Do you know anything about grapevine diseases?").also { stage++ }
            1 -> playerl(Chathead.FRIENDLY, "No, I'm afraid I don't.").also { stage++ }
            2 -> npcl(Chathead.GUILTY, "Oh, that's a shame. I hope I find someone soon, otherwise I could lose all of this year's crop.").also { stage = END_DIALOGUE }
        }
    }
}