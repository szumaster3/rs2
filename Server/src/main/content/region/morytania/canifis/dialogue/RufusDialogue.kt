package content.region.morytania.canifis.dialogue

import core.api.openNpcShop
import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Rufus dialogue.
 * @author 'Vexia
 */
class RufusDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player(Chathead.HAPPY, "Hi!").also { stage++ }
            1 -> npc(Chathead.HAPPY, "Grreeting frrriend! Welcome to my worrrld famous", "food emporrium! All my meats are so frrresh you'd", "swear you killed them yourrrself!").also { stage++ }
            2 -> options("Why do you only sell meats?", "Do you sell cooked food?", "Can I buy some food?").also { stage++ }
            3 -> when (buttonID) {
                1 -> player(Chathead.ASKING, "Why do you only sell meats?").also { stage++ }
                2 -> player(Chathead.ASKING, "Do you sell cooked food?").also { stage = 8 }
                3 -> player(Chathead.FRIENDLY, "Can I buy some food?").also { stage = 9 }
            }
            4 -> npc(Chathead.DISGUSTED, "What? Why, what else would you want to eat? What", "kind of lycanthrrope are you anyway?").also { stage++ }
            5 -> player(Chathead.HALF_GUILTY, "...A vegetarian one?").also { stage++ }
            6 -> npc(Chathead.EXTREMELY_SHOCKED, "Vegetarrrian...?").also { stage++ }
            7 -> player(Chathead.SUSPICIOUS, "Never mind.").also { stage = END_DIALOGUE }
            8 -> npc(Chathead.EVIL_LAUGH, "Cooked food? Who would want that? You lose all the", "flavourrr of the meat when you can't taste the blood!").also { stage = END_DIALOGUE }
            9 -> npc(Chathead.HAPPY, "Cerrrtainly!").also { stage++ }
            10 -> {
                end()
                openNpcShop(player!!, NPCs.RUFUS_1038)
            }
        }
    }
}