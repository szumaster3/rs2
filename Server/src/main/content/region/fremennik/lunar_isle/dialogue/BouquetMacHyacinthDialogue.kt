package content.region.fremennik.lunar_isle.dialogue

import content.region.fremennik.lunar_isle.plugin.LunarIslePlugin
import core.api.hasSealOfPassage
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * @author qmqz
 */
@Initializable
class BouquetMacHyacinthDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (hasSealOfPassage(player)) {
            player(Chathead.FRIENDLY, "Hi! What are you up to?")
        } else {
            player(Chathead.FRIENDLY, "Hi, I...").also { stage = 5 }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.FRIENDLY, "Watering the pretty flowers, you want to help?").also { stage++ }
            1 -> playerl(Chathead.HALF_WORRIED, "I don't have time to water flowers, I have people to save!").also { stage++ }
            2 -> npcl(Chathead.NEUTRAL, "Pft, you should take time to enjoy the simple things.").also { stage++ }
            3 -> player(Chathead.NEUTRAL, "I'm not a simple person.").also { stage++ }
            4 -> npc(Chathead.LAUGH, "So it seems.").also { stage = END_DIALOGUE }
            5 -> npc(Chathead.ANNOYED, "What are you doing here, Fremennik?!").also { stage++ }
            6 -> player(Chathead.WORRIED, "I have a seal of pass...").also { stage++ }
            7 -> npc(Chathead.ANNOYED, "No you do not! Begone!").also { stage++ }
            8 -> {
                end()
                LunarIslePlugin.returnWithoutSeal(player)
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = BouquetMacHyacinthDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.BOUQUET_MAC_HYACINTH_4526)
}
