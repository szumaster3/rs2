package content.region.fremennik.neitiznot.dialogue

import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

@Initializable
class JofridrMordstatterDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npcl(Chathead.NEUTRAL, "Hello there. Would you like to see the goods I have for sale?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options(
                "Yes please, Jofridr.",
                "No thank you, Jofridr.",
                "Why do you have so much wool in your store?",
            ).also { stage++ }

            1 -> when (buttonId) {
                1 -> playerl(Chathead.NEUTRAL, "Yes please, Jofridr.").also { stage = 6 }
                2 -> playerl(Chathead.NEUTRAL, "No thank you, Jofridr.").also { stage = 5 }
                3 -> playerl(Chathead.THINKING, "Why do you have so much wool in your store? I haven't seen any sheep anywhere.").also { stage = 11 }
            }
            5 -> npcl(Chathead.NEUTRAL, "Fair thee well.").also { stage = END_DIALOGUE }
            6 -> {
                end()
                openNpcShop(player, NPCs.JOFRIDR_MORDSTATTER_5509)
            }
            11 -> npcl(Chathead.FRIENDLY, "Ah, I have contacts on the mainland. I have a sailor friend who brings me crates of wool on a regular basis.").also { stage++ }
            12 -> playerl(Chathead.ASKING, "What do you trade for it?").also { stage++ }
            13 -> npcl(Chathead.FRIENDLY, "Rope of course! What else can we sell? Fish would go off before it got so far south.").also { stage++ }
            14 -> playerl(Chathead.ASKING, "Where does all this rope go?").also { stage++ }
            15 -> npcl(Chathead.THINKING, "Err, I don't remember the name of the place very well. Dreinna? Drennor? Something like that.").also { stage++ }
            16 -> playerl(Chathead.NEUTRAL, "That's very interesting. Thanks Jofridr.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = JofridrMordstatterDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.JOFRIDR_MORDSTATTER_5509)
}
