package content.region.kharidian_desert.pollnivneach.dialogue

import core.api.getVarbit
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs
import shared.consts.Vars

/**
 * Represents the Drunken Ali dialogue.
 */
@Initializable
class DrunkenAliDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args.getOrNull(0) as? NPC ?: return false
        val beerCounter = getVarbit(player, Vars.VARBIT_QUEST_THE_FEUD_DRUNKEN_ALI_BEER_COUNT_318)
        when(beerCounter) {
            0 -> npc(Chathead.DRUNK, "Ahh, a kind stranger. Get this old man drink so that", "he may wet his throat and tell you of strange", "happenings in this town.").also { stage = END_DIALOGUE }
            4 -> npcl(Chathead.DRUNK, "What were we talking about again? Yes yes, when I was a boy..... no that's not it.").also { stage = END_DIALOGUE }
            else -> npcl(Chathead.DRUNK, "Get this old man another drink so that he may wet his lips and continue.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean = true

    override fun newInstance(player: Player?): Dialogue = DrunkenAliDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.DRUNKEN_ALI_1863)
}