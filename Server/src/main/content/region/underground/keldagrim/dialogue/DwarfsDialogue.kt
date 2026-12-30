package content.region.underground.keldagrim.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Dwarfs (Keldagrim) dialogue.
 */
@Initializable
class DwarfsDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            START_DIALOGUE -> {
                var random = arrayOf(1, 2, 3, 4, 5).random()
                when (random) {
                    1 -> npcl(Chathead.OLD_DEFAULT, "I hope the goblins are properly maintaining their stretch of track! I'd hate to see them spoil good Dwarven workmanship.").also { stage = END_DIALOGUE }
                    2 -> npcl(Chathead.OLD_DEFAULT, "You're ${player.name}, aren't you? It's a good job you did helping to get this train link open.").also { stage = END_DIALOGUE }
                    3 -> npcl(Chathead.OLD_DEFAULT, "Y'know, at first I didn't like the idea of visiting a goblin city, but these cave goblins are alright.").also { stage = END_DIALOGUE }
                    4 -> npcl(Chathead.OLD_DEFAULT, "These goblins have so much more advanced technology than us. Take a look at their magical lights! We could never create something like them.").also { stage = END_DIALOGUE }
                    5 -> npcl(Chathead.OLD_DEFAULT, "Dorgesh-Kaan's very nice to visit, but I don't think I'd want to live there.").also { stage = END_DIALOGUE }
                }
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = DwarfsDialogue(player)

    override fun getIds(): IntArray = intArrayOf(
        NPCs.SLICE_DWARF1_5880,
        NPCs.SLICE_DWARF2_5881,
        NPCs.SLICE_DWARF3_5882,
        NPCs.SLICE_DWARF4_5883,
        NPCs.SLICE_DWARF5_5884,
        NPCs.SLICE_DWARF6_5885,
    )
}
