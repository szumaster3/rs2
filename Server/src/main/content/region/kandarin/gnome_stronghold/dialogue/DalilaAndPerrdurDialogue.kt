package content.region.kandarin.gnome_stronghold.dialogue

import core.api.sendNPCDialogue
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * Represents the Dalila And Perrdur dialogue.
 */
@Initializable
class DalilaAndPerrdurDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npcl(Chathead.OLD_NORMAL, "Ooh, lovely view, dear.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> sendNPCDialogue(player, NPCs.PERRDUR_4587, "Yes dear.", Chathead.OLD_NORMAL).also { stage++ }
            1 -> npcl(Chathead.OLD_NORMAL, "I hope the food's better here than it was last time.").also { stage++ }
            2 -> sendNPCDialogue(player, NPCs.PERRDUR_4587, "I'm sure it will be, dear.", Chathead.OLD_NORMAL).also { stage++ }
            3 -> playerl(Chathead.HALF_ASKING, "Sorry to disturb you, but what are you two doing here?").also { stage++ }
            4 -> npcl(Chathead.OLD_NORMAL, "Perrdur and I are having a nice romantic dinner, aren't we dear?").also { stage++ }
            5 -> sendNPCDialogue(player, NPCs.PERRDUR_4587, "Yes dear.", Chathead.OLD_NORMAL).also { stage++ }
            6 -> npcl(Chathead.OLD_NORMAL, "We are celebrating the anniversary of our marriage, aren't we dear?").also { stage++ }
            7 -> sendNPCDialogue(player, NPCs.PERRDUR_4587, "Yes dear.", Chathead.OLD_NORMAL).also { stage++ }
            8 -> npcl(Chathead.OLD_NORMAL, "And we are having a very enjoyable time, aren't we dear?").also { stage++ }
            9 -> sendNPCDialogue(player, NPCs.PERRDUR_4587, "Yes dear.", Chathead.OLD_NORMAL).also { stage++ }
            10 -> playerl(Chathead.FRIENDLY, "Clearly. I'll let you two lovebirds carry on, then.").also { stage++ }
            11 -> end()
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = DalilaAndPerrdurDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.DALILA_4588, NPCs.PERRDUR_4587)
}