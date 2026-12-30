package content.region.kharidian_desert.al_kharid.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.tools.END_DIALOGUE

/**
 * Represents the Jaraah dialogue.
 * @author bushtail
 */
class JaraahDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player(Chathead.FRIENDLY, "Hi!").also { stage++ }
            1 -> npcl(Chathead.ANNOYED, "What? Can't you see I'm busy?!").also { stage++ }
            2 -> showTopics(
                Topic("Can you heal me?", 101),
                Topic("You must see some gruesome things?", 201),
                Topic("Why do they call you 'The Butcher'?", 301),
            )
            101 -> {
                val patient = player ?: return
                if (patient.skills.lifepoints < patient.skills.maximumLifepoints) {
                    npcl(Chathead.FRIENDLY, "Okay, this will hurt you more than it will me.")
                    stage++
                } else {
                    npcl(Chathead.FRIENDLY, "You look healthy to me!")
                    stage = END_DIALOGUE
                }
            }
            102 -> {
                val patient = player ?: return
                if (patient.skills.lifepoints < patient.skills.maximumLifepoints) {
                    patient.skills.heal(21)
                    npcl(Chathead.FRIENDLY, "There you go!")
                } else {
                    npcl(Chathead.FRIENDLY, "You look healthy to me!")
                }
                stage = END_DIALOGUE
            }
            201 -> npcl(Chathead.FRIENDLY, "It's a gruesome business and with the tools they give me it gets mroe gruesome before it gets better!").also { stage = END_DIALOGUE }
            301 -> npcl(Chathead.HALF_THINKING, "'The Butcher'?").also { stage++ }
            302 -> npcl(Chathead.LAUGH, "Ha!").also { stage++ }
            303 -> npcl(Chathead.HALF_ASKING, "Would you like me to demonstrate?").also { stage++ }
            304 -> player(Chathead.AFRAID, "Er...I'll give it a miss, thanks.").also { stage = END_DIALOGUE }
        }
    }
}
