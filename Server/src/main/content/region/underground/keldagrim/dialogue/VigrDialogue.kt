package content.region.underground.keldagrim.dialogue

import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Vigr dialogue.
 */
@Initializable
class VigrDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.OLD_NORMAL, "What do you want, human?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> player(Chathead.HALF_ASKING, "Ehm, anything on offer?").also { stage++ }
            1 -> npc(Chathead.OLD_NORMAL, "Can you wield a warhammer?", "If not, then go away.").also { stage++ }
            2 -> options("Of course I can.", "I can, but I won't.").also { stage++ }
            3 -> when (buttonId) {
                1 -> player(Chathead.FRIENDLY, "Of course I can.").also { stage++ }
                2 -> player(Chathead.NEUTRAL, "I can, but I won't.").also { stage = END_DIALOGUE }
            }
            4 -> {
                end()
                openNpcShop(player, NPCs.VIGR_2151)
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = VigrDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.VIGR_2151)
}
