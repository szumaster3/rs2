package content.region.asgarnia.falador.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE

/**
 * Represents the Falador Women Park dialogue.
 * @author 'Vexia (original FaladorWomenParkDialogue)
 */
class FaladorParkWomanDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player(Chathead.HAPPY, "Hello.").also { stage++ }
            1 -> npc(Chathead.HAPPY, "Greetings! Have you come to gaze in rapture at the", "natural beauty of Falador's parkland?").also { stage++ }
            2 -> player(Chathead.STRUGGLE, "Um, yes, very nice. Lots of.... trees and stuff.").also { stage++ }
            3 -> npc(Chathead.HAPPY, "Trees! I do so love trees! And flowers! And squirrels.").also { stage++ }
            4 -> player(Chathead.THINKING, "Sorry, I have a strange urge to be somewhere else.").also { stage++ }
            5 -> npcl(Chathead.HAPPY, "Come back to me soon and we can talk again about trees!").also { stage++ }
            6 -> player(Chathead.NEUTRAL, "...").also { stage = END_DIALOGUE }
        }
    }
}
