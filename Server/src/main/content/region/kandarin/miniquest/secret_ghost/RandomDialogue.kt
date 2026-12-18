package content.region.kandarin.miniquest.secret_ghost

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE

/**
 * Represents the random dialogue of a mysterious ghost in Curse of zaros miniquest.
 */
class RandomDialogue : DialogueFile() {

    private var branch = -1

    override fun handle(componentID: Int, buttonID: Int) {
        if (branch == -1) {
            branch = (0..7).random()
        }

        when (branch) {
            0 -> {
                when (stage) {
                    0 -> { npc(Chathead.NEUTRAL, "Wooo?", "Woooo woo woooooo wooooo woooowooo wooo woooooo woo!"); stage = 1 }
                    1 -> { playerl(Chathead.FRIENDLY, "Yeah, I heard about that, ha-ha-ha!"); stage = 2 }
                    2 -> { npc(Chathead.NEUTRAL, "Woo!", "WOO WOOOOO WOOWOOWOO WOO WOOOOO!"); stage = 3 }
                    3 -> { playerl(Chathead.FRIENDLY, "With a MACKEREL? Ouch!"); stage = 4 }
                    4 -> { npc(Chathead.NEUTRAL, "Wooowoowoooooo....", "Woowoowoo? Woooo, wooowoo wooowooowooo!"); stage = 5 }
                    5 -> { playerl(Chathead.FRIENDLY, "Well, it was fun. Let's do it again sometime."); stage =
                        END_DIALOGUE
                    }
                }
            }
            1 -> {
                when (stage) {
                    0 -> { npc(Chathead.NEUTRAL, "Wooo?", "Woooo woo woooooo wooooo woooowooo wooo woooooo woo!"); stage = 1 }
                    1 -> { playerl(Chathead.FRIENDLY, "Hey, don't think you can talk to me like that!"); stage = 2 }
                    2 -> { npc(Chathead.NEUTRAL, "Woo!", "WOO WOOOOO WOOWOOWOO WOO WOOOOO!"); stage = 3 }
                    3 -> { playerl(Chathead.FRIENDLY, "Are you threatening me?"); stage = 4 }
                    4 -> { npc(Chathead.NEUTRAL, "Wooowoowoooooo....", "Woowoowoo? Woooo, wooowoo wooowooowooo!"); stage = 5 }
                    5 -> { playerl(Chathead.FRIENDLY, "Just because you're already dead, doesn't mean I can't find a way to hurt you ghosty!"); stage =
                        END_DIALOGUE
                    }
                }
            }
            2 -> {
                when (stage) {
                    0 -> { npc(Chathead.NEUTRAL, "Wooo?", "Woooo woo woooooo wooooo woooowooo wooo woooooo woo!"); stage = 1 }
                    1 -> { playerl(Chathead.FRIENDLY, "Why, thank you very much!"); stage = 2 }
                    2 -> { npc(Chathead.NEUTRAL, "Woo!", "WOO WOOOOO WOOWOOWOO WOO WOOOOO!"); stage = 3 }
                    3 -> { playerl(Chathead.FRIENDLY, "I know, but what are you going to do?"); stage = 4 }
                    4 -> { npc(Chathead.NEUTRAL, "Wooowoowoooooo....", "Woowoowoo? Woooo, wooowoo wooowooowooo!"); stage = 5 }
                    5 -> { playerl(Chathead.FRIENDLY, "Well, I guess that's always true in the long run. See you around, weird invisible dead person!"); stage =
                        END_DIALOGUE
                    }
                }
            }
            3 -> {
                when (stage) {
                    0 -> { npc(Chathead.NEUTRAL, "Wooo?", "Woooo woo woooooo wooooo woooowooo wooo woooooo woo!"); stage = 1 }
                    1 -> { playerl(Chathead.FRIENDLY, "We get signal!"); stage = 2 }
                    2 -> { npc(Chathead.NEUTRAL, "Woo!", "WOO WOOOOO WOOWOOWOO WOO WOOOOO!"); stage = 3 }
                    3 -> { playerl(Chathead.FRIENDLY, "Somebody set up us the bomb!"); stage = 4 }
                    4 -> { npc(Chathead.NEUTRAL, "Wooowoowoooooo....", "Woowoowoo? Woooo, wooowoo wooowooowooo!"); stage = 5 }
                    5 -> { playerl(Chathead.FRIENDLY, "You have no chance to survive make your time."); stage = 6 }
                    6 -> { npcl(Chathead.NEUTRAL, "Woo?"); stage = 7 }
                    7 -> { playerl(Chathead.FRIENDLY, "All your base are belong to us."); stage = END_DIALOGUE
                    }
                }
            }
            4 -> {
                when (stage) {
                    0 -> npc(Chathead.NEUTRAL, "Wooo?", "Woooo woo woooooo wooooo woooowooo wooo woooooo woo!").also { stage = 1 }
                    1 -> playerl(Chathead.FRIENDLY, "No, I've never been there in my life and CERTAINLY didn't steal anything when I was!").also { stage = 2 }
                    2 -> npc(Chathead.NEUTRAL, "Woo!", "WOO WOOOOO WOOWOOWOO WOO WOOOOO!").also { stage = 3 }
                    3 -> playerl(Chathead.FRIENDLY, "Are you calling me a liar?!?! I have never stolen a thing... Or cakes. Or fur. Repeatedly.").also { stage = 4 }
                    4 -> npc(Chathead.NEUTRAL, "Wooowoowoooooo....", "Woowoowoo? Woooo, wooowoo wooowooowooo!").also { stage = 5 }
                    5 -> playerl(Chathead.FRIENDLY, "Well if you are going to take that attitude, then I have nothing further to say.").also { stage =
                        END_DIALOGUE
                    }
                }
            }
            5 -> {
                when (stage) {
                    0 -> npc(Chathead.NEUTRAL, "Wooo?", "Woooo woo woooooo wooooo woooowooo wooo woooooo woo!").also { stage = 1 }
                    1 -> playerl(Chathead.FRIENDLY, "Yeah, I don't want to brag, but seriously: I am SOOOO rich....").also { stage = 2 }
                    2 -> npc(Chathead.NEUTRAL, "Woo!", "WOO WOOOOO WOOWOOWOO WOO WOOOOO!").also { stage = 3 }
                    3 -> playerl(Chathead.FRIENDLY, "Sometimes I just like to open my bank and look at my stuff...").also { stage = 4 }
                    4 -> npc(Chathead.NEUTRAL, "Wooowoowoooooo....", "Woowoowoo? Woooo, wooowoo wooowooowooo!").also { stage = 5 }
                    5 -> playerl(Chathead.FRIENDLY, "Well, us rich alive people don't want to waste time with you dead ones!").also { stage = 6 }
                    6 -> playerl(Chathead.FRIENDLY, "See ya around ghosty!").also { stage = END_DIALOGUE }
                }
            }
            6 -> {
                when (stage) {
                    0 -> npc(Chathead.NEUTRAL, "Wooo?", "Woooo woo woooooo wooooo woooowooo wooo woooooo woo!").also { stage = 1 }
                    1 -> playerl(Chathead.FRIENDLY, "You don't say?").also { stage = 2 }
                    2 -> npc(Chathead.NEUTRAL, "Woo!", "WOO WOOOOO WOOWOOWOO WOO WOOOOO!").also { stage = 3 }
                    3 -> playerl(Chathead.FRIENDLY, "You don't say!").also { stage = 4 }
                    4 -> npc(Chathead.NEUTRAL, "Wooowoowoooooo....", "Woowoowoo? Woooo, wooowoo wooowooowooo!").also { stage = 5 }
                    5 -> playerl(Chathead.FRIENDLY, "Well, I guess you didn't say.").also { stage = END_DIALOGUE }
                }
            }
            7 -> {
                when (stage) {
                    0 -> npc(Chathead.NEUTRAL, "Wooo?", "Woooo woo woooooo wooooo woooowooo wooo woooooo woo!").also { stage = 1 }
                    1 -> playerl(Chathead.FRIENDLY, "Yeah it's not bad, but I prefer cooked chicken.").also { stage = 2 }
                    2 -> npc(Chathead.NEUTRAL, "Woo!", "WOO WOOOOO WOOWOOWOO WOO WOOOOO!").also { stage = 3 }
                    3 -> playerl(Chathead.FRIENDLY, "Maybe, but nothing beats a home cooked pie! Man, I love pie!").also { stage = 4 }
                    4 -> npc(Chathead.NEUTRAL, "Wooowoowoooooo....", "Woowoowoo? Woooo, wooowoo wooowooowooo!").also { stage = 5 }
                    5 -> playerl(Chathead.FRIENDLY, "You don't say? I never knew that. Well, I must be going, see you around.").also { stage =
                        END_DIALOGUE
                    }
                }
            }
        }
    }
}

/**
 * Represents the [WrongLocationDialogue].
 */
class WrongLocationDialogue : DialogueFile() {

    private var branch = -1

    override fun handle(componentID: Int, buttonID: Int) {
        if (branch == -1) {
            branch = (0..7).random()
        }
        when (branch) {
            0 -> when (stage) {
                0 -> {
                    playerl(Chathead.FRIENDLY, "Hello there.")
                    stage = 1
                }
                1 -> {
                    npcl(Chathead.NEUTRAL, "Mortal... Take heed of my example, and waste not your life, lest you may suffer the same fate as myself...")
                    stage = 2
                }
                2 -> {
                    playerl(Chathead.FRIENDLY, "Huh? You mean someone did this to you?")
                    stage = 3
                }
                3 -> {
                    npcl(Chathead.NEUTRAL, "You have ascertained the truth in my words...")
                    stage = 4
                }
                4 -> {
                    playerl(Chathead.FRIENDLY, "So who did it to you? And why?")
                    stage = 5
                }
                5 -> {
                    npcl(Chathead.NEUTRAL, "Events of moons past, I remember not clearly...")
                    stage = 6
                }
                6 -> {
                    playerl(Chathead.FRIENDLY, "Fine help you are then.")
                    stage = END_DIALOGUE
                }
            }
            1 -> when (stage) {
                0 -> {
                    playerl(Chathead.FRIENDLY, "Hello there.")
                    stage = 1
                }
                1 -> {
                    npcl(Chathead.NEUTRAL, "Hello.")
                    stage = 2
                }
                2 -> {
                    playerl(Chathead.FRIENDLY, "So you're a ghost, huh?")
                    stage = 3
                }
                3 -> {
                    npcl(Chathead.NEUTRAL, "Apparently.")
                    stage = 4
                }
                4 -> {
                    playerl(Chathead.FRIENDLY, "In which case I only have one thing to say to you:")
                    stage = 5
                }
                5 -> {
                    player(Chathead.FRIENDLY, "Woooo! Woowooooowoo,", "wooo WOOOOOOOOOOO woowoo woowoowoo woo!")
                    stage = 6
                }
                6 -> {
                    npcl(Chathead.NEUTRAL, "...what?")
                    stage = 7
                }
                7 -> {
                    playerl(Chathead.FRIENDLY, "Guess you don't have the amulet of humanspeak, huh?")
                    stage = 8
                }
                8 -> {
                    npcl(Chathead.NEUTRAL, "...huh?")
                    stage = 9
                }
                9 -> {
                    player(Chathead.FRIENDLY, "Yeah, that's right.", "WOO! WOOOWOOO WOO WOOOOWOO!", "Got no comeback for that, have you?")
                    stage = 10
                }
                10 -> {
                    npcl(Chathead.NEUTRAL, "You are very strange...")
                    stage = END_DIALOGUE
                }
            }
            2 -> when (stage) {
                0 -> {
                    playerl(Chathead.FRIENDLY, "Hello there.")
                    stage = 1
                }
                1 -> {
                    npcl(Chathead.NEUTRAL, "Please... Leave me to my fate. I have been here so long that I scarce remember aught else...")
                    stage = 2
                }
                2 -> {
                    playerl(Chathead.FRIENDLY, "Uh.... huh.")
                    stage = END_DIALOGUE
                }
            }
            3 -> when (stage) {
                0 -> {
                    playerl(Chathead.FRIENDLY, "Hello there.")
                    stage = 1
                }
                1 -> {
                    npcl(Chathead.NEUTRAL, "You can see me?")
                    stage = 2
                }
                2 -> {
                    playerl(Chathead.FRIENDLY, "Uh... yes?")
                    stage = 3
                }
                3 -> {
                    npcl(Chathead.NEUTRAL, "And you understand my words?")
                    stage = 4
                }
                4 -> {
                    playerl(Chathead.FRIENDLY, "Well, most of them...")
                    stage = 5
                }
                5 -> {
                    npcl(Chathead.NEUTRAL, "This is incredible! How can such a thing have come to pass?")
                    stage = 6
                }
                6 -> {
                    playerl(Chathead.FRIENDLY, "What can I say? I'm a professional.")
                    stage = END_DIALOGUE
                }
            }
            4 -> when (stage) {
                0 -> {
                    playerl(Chathead.FRIENDLY, "Hello there.")
                    stage = 1
                }
                1 -> {
                    npcl(Chathead.NEUTRAL, "Hello back at you.")
                    stage = 2
                }
                2 -> {
                    playerl(Chathead.FRIENDLY, "So what's a nice ghost like you doing in a place like this?")
                    stage = 3
                }
                3 -> {
                    npcl(Chathead.NEUTRAL, "I suppose you think that's funny?")
                    stage = 4
                }
                4 -> {
                    playerl(Chathead.FRIENDLY, "Well... Mildly amusing I guess.")
                    stage = 5
                }
                5 -> {
                    npcl(Chathead.NEUTRAL, "I don't think I want to talk to you anymore.")
                    stage = END_DIALOGUE
                }
            }
            5 -> when (stage) {
                0 -> {
                    playerl(Chathead.FRIENDLY, "Hello there.")
                    stage = 1
                }
                1 -> {
                    npcl(Chathead.NEUTRAL, "Hello stranger.")
                    stage = 2
                }
                2 -> {
                    player(Chathead.FRIENDLY, "Soooo....", "Invisible ghost haunting the same place for", "thousands of years, huh?")
                    stage = 3
                }
                3 -> {
                    playerl(Chathead.FRIENDLY, "That's got to be a pretty rubbish way to spend your life. Er, death.")
                    stage = 4
                }
                4 -> {
                    npcl(Chathead.NEUTRAL, "You have no idea...")
                    stage = 5
                }
                5 -> {
                    playerl(Chathead.FRIENDLY, "Well, bad luck and all that. See ya around!")
                    stage = END_DIALOGUE
                }
            }
            6 -> when (stage) {
                0 -> {
                    playerl(Chathead.FRIENDLY, "Hello there.")
                    stage = 1
                }
                1 -> {
                    npcl(Chathead.NEUTRAL, "Hello stranger. It is rare indeed that I meet one who can see my presence, let alone one who can understand my words.")
                    stage = 2
                }
                2 -> {
                    player(Chathead.FRIENDLY, "Soooo....", "Is it fun being a ghost?")
                    stage = 3
                }
                3 -> {
                    npcl(Chathead.NEUTRAL, "Does it look like fun to you?")
                    stage = 4
                }
                4 -> {
                    playerl(Chathead.FRIENDLY, "Erm... Well, yes actually.")
                    stage = 5
                }
                5 -> {
                    npcl(Chathead.NEUTRAL, "Then you are a fool, and I will waste no more words upon you.")
                    stage = 6
                }
                6 -> {
                    playerl(Chathead.FRIENDLY, "What, not even 'goodbye'?")
                    stage = 7
                }
                7 -> {
                    npcl(Chathead.NEUTRAL, " ")
                    stage = 8
                }
                8 -> {
                    playerl(Chathead.FRIENDLY, "Sheesh, what a grouch. You'd think you'd have more of a sense of humour being dead and all.")
                    stage = END_DIALOGUE
                }
            }
            7 -> when (stage) {
                0 -> {
                    playerl(Chathead.FRIENDLY, "Hello there.")
                    stage = 1
                }
                1 -> {
                    npc(Chathead.NEUTRAL, "The endless tragedy of fate...", "Why must you torment me so?")
                    stage = 2
                }
                2 -> {
                    playerl(Chathead.FRIENDLY, "Alright, alright, calm down, calm down. All I said was 'hello'!")
                    stage = END_DIALOGUE
                }
            }
        }
    }
}