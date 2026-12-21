package content.region.tirannwn.tyras_camp.dialogue

import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.tools.END_DIALOGUE

/**
 * Represents the General Hining dialogue.
 */
class GeneralHiningDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player("Hello.").also { stage++ }
            1 -> npc("Good day adventurer.").also { stage++ }
            2 -> player(Chathead.HALF_ASKING,"I'm surprised you're still here.", "Are you not going back to Ardougne?").also { stage++ }
            3 -> npcl(Chathead. NEUTRAL,"King Thoros and the Prifddinas Elders have agreed that we continue to maintain this outpost. We're now able to rotate our troops between here and Ardougne though, so they can spend more time with their families.").also { stage++ }
            4 -> player("Good to hear. Anyway, I'll leave you to it.").also { stage = END_DIALOGUE }
        }
    }
}