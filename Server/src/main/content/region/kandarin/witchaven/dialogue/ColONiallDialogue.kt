package content.region.kandarin.witchaven.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * @author qmqz
 */
@Initializable
class ColONiallDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        player(Chathead.FRIENDLY, "Hello there.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.FRIENDLY, "Hello. What can I do for you?").also { stage++ }
            1 -> player(Chathead.FRIENDLY, "Oh, I'm just wondering what you're doing.").also { stage++ }
            2 -> npc(Chathead.FRIENDLY, "A spot of fishing.").also { stage++ }
            3 -> player(Chathead.FRIENDLY, "That doesn't look much like a fishing rod.").also { stage++ }
            4 -> npc(Chathead.FRIENDLY, "That my friend, depends on what you're fishing for.").also { stage++ }
            5 -> player(Chathead.FRIENDLY, "And what would that be?").also { stage++ }
            6 -> npcl(Chathead.FRIENDLY, "A little of this, a little of that; the usual things.").also { stage++ }
            7 -> player(Chathead.FRIENDLY, "Have you caught much?").also { stage++ }
            8 -> npc(Chathead.FRIENDLY, "The odd bite here and there. Hmm.").also { stage++ }
            9 -> player(Chathead.FRIENDLY, "What?").also { stage++ }
            10 -> npcl(Chathead.FRIENDLY, "You look like a capable lad. Tell you what, when you've got a bit more experience under your belt, get yourself over to Falador.").also { stage++ }

            11 -> player(Chathead.FRIENDLY, "What's in Falador?").also { stage++ }
            12 -> npcl(Chathead.FRIENDLY, "An old friend of mine. You'll find him sitting on a bench in Falador Park. See what he can do for you.").also { stage++ }

            13 -> player(Chathead.FRIENDLY, "What's his name? Who should I say sent me?").also { stage++ }
            14 -> npcl(Chathead.FRIENDLY, "None of that matters if you can find him and if you're ready my name isn't necessary.").also { stage++ }

            15 -> player(Chathead.FRIENDLY, "Oh right. I'll get going then. Goodbye.").also { stage++ }
            16 -> npc(Chathead.FRIENDLY, "Goodbye and good luck.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = ColONiallDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.SLUG2_ONIALL_STAGE1_4872)
}
