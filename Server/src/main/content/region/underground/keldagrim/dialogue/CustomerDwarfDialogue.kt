package content.region.underground.keldagrim.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Customer Dwarf (Keldagrim) dialogue.
 */
@Initializable
class CustomerDwarfDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        playerl(Chathead.FRIENDLY, "Hello, can you help me?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npcl(Chathead.OLD_NORMAL, "Ssshhh, don't talk...").also { stage++ }
            1 -> playerl(Chathead.FRIENDLY, "But I just want to ask you something.").also { stage++ }
            2 -> npcl(Chathead.OLD_NORMAL, "Sssshhhh! Can't you read the sign?").also { stage++ }
            3 -> playerl(Chathead.FRIENDLY, "What sign??").also { stage++ }
            4 -> npcl(Chathead.OLD_NORMAL, "Don't be a cheeky human!").also { stage++ }
            5 -> playerl(Chathead.FRIENDLY, "Ssshhhh.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = CustomerDwarfDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.DWARF_CITY_LIBRARY_CUSTOMER_2167)
}
