package content.region.misthalin.draynor.quest.vampire_slayer.dialogue

import content.data.Quests

import core.api.getQuestStage
import core.api.isQuestComplete
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.tools.END_DIALOGUE
import shared.consts.NPCs

class MorganVampireDialogue : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.MORGAN_755)
        val questStage = getQuestStage(player!!, Quests.VAMPIRE_SLAYER.questName)
        when (stage) {
            0 -> if (!isQuestComplete(player!!, Quests.VAMPIRE_SLAYER.questName) || questStage == 10 || questStage == 20 || questStage == 30) {
                npc(Chathead.HALF_GUILTY, "How are you doing with the quest?").also { stage = 10 }
            } else {
                player(Chathead.HALF_GUILTY, "I have slain the foul creature!").also { stage = 101 }
            }
            10 -> player(Chathead.HALF_GUILTY, "I'm still working on it.").also { stage++ }
            11 -> npc(Chathead.HALF_GUILTY, "Please hurry! Every day we live in fear that we", "the vampire's next victim!").also { stage = END_DIALOGUE }
            101 -> npc(Chathead.HALF_GUILTY, "Thank you, thank you! You will always be a hero in", "our village!").also { stage = END_DIALOGUE }
        }
    }
}
