package content.region.tirannwn.isafdar.lletya.dialogue

import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Oronwen dialogue.
 * @author qmqz
 */
@Initializable
class OronwenDialogue: DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npc(Chathead.HALF_ASKING, "Hello, can I help?").also { stage++ }
            1 -> options("Yes please. What are you selling?", "No thanks.").also { stage++ }
            2 -> when (buttonID) {
                1 -> player(Chathead.HALF_ASKING, "Yes please. What are you selling?").also { stage++ }
                2 -> player(Chathead.FRIENDLY, "No thanks.").also { stage = END_DIALOGUE }
            }
            3 -> {
                end()
                openNpcShop(player!!, NPCs.ORONWEN_2353)
            }
        }
    }
}