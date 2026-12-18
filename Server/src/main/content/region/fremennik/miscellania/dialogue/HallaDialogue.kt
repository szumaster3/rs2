package content.region.fremennik.miscellania.dialogue

import content.region.fremennik.miscellania.plugin.MiscellaniaPlugin
import core.api.openNpcShop
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * @author qmqz
 */
class HallaDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npc(Chathead.FRIENDLY, "Welcome to Miscellania's first clothing store!", "We sell clothing made especially for Fremenniks", "and Dwarves.").also { stage++ }
            1 -> npc(Chathead.ASKING, "Can I help you with anything, ${MiscellaniaPlugin.title(player!!)}?").also { stage++ }
            2 -> options("I'd like to look at what you have for sale.", "No thank you, I'm fine.", "What's it like living down here?").also { stage++ }
            3 -> when (buttonID) {
                1 -> player(Chathead.FRIENDLY, "I'd like to look at what you have for sale.").also { stage++ }
                2 -> player(Chathead.NEUTRAL, "No thank you, I'm fine.").also { stage = END_DIALOGUE }
                3 -> player(Chathead.ASKING, "What's it like living down here?").also { stage = 5 }
            }
            4 -> {
                end()
                openNpcShop(player!!, NPCs.HALLA_3921)
            }
            5 -> npc(Chathead.NEUTRAL, "It's very spacious down here.", "One of the dwarves said that the caves go on for miles!").also { stage++ }
            6 -> npc(Chathead.NEUTRAL, "The only problem I find is that the lighting's not very good,", "which means I make mistakes when cutting cloth.").also { stage = END_DIALOGUE }
        }
    }
}