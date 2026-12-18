package content.region.fremennik.neitiznot.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

@Initializable
class MortenHoldstromDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npcl(Chathead.NEUTRAL, "Good day to you.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> playerl(Chathead.ASKING, "Hello. What are you up to?").also { stage++ }
            1 -> npcl(Chathead.HAPPY, "Ah, today is a surströmming day! The herring I buried six months ago is ready to be dug up.").also { stage++ }

            2 -> playerl(Chathead.DISGUSTED, "Eughr! What are you going to do with it?").also { stage++ }
            3 -> npcl(Chathead.HAPPY, "Eat it, of course! It will be fermented just-right by now.").also { stage++ }
            4 -> playerl(Chathead.ASKING, "Fermented? You eat rotten fish?").also { stage++ }
            5 -> npcl(Chathead.HAPPY, "Hmmm, tasty. I'm guessing you don't want to come round and try it?").also { stage++ }
            6 -> playerl(Chathead.ANNOYED, "You guess correctly.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = MortenHoldstromDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.MORTEN_HOLDSTROM_5510)
}
