package content.region.wilderness.plugin.chaos_tunnel

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE

/**
 * Represents the Silas Dahcsnu dialogue.
 * @author Vexia
 */
class SilasDahcsnuDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player("Hello there.").also { stage++ }
            1 -> npc(Chathead.ANNOYED,"Can't you see that I'm busy here?").also { stage++ }
            2 -> player(Chathead.HALF_GUILTY, "Oh, Sorry, you don't look very busy.").also { stage++ }
            3 -> npc(Chathead.ASKING, "Don't look busy? I've got a lot of important work to do", "here.").also { stage++ }
            4 -> player(Chathead.HALF_ASKING, "Really? What do you do?").also { stage++ }
            5 -> npc(Chathead.ASKING,"That doesn't concern you. What are you doing", "here anyway?").also { stage++ }
            6 -> player(Chathead.FRIENDLY,"None of your business!").also { stage = END_DIALOGUE }
        }
    }
}
