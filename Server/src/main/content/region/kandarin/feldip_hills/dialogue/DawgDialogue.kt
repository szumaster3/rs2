package content.region.kandarin.feldip_hills.dialogue

import content.data.Quests

import core.api.hasRequirement
import core.api.sendNPCDialogue
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.START_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Dawg dialogue.
 */
@Initializable
class DawgDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            START_DIALOGUE -> if (!hasRequirement(player, Quests.AS_A_FIRST_RESORT.questName)) {
                npcl(Chathead.CHILD_NEUTRAL, "Grrrr!").also { stage++ }
            } else {
                playerl(Chathead.FRIENDLY, "Hi there, um, puppy... cat... thing. Good Dawg.").also { stage = 3 }
            }
            1 -> sendNPCDialogue(player, NPCs.AFR_OGRESS_CHIEF_7051, "Watch out, human; Dawg like human for breakfast.", Chathead.CHILD_NORMAL).also { stage++ }
            2 -> end()
            3 -> npc(Chathead.CHILD_NEUTRAL, "Grrrr!").also { stage++ }
            4 -> sendNPCDialogue(player, NPCs.AFR_OGRESS_CHIEF_7051, "Huh, huh! Me think Dawg like you now.", Chathead.CHILD_NORMAL).also { stage++ }
            5 -> playerl(Chathead.FRIENDLY, "He has a funny way of showing it!").also { stage = 2 }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = DawgDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.DAWG_7104)
}
