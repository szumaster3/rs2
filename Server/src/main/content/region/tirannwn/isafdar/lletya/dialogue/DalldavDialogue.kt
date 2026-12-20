package content.region.tirannwn.isafdar.lletya.dialogue

import core.api.openNpcShop
import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Dalldav dialogue.
 * @author qmqz (original DalldavDialogue)
 */
class DalldavDialogue: DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npc(Chathead.HALF_ASKING, "Can I help you at all?").also { stage++ }
            1 -> options("Yes please. What are you selling?", "Why do you sell this stuff?", "No thanks.").also { stage++ }
            2 -> when (buttonID) {
                1 -> player(Chathead.HALF_ASKING, "Yes please. What are you selling?").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "Why do you sell this stuff? The Crystal Bow is so much better.").also { stage = 4 }
                3 -> player(Chathead.FRIENDLY, "No thanks.").also { stage = END_DIALOGUE }
            }
            3 -> {
                end()
                openNpcShop(player!!, NPCs.DALLDAV_2356)
            }
            4 -> npcl(Chathead.FRIENDLY, "We keep all these old toys to train our children with, but if people will part with coins for them, then they are theirs!").also { stage = END_DIALOGUE }
        }
    }
}
