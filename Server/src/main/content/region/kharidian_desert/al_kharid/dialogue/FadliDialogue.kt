package content.region.kharidian_desert.al_kharid.dialogue

import core.api.openBankAccount
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.tools.END_DIALOGUE

/**
 * Represents the Fadli dialogue.
 * @author bushtail
 */
class FadliDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player(Chathead.FRIENDLY, "Hi!").also { stage++ }
            1 -> npcl(Chathead.ASKING, "What?").also { stage++ }
            2 -> showTopics(
                Topic("What do you do?", 101),
                Topic("What is this place?", 201),
                Topic(Chathead.FRIENDLY, "I'd like to store some items, please.", 301),
                Topic("Do you watch any matches?", 401),
            )
            101 -> npcl(Chathead.FRIENDLY, "You can store your stuff here if you want. You can dump anything you don't want to carry whilst your fighting duels and then pick it up again on the way out.").also { stage++ }
            102 -> npcl(Chathead.SAD, "To be honest I'm wasted here.").also { stage++ }
            103 -> npcl(Chathead.EVIL_LAUGH, "I should be winning duels in an arena! I'm the best warrior in Al-Kharid!").also { stage++ }
            104 -> player(Chathead.HALF_WORRIED, "Easy, tiger!").also { stage = END_DIALOGUE }
            201 -> npcl(Chathead.LAUGH, "Isn't it obvious?").also { stage++ }
            202 -> npcl(Chathead.ANNOYED, "This is the Duel Arena...duh!").also { stage = END_DIALOGUE }
            301 -> npcl(Chathead.FRIENDLY, "Sure.").also { stage++ }
            302 -> {
                end()
                openBankAccount(player!!)
                stage = END_DIALOGUE
            }
            401 -> npcl(Chathead.LAUGH, "Most aren't any good so I throw rotten fruit at them!").also { stage = END_DIALOGUE }
        }
    }
}
