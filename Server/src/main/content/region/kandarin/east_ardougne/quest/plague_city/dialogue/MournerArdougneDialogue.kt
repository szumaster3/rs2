package content.region.kandarin.east_ardougne.quest.plague_city.dialogue

import content.data.Quests

import core.api.getQuestStage
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Mourner (West) dialogue.
 *
 * # Relations
 * - [Plague City][content.region.kandarin.west_ardougne.west.quest.elena.PlagueCity]
 */
class MournerArdougneDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.MOURNERTWA_718)
        when (getQuestStage(player!!, Quests.PLAGUE_CITY.questName)) {
            in 0..5 -> when (stage) {
                0 -> playerl(Chathead.FRIENDLY, "Hello.").also { stage++ }
                1 -> npcl(Chathead.NEUTRAL, "What are you up to with old man Edmond?").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "Nothing, we've just been chatting.").also { stage++ }
                3 -> npcl(Chathead.NEUTRAL, "What about his daughter?").also { stage++ }
                4 -> playerl(Chathead.FRIENDLY, "you know about that then?").also { stage++ }
                5 -> npcl(Chathead.NEUTRAL, "We know about everything that goes on in Ardougne. We have to if we are to contain the plague.").also { stage++ }
                6 -> playerl(Chathead.FRIENDLY, "Have you see his daughter recently?").also { stage++ }
                7 -> npcl(Chathead.NEUTRAL, "I imagine she's caught the plague. Either way she won't be allowed out of West Ardougne, the risk is too great.").also { stage = END_DIALOGUE }
            }
            6 -> when (stage) {
                0 -> playerl(Chathead.FRIENDLY, "Hello there.").also { stage++ }
                1 -> npcl(Chathead.NEUTRAL, "Been digging have we?").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "What do you mean?").also { stage++ }
                3 -> npcl(Chathead.NEUTRAL, "Your hands are covered in mud.").also { stage++ }
                4 -> playerl(Chathead.FRIENDLY, "Oh that...").also { stage++ }
                5 -> npcl(Chathead.NEUTRAL, "Funny, you don't look like the gardening type.").also { stage++ }
                6 -> playerl(Chathead.FRIENDLY, "Oh no, I love gardening! It's my favorite pastime.").also { stage = END_DIALOGUE }
            }
            7 -> when (stage) {
                0 -> playerl(Chathead.FRIENDLY, "Hello there.").also { stage++ }
                1 -> npcl(Chathead.NEUTRAL, "What are you up to?").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "What do you mean?").also { stage++ }
                3 -> npcl(Chathead.NEUTRAL, "You and that Edmond fella, you're looking very suspicious.").also { stage++ }
                4 -> playerl(Chathead.FRIENDLY, "We're just gardening. Have you heard any news about West Ardougne?").also { stage++ }
                5 -> npcl(Chathead.NEUTRAL, "Just the usual, everyone's sick or dying.").also { stage++ }
                6 -> npcl(Chathead.HALF_THINKING, "I'm furious at King Tyras for bringing this plague to our lands.").also { stage = END_DIALOGUE }
            }
            8 -> when (stage) {
                0 -> playerl(Chathead.FRIENDLY, "Hello there.").also { stage++ }
                1 -> npcl(Chathead.NEUTRAL, "Do you have a problem traveller?").also { stage++ }
                2 -> playerl(Chathead.NEUTRAL, "No, I just wondered why you're wearing that outfit... Is it fancy dress?").also { stage++ }
                3 -> npcl(Chathead.NEUTRAL, "No! It's for protection.").also { stage++ }
                4 -> playerl(Chathead.NEUTRAL, "Protection from what?").also { stage++ }
                5 -> npcl(Chathead.FRIENDLY, "The plague of course...").also { stage = END_DIALOGUE }
            }
            in 9..16 -> when (stage) {
                0 -> playerl(Chathead.FRIENDLY, "Hello there.").also { stage++ }
                1 -> npcl(Chathead.NEUTRAL, "Can I help you?").also { stage++ }
                2 -> playerl(Chathead.NEUTRAL, "What are you doing?").also { stage++ }
                3 -> npcl(Chathead.NEUTRAL, "I'm guarding the border to West Ardougne. No-one except we mourners can pass through.").also { stage++ }
                4 -> playerl(Chathead.NEUTRAL, "Why?").also { stage++ }
                5 -> npcl(Chathead.FRIENDLY, "The plague of course. We can't risk cross contamination.").also { stage++ }
                6 -> playerl(Chathead.FRIENDLY, "Ok then, see you around.").also { stage++ }
                7 -> npcl(Chathead.FRIENDLY, "Maybe...").also { stage = END_DIALOGUE }
            }
            in 17..100 -> when (stage) {
                0 -> playerl(Chathead.FRIENDLY, "Hello there.").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "I'd stand away from there. That black cross means that house has been touched by the plague.").also { stage = END_DIALOGUE }
            }
            else -> when(stage){
                0 -> playerl(Chathead.FRIENDLY, "Hello.").also { stage++ }
                1 -> npcl(Chathead.HALF_ASKING, "What are you up to?").also { stage++ }
                2 -> playerl(Chathead.NEUTRAL, "Nothing.").also { stage++ }
                3 -> npcl(Chathead.THINKING, "I don't trust you.").also { stage++ }
                4 -> playerl(Chathead.NEUTRAL, "You don't have to.").also { stage++ }
                5 -> npcl(Chathead.ANGRY, "If I find you attempting to cross the wall I'll make sure you never return.").also { stage = END_DIALOGUE }
            }
        }
    }
}
