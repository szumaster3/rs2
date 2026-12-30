package content.region.asgarnia.burthorpe.warriors_guild.dialogue

import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * Represents the Lidio dialogue.
 */
@Initializable
class LidioDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npcl(Chathead.ASKING, "Greetings, warrior, how can I fill your stomach today?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> playerl(Chathead.NEUTRAL, "With food preferable.").also { stage++ }
            1 -> {
                end()
                openNpcShop(player, npc.id)
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.LIDIO_4293)
}
