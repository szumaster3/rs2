package content.region.asgarnia.white_wolf_mountain.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.tools.END_DIALOGUE

/**
 * Represents the Holoy dialogue.
 */
class HoloyDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npcl(Chathead.OLD_DEFAULT, "Oh, hello.").also { stage++ }
            1 -> playerl(Chathead.FRIENDLY, "Hello, what's in those boxes?").also { stage++ }
            2 -> npcl(Chathead.OLD_DEFAULT, "Crossbows, are you interested?").also { stage++ }
            3 -> playerl(Chathead.NEUTRAL, "Maybe, are they any good?").also { stage++ }
            4 -> npcl(Chathead.OLD_DEFAULT, "Are they any good?! They're dwarven engineering at its best!").also { stage++ }
            5 -> showTopics(
                Topic(Chathead.FRIENDLY, "How do I make one for myself?", 6),
                Topic(Chathead.HALF_THINKING, "What about magic logs?", 20),
                Topic(Chathead.FRIENDLY, "What about ammo?", 30),
                Topic(Chathead.NEUTRAL, "Thanks for telling me. Bye!", END_DIALOGUE)
            )
            6 -> npcl(Chathead.OLD_DEFAULT, "Well, firstly you'll need to chop yourself some wood, then use a knife on the wood to whittle out a nice crossbow stock like these here.").also { stage++ }
            7 -> playerl(Chathead.HAPPY, "Wood fletched into stock... check.").also { stage++ }
            8 -> npcl(Chathead.OLD_DEFAULT, "Then get yourself some metal and a hammer and smith yourself some limbs for the bow, mind that you use the right metals and woods though as some wood is too light to use with some metal and vice versa.").also { stage++ }
            9 -> playerl(Chathead.HALF_THINKING, "Which goes with which?").also { stage++ }
            10 -> npcl(Chathead.OLD_DEFAULT, "Wood and Bronze as they're basic materials, Oak and Blurite, Willow and Iron, Steel and Teak, Mithril and Maple, Adamantite and Mahogany and finally Runite and Yew.").also { stage++ }
            11 -> playerl(Chathead.NEUTRAL, "Ok, so I have my stock and a pair of limbs... what now?").also { stage++ }
            12 -> npcl(Chathead.OLD_DEFAULT, "Simply take a hammer and smack the limbs firmly onto the stock. You'll then need a string, only they're not the same as normal bows.").also { stage++ }
            13 -> npcl(Chathead.OLD_DEFAULT, "You'll need to dry some large animal's meat to get sinew, then spin that on a spinning wheel, it's the only thing we've found to be strong enough for a crossbow.").also { stage = 5 }
            20 -> playerl(Chathead.HALF_THINKING, "What about magic logs?").also { stage++ }
            21 -> npcl(Chathead.OLD_DEFAULT, "Well.. I don't rightly know... us dwarves don't work with magic, we prefer gold and rock. Much more stable. I guess you could ask the humans at the rangers guild to see if they can do something but I don't want anything to do with it!").also { stage++ }
            22 -> player(Chathead.HAPPY, "Thanks for telling me. Bye!").also { stage = END_DIALOGUE }
            30 -> playerl(Chathead.HALF_ASKING, "What about ammo?").also { stage++ }
            31 -> npcl(Chathead.OLD_DEFAULT, "You can smith yourself lots of different bolts, don't forget to flight them with feathers like you do arrows though.").also { stage++ }
            32 -> npcl(Chathead.OLD_DEFAULT, "There's also the option of tipping any untipped bolt with gems then enchanting them with runes. This can have some pretty powerful effects.").also { stage++ }
            33 -> playerl(Chathead.SAD, "Oh my poor bank, how will I store all those?!").also { stage++ }
            34 -> npcl(Chathead.OLD_DEFAULT, "Find Hirko in Keldagrim, he also sells crossbow parts and I'm sure he has something you can use to store bolts in.").also { stage++ }
            35 -> player(Chathead.HAPPY, "Thanks for the info.").also { stage = END_DIALOGUE }
        }
    }
}
