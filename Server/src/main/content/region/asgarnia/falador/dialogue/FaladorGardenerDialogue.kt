package content.region.asgarnia.falador.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE

/**
 * Represents the Falador Gardener dialogue.
 * @author 'Vexia
 */
class FaladorGardenerDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player(Chathead.HAPPY, "Hello.").also { stage++ }
            1 -> npc(Chathead.HALF_GUILTY, "Oi'm busy. If tha' wants owt, tha' can go find Wyson.", "He's ta boss 'round here. And,", "KEEP YE' TRAMPIN' FEET OFF MA'FLOWERS!").also { stage++ }
            2 -> player(Chathead.HALF_GUILTY, "Right...").also { stage = END_DIALOGUE }
        }
    }
}
