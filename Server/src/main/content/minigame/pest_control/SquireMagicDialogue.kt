package content.minigame.pest_control

import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Squire Magic dialogue.
 * @author 'Vexia (original SquireMagicDialougue)
 */
@Initializable
class SquireMagicDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc("Hi, how can I help you?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("What do you have for sale?", "I'm fine thanks.").also { stage++ }
            1 -> when (buttonId) {
                1 -> {
                    end()
                    openNpcShop(player, npc.id)
                }
                2 -> player("I'm fine thanks.").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.PEST_SQUIRE_RANGESHOP_3796, NPCs.PEST_SQUIRE_RUNESHOP_3798, NPCs.PEST_SQUIRE_STOREMASTER_3799)
}
