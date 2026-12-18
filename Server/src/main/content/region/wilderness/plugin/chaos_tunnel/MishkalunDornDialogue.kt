package content.region.wilderness.plugin.chaos_tunnel

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE

/**
 * Represents the Mishkalun Dorn dialogue.
 * @author Vexia
 */
class MishkalunDornDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0  -> npc(Chathead.NEUTRAL, "You are excused. And you are welcome.").also { stage++ }
            1  -> player(Chathead.STRUGGLE, "Excuse me...er..thanks.").also { stage++ }
            2  -> npc(Chathead.NEUTRAL, "We are the Order of the Dagon'hai.").also { stage++ }
            3  -> player(Chathead.HALF_ASKING, "Who are you?").also { stage++ }
            4  -> npc(Chathead.NEUTRAL, "Through my magic, I can see a short way into", "the future.").also { stage++ }
            5  -> player(Chathead.HALF_ASKING, "How do you seem to know what i'm going to", "say? ...Er...oh.").also { stage++ }
            6  -> npc(Chathead.NEUTRAL, "These are the Tunnels of Chaos.").also { stage++ }
            7  -> player(Chathead.HALF_THINKING, "What is...uh..aha! I'm not going to ask that. So you got it", "wrong!").also { stage++ }
            8  -> npc(Chathead.NEUTRAL, "Indeed. You are very clever.").also { stage++ }
            9  -> player(Chathead.HAPPY, "So I won!").also { stage++ }
            10 -> npc(Chathead.NEUTRAL, "Yes.").also { stage = END_DIALOGUE }
        }
    }
}
