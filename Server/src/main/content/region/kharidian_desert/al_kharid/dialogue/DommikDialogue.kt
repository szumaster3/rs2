package content.region.kharidian_desert.al_kharid.dialogue

import core.api.openNpcShop
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Dommik dialogue.
 * @author 'Vexia
 */
class DommikDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npcl(Chathead.HAPPY, "Would you like to buy some Crafting equipment?").also { stage++ }
            1 -> showTopics(
                Topic("Let's see what you've got, then.",2),
                Topic("No, thanks, I've got all the Crafting equipment I need.", 3),
            )
            2 -> {
                end()
                openNpcShop(player!!, NPCs.DOMMIK_545)
            }
            3 -> npcl(Chathead.FRIENDLY, "Okay. Fare well on your travels.").also { stage = END_DIALOGUE }
        }
    }
}
