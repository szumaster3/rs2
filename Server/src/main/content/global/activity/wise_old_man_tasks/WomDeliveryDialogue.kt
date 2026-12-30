package content.global.activity.wise_old_man_tasks

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.tools.END_DIALOGUE
import shared.consts.NPCs

class WomDeliveryDialogue : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        val p = requireNotNull(player)
        npc = NPC(NPCs.WISE_OLD_MAN_2253)
        val task = WomDeliveryTasks.current(p)
        when (stage) {
            0 -> {
                player(if (task == null) "Is there anything I can do for you?" else "About that task you gave me...")
                stage = 1
            }
            1 -> {
                npcl(Chathead.HALF_GUILTY, WomAssignments.request(p))
                stage = if (WomDeliveryTasks.current(p) == null) END_DIALOGUE else 2
            }
            2 -> options("Where can I get that?", "Who do I deliver it to?", "Right, I'll see you later.").also { stage = 3 }
            3 -> {
                if (task == null) return end()
                when (buttonID) {
                    1 -> npcl(Chathead.HALF_GUILTY, if (task.isLetter) "I can give you the message here." else task.hint)
                    2 -> npcl(Chathead.HALF_GUILTY, if (task.isLetter) "Take my message to ${task.hint}." else "Bring the items back to me here in Draynor Village.")
                    3 -> playerl(Chathead.HALF_GUILTY, "Right, I'll see you later.")
                    else -> return
                }
                stage = END_DIALOGUE
            }
        }
    }
}