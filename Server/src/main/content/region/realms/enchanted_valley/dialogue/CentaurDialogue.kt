package content.region.realms.enchanted_valley.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Centaur dialogue.
 */
@Initializable
class CentaurDialogue(player: Player? = null) : Dialogue(player) {
    
    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        when (npc.id) {
            4438 -> npc(Chathead.OLD_HAPPY, "Hello, human, welcome to our valley.").also { stage = END_DIALOGUE }
            else -> npc(Chathead.OLD_LAUGH1, "What a funny creature you are! Why, you", "only have 2 legs!").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean = true

    override fun newInstance(player: Player?): Dialogue = CentaurDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.FAIRY2_CENTAUR_MALE_4438, NPCs.FAIRY2_CENTAUR_FEMALE_4439)
}
