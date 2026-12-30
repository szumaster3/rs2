package content.region.asgarnia.burthorpe.warriors_guild.dialogue

import content.region.asgarnia.burthorpe.warriors_guild.plugin.WarriorsGuildPlugin
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Ghommal dialogue.
 * @author 'Vexia
 */
@Initializable
class GhommalDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (WarriorsGuildPlugin.canEnter(player)) {
            npc(Chathead.HALF_GUILTY, "Ghommal welcome you to Warrior Guild!").also { stage = 10 }
        } else {
            npc(Chathead.HALF_GUILTY, "You not pass. You too weedy.")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> player(Chathead.HALF_GUILTY, "What? But I'm a warrior!").also { stage++ }
            1 -> npc(Chathead.HALF_GUILTY, "Heehee... he say he warrior... I not heard that one", "for... at leas' 5 minutes!").also { stage++ }
            2 -> player(Chathead.HALF_GUILTY, "Go on, let me in, you know you want to. I could...", "make it worth your while...").also { stage++ }
            3 -> npc(Chathead.HALF_GUILTY, "No! You is not a strong warrior, you not enter till you", "bigger, Ghommal does not takes bribes.").also { stage++ }
            4 -> npc(Chathead.HALF_GUILTY, "Ghommal stick to Warrior's Code of Honour. When", "you a bigger, stronger warriror, you come back.").also { stage = END_DIALOGUE }
            10 -> player(Chathead.HALF_GUILTY, "Umm...thank you, I think.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.WARGUILD_GHOMMAL_4285)
}
