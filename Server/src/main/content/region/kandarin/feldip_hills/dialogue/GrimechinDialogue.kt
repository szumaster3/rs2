package content.region.kandarin.feldip_hills.dialogue

import core.api.sendNPCDialogue
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Grimechin dialogue.
 */
class GrimechinDialogue : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            START_DIALOGUE -> playerl(Chathead.HALF_ASKING, "So, how do you like what's, um, being done to your head?").also { stage++ }
            1 -> sendNPCDialogue(player!!, NPCs.AFR_OGRESS_KRINGK_DUMMY_ON_7063, "Quit talking to goblin, Player. If she moves her head, she mess up work.", Chathead.CHILD_NEUTRAL).also { stage++ }
            2 -> playerl(Chathead.FRIENDLY, "Oh, sorry! I would never dream of interfering in the creative process.").also { stage = END_DIALOGUE }
        }
    }
}
