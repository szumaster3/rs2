package content.region.kandarin.tree_gnome_village.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Local gnomes dialogue.
 */
@Initializable
class LocalGnomesDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        playerl(Chathead.FRIENDLY, "Hello little man.")
        return true
    }

    override fun handle(componentID: Int, buttonID: Int): Boolean {
        when (stage) {
            0 -> npcl(Chathead.OLD_NORMAL, "Little man stronger than big man. Hee hee, lardi dee, lardi da.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = LocalGnomesDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.LOCALGNOME_484)
}