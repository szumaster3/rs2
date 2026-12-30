package content.region.kandarin.observatory.quest.observatory_quest.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

@Initializable
class SmellytoesDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        player(Chathead.FRIENDLY, "Hi there.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.OLD_NORMAL, "Hey, ids me matesh!").also { stage++ }
            1 -> player(Chathead.HALF_GUILTY, "Sorry, have we met?").also { stage++ }
            2 -> npcl(Chathead.OLD_NORMAL, "Yeah! you wazsh wiv me in dat pub overy by hill!").also { stage++ }
            3 -> player(Chathead.HALF_GUILTY, "I have no idea what you're going on about.").also { stage++ }
            4 -> npcl(Chathead.OLD_NORMAL, "Glad yeeash remembers.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = SmellytoesDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.SMELLYTOES_6128)
}
