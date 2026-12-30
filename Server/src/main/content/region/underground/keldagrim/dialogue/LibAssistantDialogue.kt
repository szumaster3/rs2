package content.region.underground.keldagrim.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Librarian assistant (Keldagrim) dialogue.
 */
@Initializable
class LibAssistantDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when ((0..3).random()) {
            0 -> when (stage) {
                0 -> npc(Chathead.OLD_NORMAL, "Ssshhhh...").also { stage = END_DIALOGUE }
            }
            1 -> when (stage) {
                0 -> npcl(Chathead.OLD_NORMAL, "What can I help you with?").also { stage++ }
                1 -> playerl(Chathead.HALF_ASKING, "Help? What kind of help do you mean?").also { stage++ }
                2 -> npcl(Chathead.OLD_NORMAL, "Looking for a book? A manuscript? Knowledge?").also { stage++ }
                3 -> playerl(Chathead.FRIENDLY, "Oh, nothing in specific really.").also { stage++ }
                4 -> npcl(Chathead.OLD_NORMAL, "I'll leave you to your browsing, then.").also { stage = END_DIALOGUE }
            }

            2 -> when (stage) {
                0 -> npcl(Chathead.OLD_NORMAL, "There is a lot of knowledge stored in this library, you know.").also { stage++ }
                1 -> playerl(Chathead.FRIENDLY, "Oh, I'm sure.").also { stage = END_DIALOGUE }
            }

            3 -> when (stage) {
                0 -> npcl(Chathead.OLD_NORMAL, "And where do you come from, traveller?").also { stage++ }
                1 -> playerl(Chathead.FRIENDLY, "From... out of town.").also { stage++ }
                2 -> npcl(Chathead.OLD_NORMAL, "That I could've guessed.").also { stage++ }
                3 -> playerl(Chathead.FRIENDLY, "We've been having more human visitors in the city recently, there is another one over there. Perhaps you'll want to talk to her.").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = LibAssistantDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.DWARF_CITY_LIBRARY_ASSISTANT_2166)
}
