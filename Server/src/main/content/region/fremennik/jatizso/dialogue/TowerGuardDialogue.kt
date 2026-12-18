package content.region.fremennik.jatizso.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.interaction.IntType
import core.game.interaction.InteractionListeners
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Tower Guard dialogue.
 */
@Initializable
class TowerGuardDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        playerl(Chathead.HALF_ASKING, "What are you doing here?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.NEUTRAL, "I'M ON SHOUTING DUTY!").also { stage++ }
            1 -> playerl(Chathead.HALF_THINKING, "No need to shout.").also { stage++ }
            2 -> npc(Chathead.NEUTRAL, "I'M SORRY I'VE BEEN SHOUTING", "INSULTS SO LONG I CAN'T HELP IT!").also { stage++ }

            3 -> playerl(Chathead.HALF_THINKING, "Who are you insulting?").also { stage++ }
            4 -> npc(Chathead.NEUTRAL, "THE TOWER IN ${if (npc.id == NPCs.GUARD_5489) "NEITIZNOT" else "JATIZSO"}.", "THEY SHOUT INSULTS BACK.").also { stage++ }
            5 -> playerl(Chathead.ASKING, "Err, why?").also { stage++ }
            6 -> npc(Chathead.NEUTRAL, "THE ${if (npc.id == NPCs.GUARD_5489) "KING" else "BURGHER"} TELLS US TO.").also { stage++ }
            7 -> playerl(Chathead.HALF_THINKING, "Your ${if (npc.id == NPCs.GUARD_5489) "King" else "Burgher"} is a strange person.").also { stage++ }
            8 -> options("Can I watch? I'm curious.", "Oh well, I'd better get going.").also { stage++ }
            9 -> when (buttonId) {
                1 -> playerl(Chathead.ASKING, "Can I watch? I'm curious.").also { stage++ }
                2 -> playerl(Chathead.HALF_THINKING, "Oh well, I'd better get going.").also { stage = END_DIALOGUE }
            }
            10 -> npcl(Chathead.NEUTRAL, "IF YOU LIKE!").also {
                InteractionListeners.run(npc.id, IntType.NPC, "watch-shouting", player, npc)
                stage = END_DIALOGUE
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = TowerGuardDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.GUARD_5489, NPCs.GUARD_5490)
}
