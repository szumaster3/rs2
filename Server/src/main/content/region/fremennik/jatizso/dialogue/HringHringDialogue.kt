package content.region.fremennik.jatizso.dialogue

import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * Represents the Hring Hring dialogue.
 */
@Initializable
class HringHringDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc("Oh, hello again. Want some ore?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("I'll have a look.", "Not right now.").also { stage++ }
            1 -> when (buttonId) {
                1 -> {
                    end()
                    openNpcShop(player, NPCs.HRING_HRING_5483)
                }
                2 -> end()
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = HringHringDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.HRING_HRING_5483)
}
