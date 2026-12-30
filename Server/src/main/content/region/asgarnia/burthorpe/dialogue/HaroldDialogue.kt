package content.region.asgarnia.burthorpe.dialogue

import content.data.Quests

import content.region.asgarnia.burthorpe.quest.death_plateau.dialogue.HaroldDialogueFile
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Harold dialogue.
 * @author ovenbread
 */
@Initializable
class HaroldDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (isQuestInProgress(player!!, Quests.DEATH_PLATEAU.questName, 10, 29)) {
            openDialogue(player!!, HaroldDialogueFile(), npc)
        } else {
            player(Chathead.FRIENDLY, "Hello there.")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.FRIENDLY, "Hi.").also { stage++ }
            1 -> player(Chathead.HALF_ASKING, "Can I buy you a drink?").also { stage++ }
            2 -> npc(Chathead.HAPPY, "Now you're talking! An Asgarnian Ale, please!").also { stage++ }
            3 -> if (!removeItem(player!!, Items.ASGARNIAN_ALE_1905)) {
                player(Chathead.FRIENDLY, "I'll go and get you one.").also { stage = END_DIALOGUE }
            } else {
                sendMessage(player!!, "You give Harold an Asgarnian Ale.")
                sendItemDialogue(player!!, Items.ASGARNIAN_ALE_1905, "You give Harold an Asgarnian Ale.").also { stage++ }
            }
            4 -> {
                animate(npc!!, Animation(Animations.HUMAN_EAT_829), true)
                npc(Chathead.FRIENDLY, "*burp*").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.HAROLD_1078)
}
