package content.region.karamja.brimhaven.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * @author 'Vexia
 */
@Initializable
class LubufuDialogue(player: Player? = null) : Dialogue(player) {
    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.HALF_GUILTY, "Watch where you're going, young whippersnapper!")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("I wasn't going anywhere...", "What's a whippersnapper?", "Who are you?").also { stage++ }
            1 -> when (buttonId) {
                1 -> player(Chathead.NEUTRAL, "I wasn't going anywhere...").also { stage++ }
                2 -> player(Chathead.HALF_ASKING, "What's a whippersnapper?").also { stage = 3 }
                3 -> player(Chathead.HALF_ASKING, "Who are you?").also { stage = 4 }
            }
            2 -> npc(Chathead.HALF_GUILTY, "Well then go away from here!").also { stage = END_DIALOGUE }
            3 -> npc(Chathead.HALF_GUILTY, "It's a whip. Which snaps. Like me. Now leave!").also { stage = END_DIALOGUE }
            4 -> npc(Chathead.NEUTRAL, "I am Lubufu - the only fisherman who knows the secret", "of the Karambwan!").also { stage++ }
            5 -> player(Chathead.HALF_ASKING, "What's a Karambwan?").also { stage++ }
            6 -> npc(Chathead.HALF_GUILTY, "What a foolish question! Now leave!").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = LubufuDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.TBWT_LUBUFU_1171)
}
