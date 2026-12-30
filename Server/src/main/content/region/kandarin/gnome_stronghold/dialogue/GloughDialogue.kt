package content.region.kandarin.gnome_stronghold.dialogue

import content.data.Quests

import core.api.getQuestStage
import core.api.openDialogue
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Glough dialogue.
 */
@Initializable
class GloughDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (getQuestStage(player, Quests.THE_GRAND_TREE.questName) >= 40) {
            openDialogue(player, content.region.kandarin.gnome_stronghold.quest.grand_tree.dialogue.GloughDialogue(), npc)
        } else {
            playerl(Chathead.FRIENDLY, "Hello there!")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npcl(Chathead.OLD_NORMAL, "You shouldn't be here human!").also { stage++ }
            1 -> playerl(Chathead.FRIENDLY, "What do you mean?").also { stage++ }
            2 -> npcl(Chathead.OLD_NORMAL, "The Gnome Stronghold is for gnomes alone!").also { stage++ }
            3 -> playerl(Chathead.FRIENDLY, "Surely not!").also { stage++ }
            4 -> npcl(Chathead.OLD_NORMAL, "We don't need your sort round here!").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = GloughDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.GRANDTREE_GLOUGH_671)
}