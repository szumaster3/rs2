package content.region.kandarin.combat_training_camp.dialogue

import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.tools.END_DIALOGUE
import shared.consts.NPCs

class TrainingCampGuardDialogueFile(npcId: Int) : DialogueFile() {

    init {
        stage = if (npcId == NPCs.GUARD_346) 5 else 0
    }

    override fun handle(componentID: Int, buttonID: Int) {
        when(stage) {
            0 -> playerl(Chathead.HALF_GUILTY, "Hello.").also { stage++ }
            1 -> npcl(Chathead.NEUTRAL, "Well hello brave warrior. These ogres have been terrorising the area, they've eaten four children this week alone.").also { stage++ }
            2 -> playerl(Chathead.HALF_GUILTY, "Brutes!").also { stage++ }
            3 -> npcl(Chathead.NEUTRAL, "So we decided to use them for target practice. A fair punishment.").also { stage++ }
            4 -> playerl(Chathead.HALF_GUILTY, "Indeed.").also { stage = END_DIALOGUE }

            5 -> playerl(Chathead.HALF_GUILTY, "Hello.").also { stage++ }
            6 -> npcl(Chathead.NEUTRAL, "Hello soldier.").also { stage++ }
            7 -> playerl(Chathead.HALF_GUILTY, "I'm more of an adventurer really.").also { stage++ }
            8 -> npcl(Chathead.NEUTRAL, "In this day and age we're all soldiers. No time to waste gassing, Fight! Fight! Fight!").also { stage = END_DIALOGUE }
        }
    }
}