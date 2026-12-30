package content.region.kandarin.witchaven.quest.sea_slug.dialogue

import content.data.Quests

import core.api.getQuestStage
import core.api.isQuestComplete
import core.api.setQuestStage
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Kennith dialogue extension.
 *
 * # Relations
 * - [Sea Slug quest][content.region.kandarin.witchaven.quest.sea_slug.SeaSlugQuest]
 */
class KennithDialogueFile : DialogueFile() {
    override fun handle(
        componentID: Int,
        buttonID: Int,
    ) {
        npc = NPC(NPCs.KENNITH_CUTSCENE_4863)
        when (stage) {
            0 -> {
                // Post-Quest Dialogue.
                if (isQuestComplete(player!!, Quests.SEA_SLUG.questName)) {
                    player("Hello there, Kennith. How are you today?").also { stage = 105 }
                }
                // Kennith's Concerns.
                else if (getQuestStage(player!!, Quests.SEA_SLUG.questName) in 25..30) {
                    player("Kennith, I've made an opening in the wall. You can", "come out through there.").also { stage = 100 }
                }
                // Saving Kennith.
                else if (getQuestStage(player!!, Quests.SEA_SLUG.questName) in 5..10) {
                    player(Chathead.HALF_ASKING, "Are you okay young one?").also { stage++ }
                } else {
                    npc(Chathead.CHILD_SAD, "I want daddy!").also { stage = END_DIALOGUE }
                }
            }
            1 -> npc(Chathead.CHILD_SAD, "No, I want daddy!").also { stage++ }
            2 -> player(Chathead.HALF_ASKING, "Where is your father?").also { stage++ }
            3 -> npc(Chathead.CHILD_SAD, "He went to get help days ago.").also { stage++ }
            4 -> npc(Chathead.CHILD_SAD, "The nasty fishermen tried to throw me and daddy into", "the sea. So he told me to hide here.").also { stage++ }
            5 -> player(Chathead.NEUTRAL, "That's good advice, you stay here and I'll go try and", "find your father.").also { stage++ }
            6 -> {
                end()
                if (getQuestStage(player!!, Quests.SEA_SLUG.questName) in 5..9) {
                    setQuestStage(player!!, Quests.SEA_SLUG.questName, 10)
                }
            }

            100 -> npc(Chathead.CHILD_THINKING, "Are there any sea slugs on the other side?").also { stage++ }
            101 -> player("Not one.").also { stage++ }
            102 -> npc(Chathead.CHILD_NORMAL, "How will I get downstairs?").also { stage++ }
            103 -> player("I'll figure that out in a moment.").also { stage++ }
            104 -> npc(Chathead.CHILD_NORMAL, "Ok, when you have I'll come out.").also {
                if (getQuestStage(player!!, Quests.SEA_SLUG.questName) == 25) {
                    setQuestStage(player!!, Quests.SEA_SLUG.questName, 30)
                }
                stage = END_DIALOGUE
            }
            105 -> npc("Great " + if (player!!.isMale) "mister" else "miss" + "! Thanks again", "for rescuing me.").also { stage++ }
            106 -> player("It was my pleasure Kennith. You take care now.").also { stage++ }
            107 -> npc("Sure " + if (player!!.isMale) "mister" else "miss" + ". Goodbye now.").also { stage = END_DIALOGUE }
        }
    }
}
