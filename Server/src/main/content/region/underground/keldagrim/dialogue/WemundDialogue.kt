package content.region.underground.keldagrim.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Wemund dialogue.
 */
@Initializable
class WemundDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.OLD_NORMAL, "What can I interest you in? Need any pipes?", "I make very sturdy pipes.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> player(Chathead.HALF_ASKING, "No, not really... what kind of shop is this anyway?").also { stage++ }
            1 -> npc(Chathead.OLD_NORMAL, "Why, it's Wemund's Wrench Warehouse.", "Wemund, that's me.").also { stage++ }
            2 -> npc(Chathead.OLD_NORMAL, "I don't really sell just wrenches, you know, I sell anything", "related to the maintenance of dwarven steam machines.").also { stage++ }
            3 -> npc(Chathead.OLD_NORMAL, "Sometimes I do repair work as well.", "Or I send my assistant.").also { stage++ }
            4 -> player(Chathead.HALF_ASKING, "Who's he then?").also { stage++ }
            5 -> npc(Chathead.OLD_NORMAL, "Oh, he's right over there... used to work in the mines to", "the south, poor lad. Made a bit of a mess of things", "I believe.").also { stage++ }
            6 -> npc(Chathead.OLD_NORMAL, "So what'll it be then? Got any ship engines to repair?").also { stage++ }
            7 -> player("Thanks, but I don't think your services are", "required.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = WemundDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.WEMUND_2155)
}
