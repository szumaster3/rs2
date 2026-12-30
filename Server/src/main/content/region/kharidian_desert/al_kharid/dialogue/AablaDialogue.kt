package content.region.kharidian_desert.al_kharid.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.tools.END_DIALOGUE

/**
 * Represents the Aabla dialogue.
 * @author bushtail
 */
class AablaDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> playerl(Chathead.FRIENDLY, "Hi!").also { stage++ }
            1 -> showTopics(
                Topic("Can you heal me?", AlKharidHealDialogue(true)),
                Topic("Do you see a lot of injured fighters?", 101),
                Topic("Do you come here often?", 201),
            )
            101 -> npcl(Chathead.FRIENDLY, "I work here, so yes!").also { stage = END_DIALOGUE }
            201 -> npcl(Chathead.HALF_THINKING, "Yes I do. Thankfully we can cope with almost anything. Jaraah really is a wonderful surgeon, his methods are a little unorthodox but he gets the job done.").also { stage++ }
            202 -> npcl(Chathead.HALF_GUILTY, "I shouldn't tell you this but his nickname is 'The Butcher'.").also { stage++ }
            203 -> playerl(Chathead.HALF_WORRIED, "That's reassuring.").also { stage = END_DIALOGUE }
        }
    }
}
