package content.global.skill.agility.courses.werewolf

import core.api.anyInEquipment
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

@Initializable
class WerewolfGuardDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        playerl(Chathead.HALF_ASKING, "What's beneath the trapdoor?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        val charmDialogue = anyInEquipment(player, Items.RING_OF_CHAROS_4202, Items.RING_OF_CHAROS_A_6465)
        when (stage) {
            0 -> {
                if (!charmDialogue) {
                    npcl(Chathead.WEREWOLF_NORMAL, "That's none of your business, human, and I'll never tell.").also { stage++ }
                } else {
                    npcl(Chathead.WEREWOLF_NORMAL, "It's an agility course designed for lycanthropes like ourselves, my friend.").also { stage = END_DIALOGUE }
                }
            }
            1 -> playerl(Chathead.HALF_GUILTY, "Oh, come on - I'm only curious.").also { stage++ }
            2 -> npcl(Chathead.WEREWOLF_NORMAL, "If it wasn't my duty to stand here and guard our agility course from the likes of you, I would be relieving you of your life right now.").also { stage++ }
            3 -> playerl(Chathead.HALF_GUILTY, "So it's an agility course, then?").also { stage++ }
            4 -> npcl(Chathead.WEREWOLF_THINKING, "No ... yes ... oh blast - you didn't hear me say anything, right?").also { stage++ }
            5 -> playerl(Chathead.HALF_GUILTY, "No problem. Can I come in?").also { stage++ }
            6 -> npcl(Chathead.WEREWOLF_NORMAL, "No, human - it's werewolves only.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.WAA_WEREWOLF_GUARD_1665)
}
