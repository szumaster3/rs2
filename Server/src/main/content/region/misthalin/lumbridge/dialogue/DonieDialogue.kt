package content.region.misthalin.lumbridge.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.world.GameWorld.settings
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Donie dialogue.
 */
@Initializable
class DonieDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.HALF_GUILTY, "Hello there, can I help you?").also { stage = 0 }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("Where am I?", "How are you today?", "Your shoe lace is untied.").also { stage++ }
            1 -> when (buttonId) {
                1 -> player(Chathead.HALF_GUILTY, "Where am I?").also { stage++ }
                2 -> player(Chathead.HALF_GUILTY, "How are you today?").also { stage = 4 }
                3 -> player(Chathead.HALF_GUILTY, "Your shoe lace is untied.").also { stage = 10 }
            }
            2 -> npc(Chathead.HALF_GUILTY, "This is the town of Lumbridge my friend.").also { stage++ }
            3 -> options("Where am I?", "How are you today?", "Your shoe lace is untied.").also { stage = 1 }
            4 -> npc(Chathead.HALF_GUILTY, "Aye, not too bad thank you. Lovely weather in", settings!!.name + " this fine day.").also { stage++ }
            5 -> player(Chathead.HALF_GUILTY, "Weather?").also { stage++ }
            6 -> npc(Chathead.HALF_GUILTY, "Yes weather, you know.").also { stage++ }
            7 -> npc(Chathead.HALF_GUILTY, "The state or condition of the atmosphere at a time and", "place, with respect to variables such as temperature,", "moisture, wind velocity, and barometric pressure.").also { stage++ }
            8 -> player(Chathead.HALF_GUILTY, "...").also { stage++ }
            9 -> npc(Chathead.HALF_GUILTY, "Not just a pretty face eh? Ha ha ha.").also { stage = END_DIALOGUE }
            10 -> npc(Chathead.HALF_GUILTY, "No it's not!").also { stage++ }
            11 -> player(Chathead.HALF_GUILTY, "No you're right. I have nothing to back that up.").also { stage++ }
            12 -> npc(Chathead.HALF_GUILTY, "Fool! Leave me alone!").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = DonieDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.DONIE_2238)
}
