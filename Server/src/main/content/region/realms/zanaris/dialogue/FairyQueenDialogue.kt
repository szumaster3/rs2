package content.region.realms.zanaris.dialogue

import content.data.Quests

import core.api.hasRequirement
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Fairy Queen dialogue.
 */
@Initializable
class FairyQueenDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (!hasRequirement(player, Quests.FAIRYTALE_II_CURE_A_QUEEN.questName)) {
            options("How do crops and such survive down here?", "What's so good about this place?")
        } else {
            playerl(Chathead.ASKING, "Have you managed to work out a plan yet?").also { stage = 3 }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> when (buttonId) {
                1 -> playerl(Chathead.ASKING, "How do crops and such survive down here?").also { stage++ }
                2 -> playerl(Chathead.ASKING, "What's so good about this place?").also { stage = 2 }
            }
            1 -> npcl(Chathead.OLD_DEFAULT, "Clearly you come from a plane dependent on sunlight. Down here, the plants grow in the aura of faerie.").also { stage = END_DIALOGUE }
            2 -> npcl(Chathead.OLD_DEFAULT, "Zanaris is a meeting point of cultures. Those from many worlds converge here to exchange knowledge and goods.").also { stage = END_DIALOGUE }
            3 -> npcl(Chathead.OLD_DEFAULT, "Not yet, " + player.username + ", but it looks like we'll need to ask you for your help again, I'm afraid. I'll be able to tell you more once we have finished making our battle plans.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = FairyQueenDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.FAIRY_QUEEN_4436, NPCs.FAIRY_QUEEN2_4437)
}
