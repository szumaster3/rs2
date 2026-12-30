package content.region.kharidian_desert.al_kharid.quest.the_feud.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Ali The Barman dialogue.
 */
@Initializable
class MenaphiteThugDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0  -> playerl(Chathead.FRIENDLY, "Hello.").also { stage++ }
            1  -> npcl(Chathead.FRIENDLY, "What do you want?").also { stage++ }
            2  -> playerl(Chathead.FRIENDLY, "I am trying to figure out the feud that exists between you and the Bandits.").also { stage++ }
            3  -> npcl(Chathead.FRIENDLY, "Not much to figure out there, the problem is those thieving bandits.").also { stage++ }
            4  -> playerl(Chathead.FRIENDLY, "In what way?").also { stage++ }
            5  -> npcl(Chathead.FRIENDLY, "They are always stealing, starting fights and causing disruption to the life of the people in this town.").also { stage++ }
            6  -> playerl(Chathead.FRIENDLY, "Word has it that the Menaphites are also involved in unsavoury behaviour.").also { stage++ }
            7  -> npcl(Chathead.FRIENDLY, "Admittedly, we are far better than them at that sort of thing, but they did start the cycle.").also { stage++ }
            8  -> playerl(Chathead.FRIENDLY, "How did 'they' start it?").also { stage++ }
            9  -> npcl(Chathead.FRIENDLY, "I cannot remember, as it's been going on for so long.").also { stage++ }
            10 -> playerl(Chathead.FRIENDLY, "Go on try.").also { stage++ }
            11 -> npcl(Chathead.FRIENDLY, "I think our leader once mentioned that they robbed one of our camels. A heinous crime around here, worthy of a stoning.").also { stage++ }
            12 -> playerl(Chathead.FRIENDLY, "So if they offered a camel as a gesture of goodwill would the Menaphites cease hostilities?").also { stage++ }
            13 -> npcl(Chathead.FRIENDLY, "Those bandits would never agree to that. They're such bad thieves they couldn't afford to buy even the mangiest excuse of a camel, never mind the desert traversing four legged beauty that we would demand.").also { stage++ }
            14 -> playerl(Chathead.FRIENDLY, "But if they did?").also { stage++ }
            15 -> npcl(Chathead.FRIENDLY, "Well I suppose so.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = MenaphiteThugDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.MENAPHITE_THUG_1904)
}
