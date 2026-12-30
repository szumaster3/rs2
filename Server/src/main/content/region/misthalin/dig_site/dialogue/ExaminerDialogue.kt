package content.region.misthalin.dig_site.dialogue

import content.data.Quests

import content.region.misthalin.dig_site.quest.the_dig_site.TheDigSite
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.game.world.GameWorld
import core.plugin.Initializable
import core.tools.START_DIALOGUE
import core.tools.END_DIALOGUE
import shared.consts.Components
import shared.consts.Vars
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents Examiner dialogue.
 */
@Initializable
class ExaminerDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        openDialogue(player, ExaminerDialogueFile(), npc)
        return true
    }

    override fun newInstance(player: Player?): Dialogue = ExaminerDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.EXAMINER_618, NPCs.QIP_DIGSITE_EXAMINER_02_4566, NPCs.QIP_DIGSITE_EXAMINER_03_4567)
}

class ExaminerDialogueFile : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            START_DIALOGUE -> {
                stage = when (getQuestStage(player!!, Quests.THE_DIG_SITE.questName)) {
                    100 -> 900
                    in 6..12 -> 10
                    5 -> 100
                    4 -> 200
                    in 1..3 -> 300
                    else -> 600
                }
                handle(componentID, buttonID)
            }

            // Completed The Dig Site.
            900 -> {
                npcl(
                    Chathead.HAPPY,
                    "Hello there! My colleague tells me you helped to uncover a hidden altar to the god Zaros."
                )
                stage = 901
            }

            901 -> {
                npcl(
                    Chathead.HAPPY,
                    "A great scholar and archaeologist indeed! Good health and prosperity to you."
                )
                stage = 902
            }

            902 -> {
                options("Thanks.", "I have lost my trowel.")
                stage = 903
            }

            903 -> when (buttonID) {
                1 -> {
                    playerl(Chathead.HAPPY, "Thanks!")
                    stage = END_DIALOGUE
                }

                2 -> {
                    playerl("I have lost my trowel.")
                    stage = 904
                }
            }

            904 -> {
                npcl("Deary me... That was a good one as well. It's a good job I have another. Here you go...")
                stage = 905
            }

            905 -> {
                if (hasAnItem(player!!, Items.TROWEL_676).container == null) addItemOrDrop(player!!, Items.TROWEL_676)
                end()
            }

            // Trowel recovery during later quest stages.
            10 -> {
                stage = if (hasAnItem(player!!, Items.TROWEL_676).container != null) 11 else 12
                handle(componentID, buttonID)
            }

            11 -> {
                npcl(Chathead.ANNOYED, "Well, what are you doing here? Get digging!")
                stage = END_DIALOGUE
            }

            12 -> {
                playerl(Chathead.HALF_GUILTY, "I have lost my trowel.")
                stage = 13
            }

            13 -> {
                npcl(
                    Chathead.THINKING,
                    "Deary me. That was a good one as well. It's a good job I have another. Here you go..."
                )
                stage = 14
            }

            14 -> {
                if (hasAnItem(player!!, Items.TROWEL_676).container == null) addItemOrDrop(player!!, Items.TROWEL_676)
                end()
            }

            // Earth Sciences level 3 exam.
            100 -> {
                playerl(Chathead.FRIENDLY, "Hello.")
                stage = 101
            }

            101 -> {
                npcl(Chathead.FRIENDLY, "Ah, hello again.")
                stage = 102
            }

            102 -> {
                options(
                    "I am ready for the last exam...",
                    "I am stuck on a question.",
                    "Sorry, I didn't mean to disturb you.",
                    "I have lost my trowel."
                )
                stage = 103
            }

            103 -> when (buttonID) {
                1 -> {
                    playerl("I am ready for the last exam...")
                    stage = 110
                }

                2 -> {
                    playerl("I am stuck on a question.")
                    stage = 104
                }

                3 -> {
                    playerl("Sorry, I didn't mean to disturb you.")
                    stage = 106
                }

                4 -> {
                    playerl("I have lost my trowel.")
                    stage = 107
                }
            }

            104 -> {
                npcl(
                    "Well, well, have you not been doing any studies? I am not giving you the answers, talk to the other students and remember the answers."
                )
                stage = END_DIALOGUE
            }

            106 -> {
                npcl("Oh, no problem at all.")
                stage = END_DIALOGUE
            }

            107 -> {
                stage = if (hasAnItem(player!!, Items.TROWEL_676).container != null) 108 else 109
                handle(componentID, buttonID)
            }

            108 -> {
                npcl("Really? Look in your backpack and make sure first.")
                stage = END_DIALOGUE
            }

            109 -> {
                npcl("Deary me. That was a good one as well. It's a good job I have another. Here you go...")
                stage = 1091
            }

            1091 -> {
                if (hasAnItem(player!!, Items.TROWEL_676).container == null) addItemOrDrop(player!!, Items.TROWEL_676)
                end()
            }

            110 -> {
                npcl(
                    Chathead.NEUTRAL,
                    "Attention, this is the final part of the Earth Sciences exam: Earth Sciences level 3 - Advanced."
                )
                stage = 111
            }

            111 -> {
                npcl(
                    Chathead.NEUTRAL,
                    "Question 1 - Sample preparation. Can you tell me how we prepare samples?"
                )
                stage = 112
            }

            112 -> {
                options(
                    "Samples may be mixed together safely.",
                    "Samples cleaned, and carried only in specimen jars.",
                    "Sample types catalogued and carried by hand only.",
                    "Samples to be spread thickly with mashed banana."
                )
                stage = 113
            }

            113 -> when (buttonID) {
                1 -> {
                    setAttribute(player!!, TheDigSite.attributeFirstQuestion, 0)
                    stage = 114
                }

                2 -> {
                    setAttribute(player!!, TheDigSite.attributeFirstQuestion, 1)
                    stage = 114
                }

                3 -> {
                    setAttribute(player!!, TheDigSite.attributeFirstQuestion, 2)
                    stage = 114
                }

                4 -> {
                    setAttribute(player!!, TheDigSite.attributeFirstQuestion, 3)
                    stage = 114
                }
            }

            114 -> {
                npcl("Okay, next question...")
                stage = 115
            }

            115 -> {
                npcl(
                    Chathead.NEUTRAL,
                    "Earth Sciences level 3, question 2 - Specimen brush use. What is the proper way to use a specimen brush?"
                )
                stage = 116
            }

            116 -> {
                options(
                    "Brush quickly using a wet brush.",
                    "Brush carefully and slowly using short strokes.",
                    "Dipped in glue and stuck to a sheep's back.",
                    "Brush quickly and with force."
                )
                stage = 117
            }

            117 -> when (buttonID) {
                1 -> {
                    setAttribute(player!!, TheDigSite.attributeSecondQuestion, 0)
                    stage = 118
                }

                2 -> {
                    setAttribute(player!!, TheDigSite.attributeSecondQuestion, 1)
                    stage = 118
                }

                3 -> {
                    setAttribute(player!!, TheDigSite.attributeSecondQuestion, 2)
                    stage = 118
                }

                4 -> {
                    setAttribute(player!!, TheDigSite.attributeSecondQuestion, 3)
                    stage = 118
                }
            }

            118 -> {
                npcl("Okay, next question...")
                stage = 119
            }

            119 -> {
                npcl(
                    Chathead.NEUTRAL,
                    "Earth Sciences level 3, question 3 - Advanced techniques. Can you describe the technique for handling bones?"
                )
                stage = 120
            }

            120 -> {
                options(
                    "Bones must not be taken from the site.",
                    "Feed to hungry dogs.",
                    "Bones to be ground and tested for mineral content.",
                    "Handle bones very carefully and keep them away from other samples."
                )
                stage = 121
            }

            121 -> when (buttonID) {
                1 -> {
                    setAttribute(player!!, TheDigSite.attributeThirdQuestion, 0)
                    stage = 122
                }

                2 -> {
                    setAttribute(player!!, TheDigSite.attributeThirdQuestion, 1)
                    stage = 122
                }

                3 -> {
                    setAttribute(player!!, TheDigSite.attributeThirdQuestion, 2)
                    stage = 122
                }

                4 -> {
                    setAttribute(player!!, TheDigSite.attributeThirdQuestion, 3)
                    stage = 122
                }
            }

            122 -> {
                npcl("Okay, that concludes the level 3 Earth Sciences exam.")
                stage = 123
            }

            123 -> {
                npcl(Chathead.HAPPY, "Let me add up the results...")
                stage = 124
            }

            124 -> {
                var ansCount = 0

                if (
                    getAttribute(player!!, TheDigSite.attributeFirstQuestion, -1) == 1 &&
                    getAttribute(player!!, TheDigSite.attrPurpleExam3ObtainAnswer, false)
                ) {
                    ansCount++
                }

                if (
                    getAttribute(player!!, TheDigSite.attributeSecondQuestion, -1) == 1 &&
                    getAttribute(player!!, TheDigSite.attrGreenExam3ObtainAnswer, false)
                ) {
                    ansCount++
                }

                if (
                    getAttribute(player!!, TheDigSite.attributeThirdQuestion, -1) == 3 &&
                    getAttribute(player!!, TheDigSite.attrBrownExam3ObtainAnswer, false)
                ) {
                    ansCount++
                }

                stage = when (ansCount) {
                    0 -> 130
                    1 -> 140
                    2 -> 150
                    else -> 160
                }
                handle(componentID, buttonID)
            }

            130 -> {
                npcl(
                    Chathead.ANGRY,
                    "I cannot believe this! Absolutely none right at all. I doubt you did any research before you took this exam..."
                )
                stage = 131
            }

            131 -> {
                playerl(Chathead.SAD, "Ah... Yes... Erm.... I think I had better go and revise first!")
                stage = END_DIALOGUE
            }

            140 -> {
                npcl(Chathead.FRIENDLY, "You got one question correct. Try harder!")
                stage = 141
            }

            141 -> {
                playerl(Chathead.FRIENDLY, "Oh bother!")
                stage = END_DIALOGUE
            }

            150 -> {
                npcl(Chathead.FRIENDLY, "You got two questions correct. A little more study and you will pass it.")
                stage = 151
            }

            151 -> {
                playerl(Chathead.FRIENDLY, "I'm nearly there...")
                stage = END_DIALOGUE
            }

            160 -> {
                npcl(Chathead.FRIENDLY, "You got all the questions correct, well done!")
                stage = 161
            }

            161 -> {
                playerl(Chathead.FRIENDLY, "Hooray!")
                stage = 162
            }

            162 -> {
                if (getQuestStage(player!!, Quests.THE_DIG_SITE.questName) != 5) {
                    end()
                    return
                }
                setQuestStage(player!!, Quests.THE_DIG_SITE.questName, 6)
                addItemOrDrop(player!!, Items.LEVEL_3_CERTIFICATE_693)
                stage = 163
                handle(componentID, buttonID)
            }

            163 -> {
                npcl(
                    Chathead.FRIENDLY,
                    "Congratulations! You have now passed the Earth Sciences level 3 exam. Here is your level 3 certificate."
                )
                stage = 164
            }

            164 -> {
                playerl(Chathead.FRIENDLY, "I can dig wherever I want now!")
                stage = 165
            }

            165 -> {
                npcl(
                    Chathead.FRIENDLY,
                    "Perhaps you should use your newfound skills to find an artefact on the digsite that will impress the archaeological expert."
                )
                stage = 166
            }

            166 -> {
                end()
                openInterface(player!!, Components.QIP_DIGSITE_CERT_LV3_444)
                player!!.packetDispatch.sendVarcString(Vars.VARC_DIGSITE_CERTIFICATE_PLAYER_NAME_210, player!!.username)
            }

            // Earth Sciences level 2 exam.
            200 -> {
                playerl(Chathead.FRIENDLY, "Hello.")
                stage = 201
            }

            201 -> {
                npcl(Chathead.FRIENDLY, "Hello again.")
                stage = 202
            }

            202 -> {
                options(
                    "I am ready for the next exam.",
                    "I am stuck on a question.",
                    "Sorry, I didn't mean to disturb you.",
                    "I have lost my trowel."
                )
                stage = 203
            }

            203 -> when (buttonID) {
                1 -> {
                    playerl("I am ready for the next exam.")
                    stage = 210
                }

                2 -> {
                    playerl("I am stuck on a question.")
                    stage = 204
                }

                3 -> {
                    playerl("Sorry, I didn't mean to disturb you.")
                    stage = 206
                }

                4 -> {
                    playerl("I have lost my trowel.")
                    stage = 207
                }
            }

            204 -> {
                npcl(
                    "Well, well, have you not been doing any studies? I am not giving you the answers, talk to the other students and remember the answers."
                )
                stage = END_DIALOGUE
            }

            206 -> {
                npcl("Oh, no problem at all.")
                stage = END_DIALOGUE
            }

            207 -> {
                stage = if (hasAnItem(player!!, Items.TROWEL_676).container != null) 208 else 209
                handle(componentID, buttonID)
            }

            208 -> {
                npcl("Really? Look in your backpack and make sure first.")
                stage = END_DIALOGUE
            }

            209 -> {
                npcl("Deary me. That was a good one as well. It's a good job I have another. Here you go...")
                stage = 2091
            }

            2091 -> {
                if (hasAnItem(player!!, Items.TROWEL_676).container == null) addItemOrDrop(player!!, Items.TROWEL_676)
                end()
            }

            210 -> {
                npcl(
                    Chathead.NEUTRAL,
                    "Okay, this is the next part of the Earth Sciences exam: Earth Sciences level 2 - Intermediate."
                )
                stage = 211
            }

            211 -> {
                npcl(
                    Chathead.NEUTRAL,
                    "Question 1 - Sample transportation. Can you tell me how we transport samples?"
                )
                stage = 212
            }

            212 -> {
                options(
                    "Samples cut and cleaned before transportation.",
                    "Samples ground and suspended in an acid solution.",
                    "Samples to be given to the melon-collecting monkey. ",
                    "Samples taken in rough form; kept only in sealed containers."
                )
                stage = 213
            }

            213 -> when (buttonID) {
                1 -> {
                    setAttribute(player!!, TheDigSite.attributeFirstQuestion, 0)
                    stage = 214
                }

                2 -> {
                    setAttribute(player!!, TheDigSite.attributeFirstQuestion, 1)
                    stage = 214
                }

                3 -> {
                    setAttribute(player!!, TheDigSite.attributeFirstQuestion, 2)
                    stage = 214
                }

                4 -> {
                    setAttribute(player!!, TheDigSite.attributeFirstQuestion, 3)
                    stage = 214
                }
            }

            214 -> {
                npcl("Okay, next question...")
                stage = 215
            }

            215 -> {
                npcl(
                    Chathead.NEUTRAL,
                    "Earth Sciences level 2, question 2 - Handling of finds. What is the proper way to handle finds?"
                )
                stage = 216
            }

            216 -> {
                options(
                    "Finds must not be handled by anyone.",
                    "Finds must be carefully handled.",
                    "Finds to be given to the site workmen.",
                    "Drop them on the floor and jump on them."
                )
                stage = 217
            }

            217 -> when (buttonID) {
                1 -> {
                    setAttribute(player!!, TheDigSite.attributeSecondQuestion, 0)
                    stage = 218
                }

                2 -> {
                    setAttribute(player!!, TheDigSite.attributeSecondQuestion, 1)
                    stage = 218
                }

                3 -> {
                    setAttribute(player!!, TheDigSite.attributeSecondQuestion, 2)
                    stage = 218
                }

                4 -> {
                    setAttribute(player!!, TheDigSite.attributeSecondQuestion, 3)
                    stage = 218
                }
            }

            218 -> {
                npcl("Okay, next question...")
                stage = 219
            }

            219 -> {
                npcl(
                    Chathead.NEUTRAL,
                    "Earth Sciences level 2, question 3 - Rock pick usage. Can you tell me the proper use for a rock pick?"
                )
                stage = 220
            }

            220 -> {
                options(
                    "Strike rock repeatedly until powdered.",
                    "Rock pick must be used flat and with strong force.",
                    "Always handle with care; strike cleanly on its cleaving point.",
                    "Protective clothing to be worn; tools kept away from site."
                )
                stage = 221
            }

            221 -> when (buttonID) {
                1 -> {
                    setAttribute(player!!, TheDigSite.attributeThirdQuestion, 0)
                    stage = 222
                }

                2 -> {
                    setAttribute(player!!, TheDigSite.attributeThirdQuestion, 1)
                    stage = 222
                }

                3 -> {
                    setAttribute(player!!, TheDigSite.attributeThirdQuestion, 2)
                    stage = 222
                }

                4 -> {
                    setAttribute(player!!, TheDigSite.attributeThirdQuestion, 3)
                    stage = 222
                }
            }

            222 -> {
                npcl("Okay, that covers the level 2 Earth Sciences exam.")
                stage = 223
            }

            223 -> {
                npcl(Chathead.HAPPY, "Let me add up your total...")
                stage = 224
            }

            224 -> {
                var ansCount = 0

                if (
                    getAttribute(player!!, TheDigSite.attributeFirstQuestion, -1) == 3 &&
                    getAttribute(player!!, TheDigSite.attrBrownExam2ObtainAnswer, false)
                ) {
                    ansCount++
                }

                if (
                    getAttribute(player!!, TheDigSite.attributeSecondQuestion, -1) == 1 &&
                    getAttribute(player!!, TheDigSite.attrPurpleExam2ObtainAnswer, false)
                ) {
                    ansCount++
                }

                if (
                    getAttribute(player!!, TheDigSite.attributeThirdQuestion, -1) == 2 &&
                    getAttribute(player!!, TheDigSite.attrGreenExam2ObtainAnswer, false)
                ) {
                    ansCount++
                }

                stage = when (ansCount) {
                    0 -> 230
                    1 -> 240
                    2 -> 250
                    else -> 260
                }
                handle(componentID, buttonID)
            }

            230 -> {
                npcl(Chathead.ANGRY, "No, no, no! This will not do. They are all wrong. Start again!")
                stage = 231
            }

            231 -> {
                playerl(Chathead.SAD, "Oh no!")
                stage = 232
            }

            232 -> {
                npcl("More studying for you my @g[boy,girl].")
                stage = END_DIALOGUE
            }

            240 -> {
                npcl(Chathead.FRIENDLY, "You got one question correct. At least it's a start.")
                stage = 241
            }

            241 -> {
                playerl(Chathead.FRIENDLY, "Oh well..")
                stage = 242
            }

            242 -> {
                npcl(Chathead.FRIENDLY, "Get out and explore the site, talk to people and learn!")
                stage = END_DIALOGUE
            }

            250 -> {
                npcl(Chathead.FRIENDLY, "You got two questions correct. Not too bad, but you can do better...")
                stage = 251
            }

            251 -> {
                playerl(Chathead.FRIENDLY, "Nearly got it.")
                stage = END_DIALOGUE
            }

            260 -> {
                npcl(Chathead.FRIENDLY, "You got all the questions correct, well done!")
                stage = 261
            }

            261 -> {
                playerl(Chathead.FRIENDLY, "Great, I'm getting good at this.")
                stage = 262
            }

            262 -> {
                if (getQuestStage(player!!, Quests.THE_DIG_SITE.questName) != 4) {
                    end()
                    return
                }
                setQuestStage(player!!, Quests.THE_DIG_SITE.questName, 5)
                addItemOrDrop(player!!, Items.LEVEL_2_CERTIFICATE_692)
                stage = 263
                handle(componentID, buttonID)
            }

            263 -> {
                npcl(
                    Chathead.FRIENDLY,
                    "You have now passed the Earth Sciences level 2 intermediate exam. Here is your certificate. Of course, you'll want to get studying for your next exam now!"
                )
                stage = 264
            }

            264 -> {
                end()
                openInterface(player!!, Components.QIP_DIGSITE_CERT_LV2_441)
                player!!.packetDispatch.sendVarcString(Vars.VARC_DIGSITE_CERTIFICATE_PLAYER_NAME_210, player!!.username)
            }

            // Initial letter and level 1 exam.
            300 -> {
                if (getQuestStage(player!!, Quests.THE_DIG_SITE.questName) == 1 && inInventory(player!!, Items.SEALED_LETTER_683)) {
                    setQuestStage(player!!, Quests.THE_DIG_SITE.questName, 2)
                }
                stage = when {
                    getQuestStage(player!!, Quests.THE_DIG_SITE.questName) == 1 -> 301
                    getQuestStage(player!!, Quests.THE_DIG_SITE.questName) == 2 &&
                            !inInventory(player!!, Items.SEALED_LETTER_683) -> 301

                    else -> getQuestStage(player!!, Quests.THE_DIG_SITE.questName)
                }
                handle(componentID, buttonID)
            }

            301 -> {
                playerl(Chathead.FRIENDLY, "Hello.")
                stage = 302
            }

            302 -> {
                npcl(Chathead.FRIENDLY, "Hello again.")
                stage = 303
            }

            303 -> {
                npcl(Chathead.FRIENDLY, "I am still waiting for your letter of recommendation.")
                stage = 304
            }

            304 -> {
                options(
                    "I have lost the letter you gave me.",
                    "Alright I'll try and get it."
                )
                stage = 305
            }

            305 -> when (buttonID) {
                1 -> {
                    playerl("I have lost the letter you gave me.")
                    stage = 306
                }

                2 -> {
                    playerl("Alright I'll try and get it.")
                    stage = 311
                }
            }

            306 -> {
                stage = when {
                    getQuestStage(player!!, Quests.THE_DIG_SITE.questName) == 2 -> 311
                    inInventory(player!!, Items.UNSTAMPED_LETTER_682) -> 307
                    inBank(player!!, Items.UNSTAMPED_LETTER_682) -> 308
                    else -> 309
                }
                handle(componentID, buttonID)
            }

            307 -> {
                npcl("Oh now come on. You have it with you!")
                stage = END_DIALOGUE
            }

            308 -> {
                npcl("You already have the letter in your bank.")
                stage = END_DIALOGUE
            }

            309 -> {
                npcl("That was foolish. Take this one and don't lose it!")
                stage = 310
            }

            310 -> {
                addItemOrDrop(player!!, Items.UNSTAMPED_LETTER_682)
                end()
            }

            311 -> {
                npcl("I am sure you won't get any problems. Speak to the Curator of Varrock's museum.")
                stage = END_DIALOGUE
            }

            // Stage 2: hand in the stamped letter.
            2 -> {
                playerl(Chathead.FRIENDLY, "Hello.")
                stage = 320
            }

            320 -> {
                npcl(Chathead.FRIENDLY, "Hello again.")
                stage = 321
            }

            321 -> {
                playerl(Chathead.FRIENDLY, "Here is the stamped letter you asked for.")
                stage = 322
            }

            322 -> {
                if (getQuestStage(player!!, Quests.THE_DIG_SITE.questName) != 2 || !removeItem(player!!, Items.SEALED_LETTER_683)) {
                    npcl("Please bring me the stamped letter first.")
                    stage = END_DIALOGUE
                    return
                }
                setQuestStage(player!!, Quests.THE_DIG_SITE.questName, 3)
                stage = 323
                handle(componentID, buttonID)
            }

            323 -> {
                npcl(Chathead.NEUTRAL, "Good, good. We will begin the exam...")
                stage = 500
            }

            // Stage 3: retry the level 1 exam.
            3 -> {
                playerl(Chathead.FRIENDLY, "Hello.")
                stage = 330
            }

            330 -> {
                npcl(Chathead.FRIENDLY, "Hello again. Are you ready for another shot at the exam?")
                stage = 331
            }

            331 -> {
                options("Yes, I certainly am.", "No, not at the moment.")
                stage = 332
            }

            332 -> when (buttonID) {
                1 -> {
                    playerl("Yes, I certainly am.")
                    stage = 500
                }

                2 -> {
                    playerl("No, not at the moment.")
                    stage = 333
                }
            }

            333 -> {
                npcl(Chathead.NEUTRAL, "Okay, take your time if you wish.")
                stage = END_DIALOGUE
            }

            // Earth Sciences level 1 exam.
            500 -> {
                npcl(
                    Chathead.NEUTRAL,
                    "Okay, we will start with the first exam: Earth Sciences level 1 - Beginner."
                )
                stage = 501
            }

            501 -> {
                npcl(
                    Chathead.NEUTRAL,
                    "Question 1 - Earth Sciences overview. Can you tell me what Earth Sciences is?"
                )
                stage = 502
            }

            502 -> {
                options(
                    "The study of gardening, planing and fruiting vegetation.",
                    "The study of the earth, its contents and history.",
                    "The study of planets and the history of worlds.",
                    "The combination of archaeology and vegetarianism."
                )
                stage = 503
            }

            503 -> when (buttonID) {
                1 -> {
                    setAttribute(player!!, TheDigSite.attributeFirstQuestion, 0)
                    stage = 504
                }

                2 -> {
                    setAttribute(player!!, TheDigSite.attributeFirstQuestion, 1)
                    stage = 504
                }

                3 -> {
                    setAttribute(player!!, TheDigSite.attributeFirstQuestion, 2)
                    stage = 504
                }

                4 -> {
                    setAttribute(player!!, TheDigSite.attributeFirstQuestion, 3)
                    stage = 504
                }
            }

            504 -> {
                npcl("Okay, next question...")
                stage = 505
            }

            505 -> {
                npcl(
                    Chathead.NEUTRAL,
                    "Earth Sciences level 1, question 2 - Eligibility. Can you tell me which people are allowed to use the digsite?"
                )
                stage = 506
            }

            506 -> {
                options(
                    "Magic users, miners and their escorts.",
                    "Professors, students and workmen only.",
                    "Local residents, contractors and small pink fish.",
                    "All that have passed the appropriate Earth Sciences exam."
                )
                stage = 507
            }

            507 -> when (buttonID) {
                1 -> {
                    setAttribute(player!!, TheDigSite.attributeSecondQuestion, 0)
                    stage = 508
                }

                2 -> {
                    setAttribute(player!!, TheDigSite.attributeSecondQuestion, 1)
                    stage = 508
                }

                3 -> {
                    setAttribute(player!!, TheDigSite.attributeSecondQuestion, 2)
                    stage = 508
                }

                4 -> {
                    setAttribute(player!!, TheDigSite.attributeSecondQuestion, 3)
                    stage = 508
                }
            }

            508 -> {
                npcl("Okay, next question...")
                stage = 509
            }

            509 -> {
                npcl(
                    Chathead.NEUTRAL,
                    "Earth Sciences level 1, question 3 - Health and safety. Can you tell me the proper safety points when working on a digsite?"
                )
                stage = 510
            }

            510 -> {
                options(
                    "Heat-resistant clothing to be worn at all times.",
                    "Rubber chickens to be worn on the head at all times.",
                    "Gloves and boots to be warn at all times; proper tools must be used.",
                    "Protective clothing to be worn; tools kept away from site."
                )
                stage = 511
            }

            511 -> when (buttonID) {
                1 -> {
                    setAttribute(player!!, TheDigSite.attributeThirdQuestion, 0)
                    stage = 512
                }

                2 -> {
                    setAttribute(player!!, TheDigSite.attributeThirdQuestion, 1)
                    stage = 512
                }

                3 -> {
                    setAttribute(player!!, TheDigSite.attributeThirdQuestion, 2)
                    stage = 512
                }

                4 -> {
                    setAttribute(player!!, TheDigSite.attributeThirdQuestion, 3)
                    stage = 512
                }
            }

            512 -> {
                npcl("Okay, that covers the level 1 Earth Sciences exam.")
                stage = 513
            }

            513 -> {
                npcl(Chathead.HAPPY, "Let's see how you did...")
                stage = 514
            }

            514 -> {
                var ansCount = 0

                if (
                    getAttribute(player!!, TheDigSite.attributeFirstQuestion, -1) == 1 &&
                    getAttribute(player!!, TheDigSite.attrGreenExam1ObtainAnswer, false)
                ) {
                    ansCount++
                }

                if (
                    getAttribute(player!!, TheDigSite.attributeSecondQuestion, -1) == 3 &&
                    getAttribute(player!!, TheDigSite.attrBrownExam1ObtainAnswer, false)
                ) {
                    ansCount++
                }

                if (
                    getAttribute(player!!, TheDigSite.attributeThirdQuestion, -1) == 2 &&
                    getAttribute(player!!, TheDigSite.attrPurpleExam1ObtainAnswer, false)
                ) {
                    ansCount++
                }

                stage = when (ansCount) {
                    0 -> 520
                    1 -> 530
                    2 -> 540
                    else -> 550
                }
                handle(componentID, buttonID)
            }

            520 -> {
                npcl(
                    Chathead.ANGRY,
                    "Oh dear me! This is appalling, none correct at all! I suggest you go and study properly."
                )
                stage = 521
            }

            521 -> {
                playerl(Chathead.SAD, "Oh dear...")
                stage = 522
            }

            522 -> {
                npcl(
                    "Why don't you use the resources here? There are books and the researchers... and you could even ask other students who are also studying for these exams."
                )
                stage = END_DIALOGUE
            }

            530 -> {
                npcl(Chathead.FRIENDLY, "You got one question correct. Better luck next time.")
                stage = 531
            }

            531 -> {
                playerl(Chathead.FRIENDLY, "Oh bother!")
                stage = 532
            }

            532 -> {
                npcl(Chathead.FRIENDLY, "Do some more research. I'm sure other students could help you out.")
                stage = END_DIALOGUE
            }

            540 -> {
                npcl(
                    Chathead.FRIENDLY,
                    "You got two questions correct. Not bad, just a little more revision needed."
                )
                stage = 541
            }

            541 -> {
                playerl(Chathead.FRIENDLY, "Oh well...")
                stage = END_DIALOGUE
            }

            550 -> {
                npcl(Chathead.FRIENDLY, "You got all the questions correct. Well done!")
                stage = 551
            }

            551 -> {
                playerl(Chathead.FRIENDLY, "Hey! Excellent!")
                stage = 552
            }

            552 -> {
                if (getQuestStage(player!!, Quests.THE_DIG_SITE.questName) != 3) {
                    end()
                    return
                }
                setQuestStage(player!!, Quests.THE_DIG_SITE.questName, 4)
                addItemOrDrop(player!!, Items.TROWEL_676)
                addItemOrDrop(player!!, Items.LEVEL_1_CERTIFICATE_691)
                stage = 553
                handle(componentID, buttonID)
            }

            553 -> {
                npcl(
                    Chathead.FRIENDLY,
                    "You have now passed the Earth Sciences level 1 general exam. Here is your certificate to prove it. You also get a decent trowel to dig with. Of course, you'll want to get studying for your next exam now!"
                )
                stage = 554
            }

            554 -> {
                end()
                openInterface(player!!, Components.QIP_DIGSITE_CERT_LV1_440)
                player!!.packetDispatch.sendVarcString(Vars.VARC_DIGSITE_CERTIFICATE_PLAYER_NAME_210, player!!.username)
            }

            // Initial conversation with the examiner.
            600 -> {
                playerl(Chathead.FRIENDLY, "Hello.")
                stage = 601
            }

            601 -> {
                npcl(
                    Chathead.FRIENDLY,
                    "Ah hello there! I am the resident lecturer on antiquities and artefacts. I also set the Earth Sciences exams."
                )
                stage = 602
            }

            602 -> {
                playerl(Chathead.FRIENDLY, "Earth Sciences?")
                stage = 603
            }

            603 -> {
                npcl(
                    Chathead.FRIENDLY,
                    "That is right dear, the world of ${GameWorld.settings!!.name} holds many wonders beneath its surface. Students come to me to take exams so that they may join in on the archaeological dig going on just north of here."
                )
                stage = 604
            }

            604 -> {
                playerl(Chathead.FRIENDLY, "So if they don't pass the exams they can't dig at all?")
                stage = 605
            }

            605 -> {
                npcl(
                    Chathead.FRIENDLY,
                    "That's right! We have to make sure that students know enough to be able to dig safely and not damage the artefacts."
                )
                stage = 606
            }

            606 -> {
                options("Can I take an exam?", "Interesting...")
                stage = 607
            }

            607 -> when (buttonID) {
                1 -> {
                    playerl("Can I take an exam?")
                    stage = 608
                }

                2 -> {
                    playerl("Interesting...")
                    stage = 620
                }
            }

            608 -> {
                npcl(
                    Chathead.FRIENDLY,
                    "You can if you get this letter stamped by the Curator of Varrock's museum."
                )
                stage = 609
            }

            609 -> {
                if (getQuestStage(player!!, Quests.THE_DIG_SITE.questName) != 0) {
                    end()
                    return
                }
                setQuestStage(player!!, Quests.THE_DIG_SITE.questName, 1)
                addItemOrDrop(player!!, Items.UNSTAMPED_LETTER_682)
                stage = 610
                handle(componentID, buttonID)
            }

            610 -> {
                playerl(Chathead.FRIENDLY, "Why's that then?")
                stage = 611
            }

            611 -> {
                npcl(
                    Chathead.FRIENDLY,
                    "Because he is a very knowledgeable man and employs our archaeological expert. I'm sure he knows a lot about your exploits and can judge whether you'd make a good archaeologist or not."
                )
                stage = 612
            }

            612 -> {
                npcl(Chathead.FRIENDLY, "Besides, the museum contributes funds to the dig.")
                stage = 613
            }

            613 -> {
                playerl(Chathead.FRIENDLY, "But why are you writing the letter? Shouldn't he?")
                stage = 614
            }

            614 -> {
                npcl(
                    Chathead.FRIENDLY,
                    "He's also a very busy man, so I write the letters and he justs stamps them if he approves."
                )
                stage = 615
            }

            615 -> {
                playerl(
                    Chathead.FRIENDLY,
                    "Oh, I see. I'll ask him if he'll approve me, and bring my stamped letter back here. Thanks."
                )
                stage = 616
            }

            616 -> {
                if (getQuestStage(player!!, Quests.THE_DIG_SITE.questName) == 0) {
                    setQuestStage(player!!, Quests.THE_DIG_SITE.questName, 1)
                }
                end()
            }

            620 -> {
                npcl(Chathead.FRIENDLY, "You could gain much with an understanding of the world below.")
                stage = END_DIALOGUE
            }
        }
    }
}
