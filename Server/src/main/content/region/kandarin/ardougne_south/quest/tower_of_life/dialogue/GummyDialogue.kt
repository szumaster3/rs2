package content.region.kandarin.ardougne_south.quest.tower_of_life.dialogue

import content.data.Quests

import content.data.GameAttributes
import core.api.getAttribute
import core.api.getQuestStage
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Gummy dialogue.
 */
@Initializable
class GummyDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(componentID: Int, buttonID: Int): Boolean {
        when (getQuestStage(player!!, Quests.TOWER_OF_LIFE.questName)) {
            in 0..1 -> when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "What are you up to?").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "Rock, Paper, Scissors. Can't you tell?").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "It was more of a rhetorical question.").also { stage++ }
                3 -> npcl(Chathead.FRIENDLY, "Rhetora-what?").also { stage++ }
                4 -> playerl(Chathead.FRIENDLY, "Shouldn't you be working?").also { stage++ }
                5 -> npcl(Chathead.FRIENDLY, "We are. It's team building.").also { stage = END_DIALOGUE }
            }

            2 -> when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Why, hello there!").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "What do you want?").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "Clothing.").also { stage++ }
                3 -> npcl(Chathead.FRIENDLY, "Nope. Need mine.").also { stage++ }
                4 -> playerl(Chathead.FRIENDLY, "Ah, come on. You know you want to give me free stuff.").also { stage++ }
                5 -> npcl(Chathead.FRIENDLY, "Stop bothering me, can't you see I'm busy?").also { stage++ }
                6 -> playerl(Chathead.FRIENDLY, "Yes, VERY busy I'm sure.").also { stage++ }
                7 -> npcl(Chathead.FRIENDLY, "Okay, okay. The other day I was drying my clothes on a line down by the shore. A storm hit and some of my clothing went missing.").also { stage++ }
                8 -> playerl(Chathead.FRIENDLY, "Likely story. Sure you weren't skinny dipping?").also { stage++ }
                9 -> npcl(Chathead.FRIENDLY, "Just go look and leave me be! Search around the tower and you may find them.").also { stage = END_DIALOGUE }
            }

            3 -> if (getAttribute(player, GameAttributes.TOL_TOWER_ACCESS, 0) == 1) {
                when (stage) {
                    START_DIALOGUE -> playerl(Chathead.FRIENDLY, "You winning?").also { stage++ }
                    1 -> npcl(Chathead.FRIENDLY, "It's a draw at the moment. First it was best of three, then it was best of five.").also { stage++ }
                    2 -> playerl(Chathead.FRIENDLY, "And now?").also { stage++ }
                    3 -> npcl(Chathead.FRIENDLY, "Best of a hundred and one.").also { stage = END_DIALOGUE }
                }
            }
        }

        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.GUMMY_5591)
}
