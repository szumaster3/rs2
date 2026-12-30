package content.region.karamja.dialogue

import content.region.kandarin.gnome_stronghold.quest.monkey_madness.dialogue.GLOCaranockDialogue
import core.api.openDialogue
import core.api.sendDialogue
import core.game.dialogue.Dialogue
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Caranock dialogue.
 */
@Initializable
class CaranockDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (npc.location.regionId == 11823) {
            openDialogue(player, GLOCaranockDialogue(), npc)
            return true
        }
        sendDialogue(player, "Caranock seems too busy to talk.").also { stage = END_DIALOGUE }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean = true

    override fun getIds(): IntArray = intArrayOf(NPCs.MM_CARANOCK_1427)
}
