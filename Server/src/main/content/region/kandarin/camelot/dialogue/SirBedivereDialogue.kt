package content.region.kandarin.camelot.dialogue

import content.data.Quests

import core.api.getQuestStage
import core.api.isQuestComplete
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents Sir Bedivere dialogue.
 */
@Initializable
class SirBedivereDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        if (!isQuestComplete(player, Quests.MERLINS_CRYSTAL.questName)) {
            when (stage) {
                0 -> {
                    npcl(Chathead.HALF_ASKING, "May I help you?")
                    val questStage = getQuestStage(player!!, Quests.MERLINS_CRYSTAL.questName)
                    stage = when {
                        questStage == 0 -> 1
                        questStage == 10 -> 10
                        questStage == 20 || questStage == 30 -> 20
                        questStage >= 40 -> 40
                        else -> END_DIALOGUE
                    }
                }
                1 -> playerl(Chathead.NEUTRAL, "I'm really just looking for a quest...").also { stage++ }
                2 -> npcl(Chathead.NEUTRAL, "Fortune favours us both then adventurer. I suggest you go and speak to King Arthur.").also { stage = END_DIALOGUE }
                10 -> playerl(Chathead.HALF_ASKING, "Merlin's in a crystal. Little help?").also { stage++ }
                11 -> npcl(Chathead.NEUTRAL, "That is what we were hoping for from you, adventurer!").also { stage++ }
                12 -> playerl(Chathead.NEUTRAL, "Hmmm. Well, ok, thanks anyway.").also { stage = END_DIALOGUE }
                20 -> playerl(Chathead.NEUTRAL, "I don't suppose you have any idea how to break into Mordred's fort do you?").also { stage++ }
                21 -> npcl(Chathead.NEUTRAL, "I am afraid not. Would that we could! Mordred and his cronies have been thorns in our side for far too long already!").also { stage++ }
                22 -> playerl(Chathead.NEUTRAL, "Ok. Thanks. See you later!").also { stage++ }
                23 -> npcl(Chathead.NEUTRAL, "Take care adventurer, Mordred is an evil and powerful foe.").also { stage = END_DIALOGUE }
                40 -> playerl(Chathead.HALF_ASKING, "Know anything about Excalibur?").also { stage++ }
                41 -> npcl(Chathead.HALF_ASKING, "Um... it's a really good sword?").also { stage++ }
                42 -> playerl(Chathead.HALF_ASKING, "Know where I can find it?").also { stage++ }
                43 -> npcl(Chathead.NEUTRAL, "Nope, sorry.").also { stage = END_DIALOGUE }
            }
        } else {
            when (stage) {
                0 -> npcl(Chathead.HALF_ASKING, "May I help you?").also {
                    if (getQuestStage(player!!, Quests.HOLY_GRAIL.questName) == 0 || isQuestComplete(player!!, Quests.HOLY_GRAIL.questName)) {
                        stage = 2
                    } else if (getQuestStage(player!!, Quests.HOLY_GRAIL.questName) >= 10) {
                        stage = 10
                    }
                }
                2 -> npcl(Chathead.NEUTRAL, "All Knights of the Round thank you for your assistance in this trying time for us.").also { stage = END_DIALOGUE }
                10 -> npcl(Chathead.HALF_ASKING, "You are looking for the Grail now adventurer?").also { stage++ }
                11 -> playerl(Chathead.FRIENDLY, "Absolutely.").also { stage++ }
                12 -> npcl(Chathead.FRIENDLY, "The best of luck to you! Make the name of Camelot proud, and bring it back to us.").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = SirBedivereDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.SIR_BEDIVERE_242)
}
