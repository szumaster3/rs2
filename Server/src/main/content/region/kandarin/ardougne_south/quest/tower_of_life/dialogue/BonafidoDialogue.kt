package content.region.kandarin.ardougne_south.quest.tower_of_life.dialogue

import content.data.Quests

import content.data.GameAttributes
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.game.world.GameWorld
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Bonafido dialogue.
 */
@Initializable
class BonafidoDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(componentID: Int, buttonID: Int): Boolean {
        when (getQuestStage(player!!, Quests.TOWER_OF_LIFE.questName)) {
            0 -> when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hi there.").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "A'up, babe, how's it goin'?").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "Not bad, thank you. What are you building here?").also { stage++ }
                3 -> npcl(Chathead.FRIENDLY, "Nowt at moment. We're on strike!").also { stage++ }
                4 -> playerl(Chathead.FRIENDLY, "You're on strike? Whatever for?").also { stage++ }
                5 -> npcl(Chathead.FRIENDLY, "Those strange alchemists are up ta somefin', best go ta one ov 'em.").also { stage++ }
                6 -> playerl(Chathead.FRIENDLY, "Oh, okay.").also { stage = END_DIALOGUE }
            }

            1 -> when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Are you Bonafido by any chance?").also { stage++ }
                1  -> npcl(Chathead.FRIENDLY, "That I am, babe.").also { stage++ }
                2  -> npcl(Chathead.FRIENDLY, "How can I be of assistance?").also { stage++ }
                3  -> playerl(Chathead.FRIENDLY, "Well, I've just spoken with Effigy about this tower. He tells me he hired you to work but you're on strike. Something about an extended tea break?").also { stage++ }
                4  -> npcl(Chathead.FRIENDLY, "Extended cup o' char? E's got it all wrong, babe. We know those alchemi-whatsits are up ta somefin' weird in building this tower, wot wiv all the machinery, and until we get some answers we're not moving a muscle.").also { stage++ }
                5  -> playerl(Chathead.FRIENDLY, "Well, he wanted me to do something about it.").also { stage++ }
                6  -> playerl(Chathead.FRIENDLY, "Is there no way I can convince you to continue?").also { stage++ }
                7  -> npcl(Chathead.FRIENDLY, "Sorry, babe.").also { stage++ }
                8  -> playerl(Chathead.FRIENDLY, "Well, can I at least have a look inside the tower?").also { stage++ }
                9  -> npcl(Chathead.FRIENDLY, "Only builders are allowed in there, like. You don't look much ov a builder to me.").also { stage++ }
                10 -> playerl(Chathead.FRIENDLY, "I take offence at that! Give me a chance; you may be surprised").also { stage++ }
                11 -> npcl(Chathead.FRIENDLY, "Okay. Come on me kitted out likea  builder - hard hat, some boots, scruffy trousers and shirt - and I'll let ya try out ta be one ov us.").also { stage++ }
                12 -> playerl(Chathead.FRIENDLY, "Count me in!").also { stage++ }
                13 -> {
                    end()
                    setQuestStage(player, Quests.TOWER_OF_LIFE.questName, 2)
                    setAttribute(player, GameAttributes.TOL_BUILDER_COSTUME, 0)
                }
            }

            3 -> if (hasAnItem(player, Items.BUILDERS_SHIRT_10863, Items.BUILDERS_TROUSERS_10864, Items.BUILDERS_BOOTS_10865).container != null) {
                when (stage) {
                    START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hey, Bonafido.").also {
                        sendMessage(player, "You whistle for attention.")
                        stage++
                    }

                    1  -> npcl(Chathead.FRIENDLY, "Well, if it ain't ol' skinny bones.").also { stage++ }
                    2  -> playerl(Chathead.FRIENDLY, "So...").also { stage++ }
                    3  -> playerl(Chathead.FRIENDLY, "How do I look?").also { stage++ }
                    4  -> npcl(Chathead.FRIENDLY, "Like a builder frew and frew... Good job, babe! Nah, it's time to test yur skills.").also { stage++ }
                    5  -> playerl(Chathead.FRIENDLY, "Okay, what do you want me to build?").also { stage++ }
                    6  -> npcl(Chathead.FRIENDLY, "Build?").also { stage++ }
                    7  -> npcl(Chathead.FRIENDLY, "Hahaha, don't be a plonka!").also { stage++ }
                    8  -> npcl(Chathead.FRIENDLY, "It's not building skills that makes a true builder, you have to have the right mental attitude, yeah?").also { stage++ }
                    9  -> npcl(Chathead.FRIENDLY, "Let me see...").also { stage++ }
                    10 -> npcl(Chathead.FRIENDLY, "You've plenty of work to do, but you need a drink fast - what do you go for?").also { stage++ }
                    11 -> options("Orange juice", "Tea", "Bottle of wine").also { stage++ }
                    12 -> when (buttonID) {
                        1 -> playerl(Chathead.FRIENDLY, "Orange juice").also { stage++ }
                        2 -> playerl(Chathead.FRIENDLY, "Tea").also { stage = 15 }
                        3 -> playerl(Chathead.FRIENDLY, "Bottle of wine").also { stage = 14 }
                    }
                    13 -> npcl(Chathead.FRIENDLY, "What are you? A healthy builder? Of course, not juice!").also { stage = END_DIALOGUE }
                    14 -> npcl(Chathead.FRIENDLY, "Ooh, got '" + (if (player.isMale) "MISTER" else "MISS") + " Fancy Pants' here and " + (if (player.isMale) "HIS" else "HER") + " posh wine. You're no builder.").also { stage = END_DIALOGUE }
                    15 -> npcl(Chathead.FRIENDLY, "Bingo! Ain't nufin' betta.").also { stage++ }
                    16 -> npcl(Chathead.FRIENDLY, "Now, let's hear you whistle!").also { stage++ }
                    17 -> options("Do a little dance and whistle as loud as you can", "Whistle a pretty tune", "Whiste for attention").also { stage++ }
                    18 -> when (buttonID) {
                        1 -> playerl(Chathead.FRIENDLY, "Do a little dance and whistle as loud as you can").also { stage++ }
                        2 -> playerl(Chathead.FRIENDLY, "Whistle a pretty tune").also { stage = 20 }
                        3 -> playerl(Chathead.FRIENDLY, "Whiste for attention").also { stage = 24 }
                    }
                    19 -> npcl(Chathead.FRIENDLY, "What on " + GameWorld.settings!!.name + " are you doing? Get out of my sight.").also { stage = END_DIALOGUE }
                    20 -> npcl(Chathead.FRIENDLY, "You know, you have quite a talent there.").also { stage++ }
                    21 -> playerl(Chathead.FRIENDLY, "Why thank you. Do you think I have what it takes to become a famous whistler?").also { stage++ }
                    22 -> npcl(Chathead.FRIENDLY, "No.").also { stage++ }
                    23 -> playerl(Chathead.FRIENDLY, "Oh.").also { stage = END_DIALOGUE }
                    24 -> npcl(Chathead.FRIENDLY, "Wahey! Nice on. Next question.").also { stage++ }
                    25 -> npcl(Chathead.FRIENDLY, "What's a good sign that you need to replace your trousers?").also { stage++ }
                    26 -> options("Your legs are getting a bit cold", "They're ripped and full of holes", "The colour is starting to fade").also { stage++ }
                    27 -> when (buttonID) {
                        1 -> playerl(Chathead.FRIENDLY, "Your legs are getting a bit cold").also { stage = 30 }
                        2 -> playerl(Chathead.FRIENDLY, "They're ripped and full of holes").also { stage++ }
                        3 -> playerl(Chathead.FRIENDLY, "The colour is starting to fade").also { stage = 29 }
                    }
                    28 -> npcl(Chathead.FRIENDLY, "No, no, no. That's the only way they should be!").also { stage = END_DIALOGUE }
                    29 -> npcl(Chathead.FRIENDLY, "Oh no, mate, you're really not getting the hang of this are you?").also { stage = END_DIALOGUE }
                    30 -> npcl(Chathead.FRIENDLY, "Exactamondo! Glad to see you are thinking like a builder.").also { stage++ }
                    31 -> playerl(Chathead.FRIENDLY, "I am?").also { stage++ }
                    32 -> npcl(Chathead.FRIENDLY, "Yes, obviously if your legs are cold, you lost your trousers altogether!").also { stage++ }
                    33 -> playerl(Chathead.FRIENDLY, "That's just what I was thinking.").also { stage++ }
                    34 -> npcl(Chathead.FRIENDLY, "Now the last question - what do you do if you cut your finger?").also { stage++ }
                    35 -> options("Cry", "Carry on, it'll fix itself", "Fetch a plaster and ointment").also { stage++ }
                    36 -> when (buttonID) {
                        1 -> playerl(Chathead.FRIENDLY, "Cry").also { stage = 37 }
                        2 -> playerl(Chathead.FRIENDLY, "Carry on, it'll fix itself").also { stage = 39 }
                        3 -> playerl(Chathead.FRIENDLY, "Fetch a plaster and ointment").also { stage = 38 }
                    }
                    37 -> npcl(Chathead.FRIENDLY, "When was the last time you saw a builder cry?").also { stage = END_DIALOGUE }
                    38 -> npcl(Chathead.FRIENDLY, "Look, let me give you a bit of advice. If you want to look weak, that's the best way to go.").also { stage = END_DIALOGUE }
                    39 -> npcl(Chathead.FRIENDLY, "Yep, that's the one!").also { stage++ }
                    40 -> playerl(Chathead.FRIENDLY, "Suppose it could get infected then, but that'll just impress the lads all the more.").also { stage++ }
                    41 -> npcl(Chathead.FRIENDLY, "Exactly, you're gettin the hang of this quickly!").also { stage++ }
                    42 -> npcl(Chathead.FRIENDLY, "Cosmic! I canna see no reason why ya can't go in t'tower now. But be careful, there be some precarious situations in there.").also { stage++ }
                    43 -> playerl(Chathead.FRIENDLY, "So, what's left to build?").also { stage++ }
                    44 -> npcl(Chathead.FRIENDLY, "Well, there's a pipe system, a pressure machine, and a strange cage up at the top that needs finishing off. The alchemists couldn't explain what they were for.").also { stage++ }
                    45 -> playerl(Chathead.FRIENDLY, "Thanks!").also { stage = END_DIALOGUE }
                }
            } else {
                if (getAttribute(player, GameAttributes.TOL_TOWER_ACCESS, 0) == 1) {
                    when (stage) {
                        0 -> playerl(Chathead.FRIENDLY, "Hi again Bonafido.").also { stage++ }
                        1 -> npcl(Chathead.FRIENDLY, "Hi, ${player.username} the Builder'! Been into the tower yet?").also { stage++ }
                        2 -> playerl(Chathead.FRIENDLY, "Not yet. I'll go when I'm ready. I'm taking my time, may have a quick cup of tea first.").also { stage++ }
                        3 -> npcl(Chathead.FRIENDLY, "Hahaha.").also { stage = END_DIALOGUE }
                    }
                } else {
                    when (stage) {
                        0 -> playerl(Chathead.FRIENDLY, "Heya, Bona. I had a look at the building. There's some complex machinery in there! Going to cost someone.").also { stage++ }
                        1 -> npcl(Chathead.FRIENDLY, "Yep, told ya so. Any idea what those alchemists are up ta?").also { stage++ }
                        2 -> playerl(Chathead.FRIENDLY, "Well, I agree now they're up to something. The question is what...? I don't think we're going to find out much from the alchemists, though.").also { stage++ }
                        3 -> npcl(Chathead.FRIENDLY, "So what are you going to do?").also { stage++ }
                        4 -> playerl(Chathead.FRIENDLY, "I shall see if I can't fix it up and see for myself what is going on. Should be able to get a good reward from them. But don't worry, I'll make sure your efforts don't go unpaid.").also { stage++ }
                        5 -> npcl(Chathead.FRIENDLY, "You're a star among builders, darling!").also { stage = END_DIALOGUE }
                    }
                }
            }

            5 -> when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "I'm really getting annoyed with those alchemists.").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "Why?").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "Well, I completed the tower and I still have no idea what it does, and then as soon as I tell Effigy of my hard work, he doesn't say one word of thanks and legs it off into the tower!").also { stage++ }
                3 -> npcl(Chathead.FRIENDLY, "Well, I'll be a rabbit in da eyes of a fox. Best ya chase after 'im then and get us our dosh! Don't you do a runner, now!").also { stage++ }
                4 -> playerl(Chathead.FRIENDLY, "Don't worry, I'm not about to let Effigy get away with treating us builders like this!").also { stage = END_DIALOGUE }
            }

            6 -> if (getAttribute(player, GameAttributes.TOL_CUTSCENE, false)) {
                when (stage) {
                    START_DIALOGUE -> playerl(Chathead.FRIENDLY, "You won't BELIEVE what I just saw!").also { stage++ }
                    1 -> npcl(Chathead.FRIENDLY, "What? What?").also { stage++ }
                    2 -> playerl(Chathead.FRIENDLY, "That tower is...a tower of life! I just witnessed with my very own eyes the creation of a homunculus.").also { stage++ }
                    3 -> npcl(Chathead.FRIENDLY, "A homanque-what?").also { stage++ }
                    4 -> playerl(Chathead.FRIENDLY, "Homunculus! They have found a way of creating life itself, but the creature they have made is not a happy being.").also { stage++ }
                    5 -> npcl(Chathead.FRIENDLY, "And our money?").also { stage++ }
                    6 -> playerl(Chathead.FRIENDLY, "Are you listening at all? This creature is very dangerous. It needs to be stopped. And fast!").also { stage++ }
                    7 -> npcl(Chathead.FRIENDLY, "I'm glad you've got the money sorted.").also { stage = END_DIALOGUE }
                }
            }

            8 -> when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hi, Bonafido.").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "Hi. How's the tower?").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "Finished, really.").also { stage++ }
                3 -> npcl(Chathead.FRIENDLY, "Looks like we're out of a job then.").also { stage++ }
                4 -> playerl(Chathead.FRIENDLY, "Oh, I wouldn't worry about it. There are frequently new buildings required around " + GameWorld.settings!!.name + ". I'm sure your services will be called upon again.").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.BONAFIDO_5580)
}
