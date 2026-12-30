package content.region.troll_country.trollheim.dialogue

import core.game.dialogue.DialogueFile

/**
 * Represents the Wounded Soldier dialogue.
 */
class WoundedSoldierDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player("Are you OK?").also { stage++ }
            1 -> npc("Urrrgggh.....").also { stage++ }
            2 -> npc("I'll be OK, the trolls only leave the plateau at nightfall.", "The guys are bringing a stretcher shortly.").also { stage++ }
            3 -> player("As long as you're sure.").also { stage++ }
            4 -> npc("It's my own fault really, I was having a walk and", "wandered past the danger sign. The trolls throw rocks", "down at any one who goes up the path!").also { stage++ }
            5 -> npc("Don't go up there!").also { stage++ }
            6 -> player("OK, thanks for the warning.").also { stage = 6 }
            7 -> end()
        }
    }
}