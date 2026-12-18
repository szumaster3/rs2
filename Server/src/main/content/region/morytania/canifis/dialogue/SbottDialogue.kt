package content.region.morytania.canifis.dialogue

import content.global.skill.crafting.tanning.Tan
import core.api.inInventory
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Sbott dialogue.
 */
@Initializable
class SbottDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npcl(Chathead.HAPPY, "Hello stranger. Would you like to me to tan any hides for you?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.HAPPY, "Soft leather - 1 gp per hide", "Hard leather - 3 gp per hide", "Snakeskins - 20 gp per hide", "Dragon leather - 20 gp per hide.").also { stage++ }
            1 -> {
                var hasHides = false
                for (tanningProduct in Tan.entries) {
                    if (inInventory(player, tanningProduct.item)) {
                        hasHides = true
                        break
                    }
                }
                if (hasHides) {
                    npcl(Chathead.FRIENDLY, "I see you have brought me some hides. Would you like me to tan them for you?").also { stage = 10 }
                } else {
                    playerl(Chathead.HALF_GUILTY, "No thanks, I haven't any hides.").also { stage = END_DIALOGUE }
                }
            }
            10 -> options("Yes please.", "No thanks.").also { stage++ }
            11 -> when (buttonId) {
                1 -> playerl(Chathead.HAPPY, "Yes please.").also { stage++ }
                2 -> playerl(Chathead.NEUTRAL, "No thanks.").also { stage = 13 }
            }
            12 -> end().also { Tan.open(player, NPCs.SBOTT_1041) }
            13 -> npcl(Chathead.FRIENDLY, "Very well, @g[sir,madam], as you wish.").also { stage = END_DIALOGUE }
        }

        return true
    }

    override fun newInstance(player: Player?): Dialogue = SbottDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.SBOTT_1041)
}
