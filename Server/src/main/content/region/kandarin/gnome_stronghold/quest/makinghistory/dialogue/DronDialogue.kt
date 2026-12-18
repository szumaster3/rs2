package content.region.kandarin.gnome_stronghold.quest.makinghistory.dialogue

import content.data.Quests

import content.region.kandarin.gnome_stronghold.quest.makinghistory.MHUtils
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Dron dialogue.
 * @author qmqz
 */
@Initializable
class DronDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        val questStage = getQuestStage(player, Quests.MAKING_HISTORY.questName)
        val dronProgress = getVarbit(player, MHUtils.DRON_PROGRESS)

        when {
            questStage in 1..98 && dronProgress == 3 -> {
                playerl(Chathead.FRIENDLY, "I need to talk to you.").also { stage = 1 }
            }

            dronProgress == 4 -> {
                npcl(Chathead.FRIENDLY, "You have your answers, now go away!").also { stage = END_DIALOGUE }
            }

            else -> {
                end()
                sendMessage(player, "Dron seems too busy to talk.")
            }
        }

        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            1 -> npcl(Chathead.HALF_ASKING, "Why should I?").also { stage++ }
            2 -> options("Erm, sorry. I don't mean to cause offence...", "Please don't hurt me.", "I'm after important answers.").also { stage++ }

            3 -> when (buttonId) {
                1 -> playerl(Chathead.HALF_GUILTY, "Erm, sorry. I don't mean to cause offence...").also { stage = 5 }
                2 -> playerl(Chathead.SCARED, "Please don't hurt me.").also { stage = END_DIALOGUE }
                3 -> playerl(Chathead.NEUTRAL, "I'm after important answers.").also { stage = 6 }
            }

            4 -> when ((1..2).random()) {
                1 -> npcl(Chathead.ANGRY, "Wrong, wrong, wrong!").also { stage = END_DIALOGUE }
                2 -> npcl(Chathead.ANGRY, "You know nothing!").also { stage = END_DIALOGUE }
            }

            5 -> when ((1..2).random()) {
                1 -> npcl(Chathead.ANGRY, "Don't waste my time!").also { stage = END_DIALOGUE }
                2 -> npcl(Chathead.ANGRY, "Leave me alone!").also { stage = END_DIALOGUE }
            }

            6 -> npcl(Chathead.HALF_ASKING, "But how do you know me?").also { stage++ }
            7 -> options("I just talked to your brother.", "Why, you're the famous warrior Dron!").also { stage++ }
            8 -> when (buttonId) {
                1 -> playerl(Chathead.NEUTRAL, "I just talked to your brother.").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "Why, you're the famous warrior Dron!").also { stage = 10 }
            }
            9 -> npcl(Chathead.ANNOYED, "Don't talk of my brother. He's not on my good side at the moment.").also { stage = END_DIALOGUE }
            10 -> npcl(Chathead.FRIENDLY, "If so, what weapon do I use?").also { stage++ }
            11 -> options("An iron axe.", "An iron mace.", "A steel mace.").also { stage++ }
            12 -> when (buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "An iron axe.").also { stage = 4 }
                2 -> playerl(Chathead.FRIENDLY, "An iron mace.").also { stage++ }
                3 -> playerl(Chathead.FRIENDLY, "An steel mace.").also { stage = 4 }
            }

            13 -> npcl(Chathead.FRIENDLY, "When do I like to eat rats?").also { stage++ }
            14 -> options("Breakfast.", "Tea.", "Lunch.").also { stage++ }
            15 -> when (buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "Breakfast.").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "Tea.").also { stage = 4 }
                3 -> playerl(Chathead.FRIENDLY, "Lunch.").also { stage = 4 }
            }

            16 -> npcl(Chathead.FRIENDLY, "When are kittens best devoured?").also { stage++ }
            17 -> options("Tea.", "Lunch.").also { stage++ }
            18 -> when (buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "Tea.").also { stage = 4 }
                2 -> playerl(Chathead.FRIENDLY, "Lunch.").also { stage++ }
            }

            19 -> npcl(Chathead.FRIENDLY, "What do I usually eat for tea?").also { stage++ }
            20 -> options("Bunnies.", "Kittens.", "Puppies.").also { stage++ }
            21 -> when (buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "Bunnies.").also { stage = 24 }
                2 -> playerl(Chathead.FRIENDLY, "Kittens.").also { stage++ }
                3 -> playerl(Chathead.FRIENDLY, "Puppies.").also { stage = 4 }
            }
            22 -> npcl(Chathead.FRIENDLY, "Eww. Gross. You have some strange tastes.").also { stage++ }
            23 -> playerl(Chathead.FRIENDLY, "You can't lecture ME on eating habits.").also { stage = END_DIALOGUE }
            24 -> npcl(Chathead.FRIENDLY, "What colour spider blood tastes the best?").also { stage++ }
            25 -> options("Green.", "Red.", "Blue.").also { stage++ }
            26 -> when (buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "Green.").also { stage = 4 }
                2 -> playerl(Chathead.FRIENDLY, "Red.").also { stage++ }
                3 -> playerl(Chathead.FRIENDLY, "Blue.").also { stage = 4 }
            }

            27 -> npcl(Chathead.FRIENDLY, "and months?").also { stage++ }
            28 -> options("8.", "21.", "5.").also { stage++ }
            29 -> when (buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "8.").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "21.").also { stage = 4 }
                3 -> playerl(Chathead.FRIENDLY, "5.").also { stage = 4 }
            }
            30 -> npcl(Chathead.FRIENDLY, "What are the most interesting ages for battles?").also { stage++ }
            31 -> options("Fourth", "Third and Fourth", "Fifth and Fourth").also { stage++ }
            32 -> when (buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "Fourth").also { stage = 4 }
                2 -> playerl(Chathead.FRIENDLY, "Third and Fourth").also { stage = 4 }
                3 -> playerl(Chathead.FRIENDLY, "Fifth and Fourth").also { stage++ }
            }
            33 -> npcl(Chathead.FRIENDLY, "And my house is situated where?").also { stage++ }
            34 -> options("North side of the town", "Northwest side of town", "Northeast side of town").also { stage++ }
            35 -> when (buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "North side of the town").also { stage = 4 }
                2 -> playerl(Chathead.FRIENDLY, "Northwest side of town").also { stage = 4 }
                3 -> playerl(Chathead.FRIENDLY, "Northeast side of town").also { stage++ }
            }
            36 -> npcl(Chathead.FRIENDLY, "What is my brother's name?").also { stage++ }
            37 -> options("Blanin.", "Dave.", "Blanon.").also { stage++ }
            38 -> when (buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "Blanin.").also { stage = 42 }
                2 -> playerl(Chathead.FRIENDLY, "Dave.").also { stage = 39 }
                3 -> playerl(Chathead.FRIENDLY, "Blanon.").also { stage = 4 }
            }
            39 -> npcl(Chathead.FRIENDLY, "Dev?").also { stage++ }
            40 -> playerl(Chathead.FRIENDLY, "No. D-A-V-E").also { stage++ }
            41 -> npcl(Chathead.FRIENDLY, "What a strange name. Unlike my brother's!").also { stage = END_DIALOGUE }
            42 -> npcl(Chathead.FRIENDLY, "And my pet cat is called?").also { stage++ }
            43 -> options("Fluffy.", "Snowy.", "Blanon.").also { stage++ }
            44 -> when (buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "Fluffy.").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "Snowy.").also { stage = 4 }
            }
            45 -> npcl(Chathead.FRIENDLY, "What's 5 plus 7?").also { stage++ }
            46 -> options("12.", "14.").also { stage++ }
            47 -> when (buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "12, but what does that have to do with anything?.").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "14.").also { stage = 4 }
            }

            48 -> npcl(Chathead.FRIENDLY, "Everything! Besides, it's 13!").also { stage++ }
            49 -> playerl(Chathead.FRIENDLY, "Er, I think you'll find it's 12.").also { stage++ }
            50 -> npcl(Chathead.FRIENDLY, "...").also { stage++ }
            51 -> npcl(Chathead.FRIENDLY, "..........").also { stage++ }
            52 -> npcl(Chathead.FRIENDLY, "Very well, you seem to know me quite well, I'll answer your questions best I can.").also { stage++ }
            53 -> playerl(Chathead.FRIENDLY, "Phew!").also { stage++ }
            54 -> npcl(Chathead.FRIENDLY, "Well what are they then?").also { stage++ }
            55 -> playerl(Chathead.FRIENDLY, "I'm trying to find out the history of the outpost near Ardougne. I was hoping you could help me.").also { stage++ }
            56 -> npcl(Chathead.FRIENDLY, "Let me see. Ah yes, I remember reading of a battle that took place at the outpost many years ago. Two ex-friends led forces in a small battle that ended with them pitted against each other at the top of").also { stage++ }
            57 -> npcl(Chathead.FRIENDLY, "the outpost as the sole survivors because of their superior strength.").also { stage++ }
            58 -> playerl(Chathead.FRIENDLY, "Ex-friends?").also { stage++ }
            59 -> npcl(Chathead.FRIENDLY, "They were once friends but a difference in their beliefs meant they fell out. One chose to follow the god Zamorak, whilst the other chose Saradomin.").also { stage++ }
            60 -> npcl(Chathead.FRIENDLY, "But finding themselves in this extreme situation at the top of the outpost caused them to see the errors of their ways, like the waste of life, the lost friendship and the wasted time.").also { stage++ }
            61 -> npcl(Chathead.FRIENDLY, "They both then decided to unite under Guthix.").also { stage++ }
            62 -> playerl(Chathead.FRIENDLY, "Ah, I like happy endings.").also { stage++ }
            63 -> npcl(Chathead.FRIENDLY, "You would.").also { stage++ }
            64 -> playerl(Chathead.FRIENDLY, "Thank you, I can report this back to Jorral now.").also { stage++ }
            65 -> npcl(Chathead.FRIENDLY, "Anything else?").also { stage++ }
            66 -> playerl(Chathead.FRIENDLY, "Well, I was wondering how you get the blood stains out of your clothes?").also { stage++ }
            67 -> npcl(Chathead.FRIENDLY, "BE GONE!").also { stage++ }
            68 -> {
                end()
                setVarbit(player, MHUtils.DRON_PROGRESS, 4, true)
            }
            69 -> npcl(Chathead.FRIENDLY, "Look, I don't have time for weaklings, if you want conversation, talk to my brother Blanin!").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.MAKINGHISTORY_DRON_2939)
}
