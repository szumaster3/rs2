package content.region.asgarnia.burthorpe.dialogue

import core.api.openNpcShop
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Tostig dialogue.
 * @author 'Vexia
 */
class TostigDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> playerl(Chathead.HALF_ASKING, "Hi, what ales are you serving?").also { stage++ }
            1 -> npcl(Chathead.FRIENDLY, "Well ${if (player!!.isMale) "mister" else "miss"}, our speciality is Asgarnian Ale, we also serve Wizard's Mind Bomb and Dwarven Stout.").also { stage++ }
            2 -> npcl(Chathead.HALF_ASKING, "Would you like to buy a drink?").also { stage++ }
            3 -> showTopics(
                Topic(Chathead.FRIENDLY, "Yes, please.", 10),
                Topic(Chathead.FRIENDLY, "No, thanks.", 20)
            )
            10 -> {
                end()
                openNpcShop(player!!, NPCs.TOSTIG_1079)
            }
            20 -> npcl(Chathead.HALF_ASKING, "Ah well... so um... does the grey squirrel sing in the grove?").also { stage++ }
            21 -> showTopics(
                Topic(Chathead.HALF_ASKING, "Huh?", 30),
                Topic(Chathead.FRIENDLY, "Yes, and the black cat dances in the sink.", 40),
                Topic(Chathead.FRIENDLY, "No, squirrels can't sing.", 50),
            )
            30 -> npcl(Chathead.STRUGGLE, "Er... nevermind.").also { stage = END_DIALOGUE }
            40 -> npcl(Chathead.FRIENDLY, "Ah you'll be wanting the trapdoor behind the bar.").also { stage = END_DIALOGUE }
            50 -> npcl(Chathead.FRIENDLY, "No... of course they can't...").also { stage = END_DIALOGUE }
        }
    }
}
