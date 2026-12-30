package content.region.kandarin.gnome_stronghold.quest.monkey_madness.dialogue

import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile

class GLOCaranockDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npcl(Chathead.OLD_NEUTRAL,"Who are you? Did Glough send you?").also { stage++ }
            1 -> playerl("Glough? No. He has been forced to resign by the king.").also { stage++ }
            2 -> npcl(Chathead.OLD_NEUTRAL,"Forced to resign??").also { stage++ }
            3 -> playerl("He was plotting to start a war between the Gnomes and the humankind.").also { stage++ }
            4 -> playerl("Anyway, I am here on a separate mission. I am investigating the mysterious disappearance of the 10th squad of kings Narnode's Royal Guard. They were to carry out some work in the area.").also { stage++ }
            5 -> npcl(Chathead.OLD_NEUTRAL,"Royal Guard? I know nothing about them. Absolutely nothing.").also { stage++ }
            6 -> playerl("You have no idea why they mysteriously disappeared?").also { stage++ }
            7 -> npcl(Chathead.OLD_NEUTRAL,"None whatsoever. What were they here to do?").also { stage++ }
            8 -> playerl("They were to oversee the decommission of the shipyard.").also { stage++ }
            9 -> npcl(Chathead.OLD_NEUTRAL,"Decommission the shipyard ... I see. Well, we have had some seriously strong southerly winds of late. They may have been blown off course during flight.").also { stage++ }
            10 -> npcl(Chathead.OLD_NEUTRAL,"I shall see personally to the decommission. You should report to the king immediately.").also {
                end()
                //setQuestStage(player!!, Quests.MONKEY_MADNESS.questName, 11)
            }
        }
    }
}
