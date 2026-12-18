package content.region.morytania.canifis.dialogue

import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Rufus dialogue.
 * @author 'Vexia
 */
@Initializable
class RufusDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        player(Chathead.HAPPY, "Hi!")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.HAPPY, "Grreeting frrriend! Welcome to my worrrld famous", "food emporrium! All my meats are so frrresh you'd", "swear you killed them yourrrself!").also { stage++ }
            1 -> options("Why do you only sell meats?", "Do you sell cooked food?", "Can I buy some food?").also { stage++ }
            2 -> when (buttonId) {
                1 -> player(Chathead.ASKING, "Why do you only sell meats?").also { stage++ }
                2 -> player(Chathead.ASKING, "Do you sell cooked food?").also { stage = 7 }
                3 -> player(Chathead.FRIENDLY, "Can I buy some food?").also { stage = 8 }
            }
            3 -> npc(Chathead.DISGUSTED, "What? Why, what else would you want to eat? What", "kind of lycanthrrope are you anyway?").also { stage++ }
            4 -> player(Chathead.HALF_GUILTY, "...A vegetarian one?").also { stage++ }
            5 -> npc(Chathead.EXTREMELY_SHOCKED, "Vegetarrrian...?").also { stage++ }
            6 -> player(Chathead.SUSPICIOUS, "Never mind.").also { stage = END_DIALOGUE }
            7 -> npc(Chathead.EVIL_LAUGH, "Cooked food? Who would want that? You lose all the", "flavourrr of the meat when you can't taste the blood!").also { stage = END_DIALOGUE }
            8 -> npc(Chathead.HAPPY, "Cerrrtainly!").also { stage++ }
            9 -> {
                end()
                openNpcShop(player, NPCs.RUFUS_1038)
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = RufusDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.RUFUS_1038)
}
