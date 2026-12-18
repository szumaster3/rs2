package content.region.asgarnia.falador.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE

/**
 * Represents the Drunken Man dialogue.
 * @author qmqz (original DrunkenManDialogue)
 */
class FaladorDrunkenManDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player(Chathead.FRIENDLY, "Hello.").also { stage++ }
            1 -> npc(Chathead.DRUNK, "... whassup?").also { stage++ }
            2 -> player(Chathead.ASKING, "Are you alright?").also { stage++ }
            3 -> npc(Chathead.DRUNK, "... see... two of you... why there two of you?").also { stage++ }
            4 -> player(Chathead.FRIENDLY, "There's only one of me, friend.").also { stage++ }
            5 -> npc(Chathead.DRUNK, "... no, two of you... you can't count...", "... maybe you drunk too much...").also { stage++ }
            6 -> player(Chathead.HALF_THINKING, "Whatever you say, friend.").also { stage++ }
            7 -> npc(Chathead.DRUNK, "... giant hairy cabbages...").also { stage = END_DIALOGUE }
        }
    }
}
