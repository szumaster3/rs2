package content.global.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Topic
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE

/**
 * Represents the Musician dialogue.
 */
class MusicianDialogue : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            START_DIALOGUE -> showTopics(
                Topic("Who are you?", 1),
                Topic("Can I ask you some questions about resting?", 20),
                Topic("Can I ask you some questions about running?", 40),
                Topic("That's all for now.", 60),
            )
            1 -> npcl("Me? I'm a musician! Let me help you relax: sit down, rest your weary limbs and allow me to wash away the troubles of the day.").also { stage++ }
            2 -> npcl("After a long trek, what could be better than some music to give you the energy to continue?").also { stage++ }
            3 -> npcl("Did you know music has curative properties? Music stimulates the healing humours in your body, so they say.").also { stage++ }
            4 -> playerl("Who says that, then?").also { stage++ }
            5 -> npcl("I was told by a travelling medical practitioner, selling oil extracted from snakes. It's a commonly known fact, so he said.").also { stage++ }
            6 -> npcl("After resting to some music, you will be able to run longer, and your life points will increase noticeably. A panacea, if you will. Ah, the power of music.").also { stage++ }
            7 -> playerl("So, just listening to some music will cure me of all my ills?").also { stage++ }
            8 -> npcl("Well, not quite. Poison, lack of faith, and dismembered limbs are all a bit beyond even the most rousing of harmonies,").also { stage++ }
            9 -> npcl("but I guarantee you will feel refreshed, and better equipped to take on the challenges of the day.").also { stage++ }
            10 -> playerl("Does this cost me anything?").also { stage++ }
            11 -> npcl("Oh, no! My reward is the pleasure I bring to the masses. Just remember me and tell your friends, and that is payment enough. So sit down and enjoy!").also { stage = START_DIALOGUE }

            20 -> showTopics(
                Topic("How does resting work?", 21),
                Topic("What's special about resting by a musician?", 28),
                Topic("Can you summarise the effects for me?", 33),
                Topic("That's all for now.", 60),
            )
            21 -> npcl("Have you ever been on a long journey, and simply wanted to have a rest? When you're running from city to city, it's so easy to run out of breath, don't you find?").also { stage++ }
            22 -> playerl("Yes, I can never run as far as I'd like.").also { stage++ }
            23 -> npcl("Well, you may rest anywhere, simply choose the Rest option on the run buttons.").also { stage++ }
            24 -> npcl("When you are nice and relaxed, you will recharge your run energy more quickly and your life points twice as fast as you would do so normally.").also { stage++ }
            25 -> npcl("Of course, you can't do anything else while you're resting, other than talk.").also { stage++ }
            26 -> playerl("Why not?").also { stage++ }
            27 -> npcl("Well, you wouldn't be resting, now would you? Also, you should know that resting by a musician, has a similar effect but the benefits are greater.").also { stage = 20 }
            28 -> npcl("The effects of resting are enhanced by music. Your run energy will recharge many times the normal rate, and your life points three times as fast.").also { stage++ }
            29 -> npcl("Simply sit down and rest as you would normally, nice and close to the musician. You'll turn to face the musician and hear the music.").also { stage++ }
            30 -> npcl("Like resting anywhere, if you do anything other than talk, you will stop resting.").also { stage = 20 }
            33 -> npcl("Certainly. You can rest anywhere, simply choose the Rest option on the run buttons.").also { stage++ }
            34 -> npcl("Resting anywhere will replenish your run energy more quickly than normal, your life points will replenish twice as fast as well!").also { stage++ }
            35 -> npcl("Resting by a musician will replenish your run energy many times faster than normal, and your life points will also replenish three times as fast.").also { stage = 20 }

            40 -> npcl("Running? Of course! Not that I do much running, I prefer to saunter. But you adventuring types always seem to be in a rush, zipping hither and thither.").also { stage++ }
            41 -> playerl("Why do I need to run anyway?").also { stage++ }
            42 -> npcl("Running is the simplest way to get somewhere quickly. When you run you move twice as fast as you normally would.").also { stage++ }
            43 -> npcl("Also, you don't look like the cowardly type, but most creatures can't run very fast, so if you don't want to fight, you can always run away.").also { stage++ }
            44 -> playerl("Can I keep running forever?").also { stage++ }
            45 -> npcl("No, eventually you'll get tired. When that happens you will stop running, and start walking.").also { stage++ }
            46 -> npcl("It takes a while to get your breath back, but once you've recovered it a little, you can start running again. You recover quickly whilst resting, or more slowly whilst walking.").also { stage++ }
            47 -> npcl("You may start running by clicking once on the Run button, which is the running man icon at the top-right of the minimap.").also { stage++ }
            48 -> npcl("Clicking the Run button a second time will switch you back to walking. It tells you how much run energy you currently have.").also { stage = START_DIALOGUE }

            60 -> npcl("Well, don't forget to have a rest every now and again.").also { stage = END_DIALOGUE }
        }
    }
}
