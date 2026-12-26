package content.region.misthalin.lumbridge.dialogue

import core.api.openNpcShop
import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.game.dialogue.Topic
import core.tools.START_DIALOGUE

/**
 * Represents the Hank dialogue.
 */
class HankDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            START_DIALOGUE -> npcl(Chathead.SAD, "Look at all this mess. Turfed out by Saradomin of all things.").also { stage++ }
            1 -> showTopics(
                Topic(Chathead.HALF_ASKING, "What happened to your shop?", 2),
                Topic(Chathead.HALF_ASKING, "By Saradomin?", 12),
                Topic(Chathead.HALF_ASKING, "Have you got any supplies left?", 15),
            )
            2 -> npcl(Chathead.NEUTRAL, "I was minding my shop as usual, selling bait and buying fish, nothing special, and there was this almighty noise and the ground began to shake.").also { stage++ }
            3 -> npcl(Chathead.NEUTRAL, "I run outside just in time to see poor Explorer Jack run out of his house too, and it practically caved in behind him!").also { stage++ }
            4 -> npcl(Chathead.NEUTRAL, "Course, the old fellow was a bit shocked, to say the least! Fair shook up he was. I helped him up as best I could with the ground moving like it was.").also { stage++ }
            5 -> npcl(Chathead.ANNOYED, "It was chaos! Soldiers running everywhere, as even the castle walls fell! Anyway, I was lucky, in a way...").also { stage++ }
            6 -> npcl(Chathead.ANNOYED, "Lucky? Your house is a ruin!").also { stage++ }
            7 -> npcl(Chathead.NEUTRAL, "Aye, it is, but it fell down while I was helpin jack back to his feet. Had I not helped, I'd have been caught inside, and I wouldn't have fancied my chances!").also { stage++ }
            8 -> npcl(Chathead.NEUTRAL, "I salvaged some supplies from the wreckage, so I can still buy and sell fishing supplies if you need anything?").also { stage++ }
            9 -> showTopics(
                Topic(Chathead.FRIENDLY, "Yes, please.", 10),
                Topic(Chathead.NEUTRAL, "No thanks!", 11)
            )
            10 -> {
                end()
                openNpcShop(player!!, npc!!.id)
            }
            11 -> end()
            12 -> npcl(Chathead.HALF_THINKING, "Have you not seen the camp just behind where my shop was? Saradomin himself is in that camp, locked in a battle with Zamorak.").also { stage++ }
            13 -> npcl(Chathead.ANNOYED, "It's not good for business, all this fighting!").also { stage++ }
            14 -> playerl(Chathead.HALF_ASKING, "Can I see what you have?").also { stage = 10 }
            15 -> npcl(Chathead.FRIENDLY, "Yes, I salvaged some supplies from the wreckage, so I can still buy and sell fishing supplies.").also { stage = 10 }
        }
    }
}