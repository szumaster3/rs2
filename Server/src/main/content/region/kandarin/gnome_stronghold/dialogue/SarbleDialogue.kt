package content.region.kandarin.gnome_stronghold.dialogue

import core.api.sendDialogue
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Sarble dialogue.
 */
@Initializable
class SarbleDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        sendDialogue(player, "This gnome lady appears to be singing ... to her toads.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npcl(Chathead.OLD_NORMAL, "La la la, toadies in their holeys... Oh hello, I didn't notice you.").also { stage++ }
            1 -> playerl(Chathead.FRIENDLY, "Hello, What do you do here?").also { stage++ }
            2 -> npcl(Chathead.OLD_NORMAL, "I look after the toads and worms. They are very useful in gnome cooking, don't you know.").also { stage++ }
            3 -> playerl(Chathead.NEUTRAL, "Does singing to the toads help them grow?").also { stage++ }
            4 -> npcl(Chathead.OLD_NORMAL, "Don't be silly, I just sing to pass the time while looking after them!").also { stage++ }
            5 -> playerl(Chathead.FRIENDLY, "Of course...").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = SarbleDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.SARBLE_4599)
}