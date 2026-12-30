package content.region.kharidian_desert.al_kharid.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.tools.END_DIALOGUE

/**
 * Represents the Ali The Smith dialogue.
 * @author qmqz
 */
class AliTheSmithDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> playerl(Chathead.FRIENDLY, "Hello there!").also { stage++ }
            1 -> npcl(Chathead.FRIENDLY, "You seem rather cheerful. Is there anything you're after?").also { stage++ }
            2 -> showTopics(
                Topic("What can you tell me about Al Kharid?",10),
                Topic("So, what do you do here?", 20),
                Topic("I hear you work for Ali Morrisane...", 30),
                Topic("I hear you've been threatening the other shopkeepers.", 40),
            )
            10 -> npcl(Chathead.FRIENDLY, "Well, it's hot and full of sand.").also { stage++ }
            11 -> playerl(Chathead.ASKING, "Anything else?").also { stage++ }
            12 -> npcl(Chathead.FRIENDLY, "Don't ask me, I'm not from around here.").also { stage++ }
            13 -> playerl(Chathead.HALF_ASKING, "So where are you from?").also { stage++ }
            14 -> npcl(Chathead.HALF_GUILTY, "A town to the south of the Shantay Pass, called Pollnivneach.").also { stage = 2 }
            20 -> npcl(Chathead.SAD, "Not very much, at the moment. I came from further south to set up a smithy here...").also { stage++ }
            21 -> npcl(Chathead.SAD, "...but we still haven't set up the shops, so we have no customers yet.").also { stage = 2 }
            30 -> npcl(Chathead.FRIENDLY, "Yes, he's the one who persuaded us to come here.").also { stage++ }
            31 -> npcl(Chathead.HALF_GUILTY, "He said we'd have lots of customers once we set up our shops, and all he asks for is a cut of the profits.").also { stage++ }
            32 -> playerl(Chathead.ASKING, "Maybe I should talk to him...").also { stage++ }
            33 -> npcl(Chathead.FRIENDLY, "Of course. He's always happy to talk to possible business partners.").also { stage = 2 }
            40 -> npcl(Chathead.SUSPICIOUS, "What? Who's spreading that rumour?").also { stage++ }
            41 -> playerl(Chathead.THINKING, "Well, one of the shopkeepers told me a man with a large hammer came to threaten them.").also { stage++ }
            42 -> npcl(Chathead.SUSPICIOUS, "Don't pay any attention to those people.").also { stage++ }
            43 -> npcl(Chathead.LAUGH, "They're just worried that they'll lose money when we open our shops.").also { stage = END_DIALOGUE }
        }
    }
}
