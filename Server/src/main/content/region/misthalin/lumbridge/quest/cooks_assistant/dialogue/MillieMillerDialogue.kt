package content.region.misthalin.lumbridge.quest.cooks_assistant.dialogue

import core.ServerConstants
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * @author Qweqker
 */
@Initializable
class MillieMillerDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.HAPPY, "Hello Adventurer. Welcome to Mill Lane Mill. Can I", "help you?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("Who are you?", "What is this place?", "How do I mill flour?", "I'm fine, thanks.").also { stage++ }
            1 -> when (buttonId) {
                1 -> player(Chathead.ASKING, "Who are you?").also { stage = 10 }
                2 -> player(Chathead.ASKING, "What is this place?").also { stage = 20 }
                3 -> player(Chathead.ASKING, "How do I mill flour?").also { stage = 30 }
                4 -> player(Chathead.NEUTRAL, "I'm fine, thanks.").also { stage = END_DIALOGUE }
            }
            10 -> npc(Chathead.FRIENDLY, "I'm Miss Millicent Miller the Miller of Mill Lane Mill.", "Our family have been milling flour for generations.").also { stage++ }
            11 -> player(Chathead.FRIENDLY, "It's a good business to be in. People will always need", "flour.").also { stage = 22 }
            20 -> npc(Chathead.SUSPICIOUS, "This is Mill Lane Mill. Millers of the finest flour in", ServerConstants.SERVER_NAME + ", and home to the Miller family for many", "generations").also { stage++ }
            21 -> npcl(Chathead.HAPPY, "We take grain from the field nearby and mill into flour.").also { stage++ }
            22 -> player(Chathead.ASKING, "How do I mill flour?").also { stage = 30 }
            30 -> npc(Chathead.FRIENDLY, "Making flour is pretty easy. First of all you need to", "get some grain. You can pick some from wheat fields.", "There is one just outside the Mill, but there are many", "others scattered across " + ServerConstants.SERVER_NAME + ". Feel free to pick wheat").also { stage++ }
            31 -> npc(Chathead.FRIENDLY, "from our field! There always seems to be plenty of", "wheat there.").also { stage++ }
            32 -> player(Chathead.ASKING, "Then I bring my wheat here?").also { stage++ }
            33 -> npc(Chathead.FRIENDLY, "Yes, or one of the other mills in " + ServerConstants.SERVER_NAME + ". They all work", "the same way. Just take your grain to the top floor of", "the mill (up two ladders, there are three floors including", "this one) and then place some grain in to the hopper.").also { stage++ }
            34 -> npc(Chathead.HAPPY, "Then you need to start the grinding process by pulling", "the hopper lever. You can add more grain, but each", "time you add grain you have to pul the hopper lever", "again.").also { stage++ }
            35 -> player(Chathead.ASKING, "So where does the flour go then?").also { stage++ }
            36 -> npc(Chathead.SUSPICIOUS, "The flour appears in this room here, you'll need a pot", "to put the flour into. One pot will hold the flour made", "by one load of grain").also { stage++ }
            37 -> npc(Chathead.HAPPY, "And that's it! You now have some pots of finely ground", "flour of the highest quality. Ideal for making tasty cakes", "or delicious bread. I'm not a cook so you'll have to ask a", "cook to ind out how to bake things.").also { stage++ }
            38 -> player(Chathead.HAPPY, "Great! Thanks for your help.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.MILLIE_THE_MILLER_3806)
}
