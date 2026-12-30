package content.region.underground.dorgesh_kaan.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Cave Goblin Guard dialogue.
 */
@Initializable
class CaveGoblinGuardDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        when ((0..2).random()) {
            0 -> npc(Chathead.OLD_NORMAL, "Have a nice day!").also { stage = END_DIALOGUE }
            1 -> npc(Chathead.OLD_NORMAL, "I'm keeping an eye on you, surface-dweller.").also { stage = END_DIALOGUE }
            2 -> npc(Chathead.OLD_NORMAL, "Surface-dweller! You will never find your way into the city of", "Dorgesh-Kaan!")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> player(Chathead.HALF_ASKING, "Isn't it through that big door?").also { stage++ }
            1 -> npcl(Chathead.OLD_NORMAL, " Well, yes, but you'll never find your way in!").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = CaveGoblinGuardDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.CAVE_GOBLIN_GUARD1_2073, NPCs.CAVE_GOBLIN_GUARD2_2074)
}
