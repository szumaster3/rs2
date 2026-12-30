package content.region.kandarin.feldip_hills.mobilising_armies_camp.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE

class JuniorCadetBofflDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when(stage) {
            0 -> playerl(Chathead.HALF_ASKING, "Hello. What do you do here?").also { stage++ }
            1 -> npcl(Chathead.OLD_NEUTRAL, "Me? I'm the best junior cadet you'll ever find! Cream of the crop!").also { stage++ }
            2 -> playerl(Chathead.NEUTRAL, "Prove it.").also { stage++ }
            3 -> npcl(Chathead.OLD_NEUTRAL, "I don't need to. It's as sure as eggs.").also { stage++ }
            4 -> playerl(Chathead.ASKING, "Arrogant much?").also { stage++ }
            5 -> npcl(Chathead.OLD_NEUTRAL, "Annoying much?").also { stage++ }
            6 -> playerl(Chathead.ASKING, "Time-wasting much?").also { stage++ }
            7 -> npcl(Chathead.OLD_NEUTRAL, "Duh! Much?").also { stage++ }
            8 -> playerl(Chathead.THINKING, "What?").also { stage = END_DIALOGUE }
        }
    }
}