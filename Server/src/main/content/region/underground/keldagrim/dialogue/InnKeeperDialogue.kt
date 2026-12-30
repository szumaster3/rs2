package content.region.underground.keldagrim.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Innkeeper (Keldagrim) dialogue.
 * @author qmqz
 */
@Initializable
class InnKeeperDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        player(Chathead.HALF_GUILTY, "Hello.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.CHILD_NEUTRAL, "Welcome to the King's Axe inn!", "What can I help you with?").also { stage++ }
            1 -> player(Chathead.ASKING, "Can I have some beer please?").also { stage++ }
            2 -> npc(Chathead.CHILD_NORMAL, "Go to the bar downstairs.", "I only deal with residents.").also { stage++ }
            3 -> player(Chathead.THINKING, "Residents? People live here?").also { stage++ }
            4 -> npc(Chathead.CHILD_LOUDLY_LAUGHING, "No, just guests that stay the night.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = InnKeeperDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.DWARF_CITY_INN_KEEPER_RICH_2177)
}
