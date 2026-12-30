package content.region.kharidian_desert.pollnivneach.dialogue

import content.data.Quests

import core.api.getQuestStage
import core.api.openNpcShop
import core.game.dialogue.*
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Ali The Barman dialogue.
 */
class AliTheBarmanDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> player("Hello there.").also { stage++ }
            1 -> npc("Good day. Can I help you with anything?").also { stage++ }
            2 -> showTopics(
                Topic("Yes, I'd like a drink please.", 3),
                Topic("What's going on in town?", 4),
                IfTopic("I'm looking for Ali from Pollnivneach.", 10, getQuestStage(player!!, Quests.THE_FEUD.questName) >= 10),
                Topic("The 'Asp and Snake'? What a strange name for a bar.", 18)
            )
            3 -> end().also { openNpcShop(player!!, NPCs.ALI_THE_BARMAN_1864) }
            4 -> npcl(Chathead.FRIENDLY, "Nothing much really, the same as you would expect of any border town on the edge of the desert.").also { stage++ }
            5 -> playerl(Chathead.FRIENDLY, "So can you tell me anything about those two gangs in the town?").also { stage++ }
            6 -> npcl(Chathead.FRIENDLY, "Nothing much to say really about them. They're all paying customers so I won't rock the boat if you don't mind.").also { stage++ }
            7 -> npcl(Chathead.FRIENDLY, "Is there anything else I can help you with?").also { stage++ }
            8 -> options("No thanks I'm ok.", "Yes, I'd like to talk about something else.").also { stage++ }
            9 -> when (buttonID) {
                1 -> playerl(Chathead.FRIENDLY, "No thanks I'm ok. Thanks for your time.").also { stage = END_DIALOGUE }
                2 -> playerl(Chathead.FRIENDLY, "Yes, I'd like to talk about something else.").also { stage = 2 }
            }
            10 -> npcl(Chathead.FRIENDLY, "Could you be a little more specific? I'm sure there's more than one Ali from Pollnivneach.").also { stage++ }
            11 -> playerl(Chathead.FRIENDLY, "The Ali I'm looking for has an uncle called Ali.").also { stage++ }
            12 -> npcl(Chathead.FRIENDLY, "What can you tell me about his uncle?").also { stage++ }
            13 -> playerl(Chathead.FRIENDLY, "Well he has a stall in the Bazaar in Al Kharid, does that help?").also { stage++ }
            14 -> npcl(Chathead.FRIENDLY, "Um... no.").also { stage++ }
            15 -> playerl(Chathead.FRIENDLY, "Well do you know if anyone here might know who I'm looking for?").also { stage++ }
            16 -> npcl(Chathead.FRIENDLY, "That's a difficult question to answer. It doesn't seem like you really know who you're looking for, but you should ask around town.").also { stage++ }
            17 -> npcl(Chathead.FRIENDLY, "Is there anything else I can help you with?").also { stage = 2 }
            18 -> npcl(Chathead.HALF_ASKING, "I know what you're thinking, asps are a type of snake, right?").also { stage++ }
            19 -> npcl(Chathead.HALF_ASKING, "I admit it is a little confusing, but neither 'The Asp' nor 'The Snake' have quite the same ring to them.").also { stage++ }
            20 -> player("I get your point. I quite like the name.").also { stage = END_DIALOGUE }
        }
    }
}
