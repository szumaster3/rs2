package content.region.karamja.dialogue

import content.data.Quests

import content.region.kandarin.gnome_stronghold.quest.grandtree.dialogue.ShipyardWorkerDialogueFile
import core.api.getQuestStage
import core.api.openDialogue
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * Represents the Shipyard Worker dialogue.
 */
@Initializable
class ShipyardWorkerDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(componentID: Int, buttonID: Int): Boolean {
        when (stage) {
            0 -> if (getQuestStage(player, Quests.THE_GRAND_TREE.questName) == 55 && npc.id == NPCs.GRANDTREE_SHIPYARDGUARD_675) {
                end().also { openDialogue(player, ShipyardWorkerDialogueFile(), NPC(NPCs.GRANDTREE_SHIPYARDGUARD_675)) }
            } else {
                playerl(Chathead.FRIENDLY, "Hello.").also { stage++ }
            }
            1 -> npcl(Chathead.FRIENDLY, "Hello matey!").also { stage++ }
            2 -> playerl(Chathead.ASKING, "How are you?").also { stage++ }
            3 -> npcl(Chathead.NEUTRAL, "Tired!").also { stage++ }
            4 -> playerl(Chathead.FRIENDLY, "You shouldn't work so hard!").also { stage++ }
            5 -> end()
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.GRANDTREE_SHIPYARDGUARD_675, NPCs.SHIPYARDWORKER1_38, NPCs.SHIPYARDWORKER2_39)
}
