package content.region.kandarin.piscatoris.quest.in_pyre_need.dialogue

import content.data.Quests

import content.data.GameAttributes
import content.region.kandarin.piscatoris.quest.in_pyre_need.InPyreNeed
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.Vars

/**
 * The Priest dialogue.
 *
 * # Relations
 * - [In Pyre Need][content.region.kandarin.piscatoris.quest.in_pyre_need.InPyreNeed]
 */
@Initializable
class PriestOfGuthixDialogue(player: Player? = null) : Dialogue(player) {
    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        openDialogue(player, PriestDialogueFile(), npc)
        return false
    }
    override fun newInstance(player: Player?): Dialogue = PriestOfGuthixDialogue(player)
    override fun getIds(): IntArray = intArrayOf(8579)
}

private class PriestDialogueFile : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> {
                when {
                    isQuestComplete(player!!, Quests.IN_PYRE_NEED.questName) -> {
                        npcl(Chathead.NEUTRAL, "Hail, ${player!!.username}! How are things?")
                        stage = 112
                    }

                    getVarbit(player!!, InPyreNeed.PROGRESS) == 1 -> {
                        npc(Chathead.FRIENDLY, "You've returned!")
                        stage = 27
                    }

                    getVarbit(player!!, InPyreNeed.PROGRESS) in 2..9 -> {
                        npc(Chathead.FRIENDLY, "${player!!.username}! How is your quest to save the phoenix", "progressing?")
                        stage = 111
                    }

                    getVarbit(player!!, InPyreNeed.PROGRESS) == 10 -> {
                        npc(Chathead.FRIENDLY, "${player!!.username}! I saw everything through a small vent in", "the roof of the phoenix roost! You have succeeded!")
                        stage = 100
                    }

                    else -> {
                        npc(Chathead.SCARED, "Please, adventurer, I beg you. You must help her!")
                        stage++
                    }
                }
            }

            1 -> {
                player(Chathead.FRIENDLY, "Woah, hold your unicorns! Help who?")
                stage++
            }

            2 -> {
                npc(Chathead.HALF_GUILTY, "I...I'm sorry. My emotions have run away with me.", "Allow me to explain.")
                stage++
            }

            3 -> {
                npc(Chathead.HALF_GUILTY, "This cave is a place of great significance. Do you know", "why?")
                stage++
            }

            4 -> {
                player(Chathead.FRIENDLY, "I can't say I do.")
                stage++
            }

            5 -> {
                npcl(Chathead.HALF_GUILTY, "It is the roost of the legendary firebird, the phoenix!")
                stage++
            }

            6 -> {
                player(Chathead.FRIENDLY, "Really?")
                stage++
            }

            7 -> {
                player(Chathead.FRIENDLY, "But wait, how is this related to who I have to help?")
                stage++
            }

            8 -> {
                npc(Chathead.HALF_GUILTY, "It is related because it is the phoenix that is in need of", "your assistance.")
                stage++
            }

            9 -> {
                player(Chathead.FRIENDLY, "You're starting to confuse me.")
                stage++
            }

            10 -> {
                player(Chathead.FRIENDLY, "Perhaps you should take a deep breath and start from", "the beginning.")
                stage++
            }

            11 -> {
                npc(Chathead.HALF_GUILTY, "Okay...*sigh*")
                stage++
            }

            12 -> {
                npc(Chathead.HALF_GUILTY, "I have been studying the phoenix for some time now,", "out of curiosity and admiration.")
                stage++
            }

            13 -> {
                npc(Chathead.HALF_GUILTY, "While not truly immortal, the phoenix has the capacity", "to live forever if certain...conditions...are met.")
                stage++
            }

            14 -> {
                player(Chathead.FRIENDLY, "Conditions?")
                stage++
            }

            15 -> {
                npc(Chathead.HALF_GUILTY, "The phoenix has a natural lifespan of 500 years. There", "is a set ritual it must go through when its life is ending,", "in order for it to be reborn and live for another five", "centuries.")
                stage++
            }

            16 -> {
                npc(Chathead.HALF_GUILTY, "The end of the phoenix's current lifespan is nigh and it", "has returned to its roost to complete this ritual. I came", "here to witness this once in a lifetime event.")
                stage++
            }

            17 -> {
                player(Chathead.FRIENDLY, "So, the phoenix has returned to its roost and you came", "to watch it be reborn. I fail to see the problem.")
                stage++
            }

            18 -> {
                npc(Chathead.HALF_GUILTY, "The phoenix was gravely wounded on its way back to", "its roost. It barely managed to reach its lair.")
                stage++
            }

            19 -> {
                npc(Chathead.HALF_GUILTY, "It now rests there, slowly slipping from this world and", "soon it will be gone forever, incapable of completing its", "rebirth ritual owing to its wounds.")
                stage++
            }

            20 -> {
                player(Chathead.FRIENDLY, "A tragic tale, but what can I do about it?")
                stage++
            }

            21 -> {
                npc(Chathead.HALF_GUILTY, "I know the ritual that must be completed. To save the", "phoenix, you must go into the cave and perform it.")
                stage++
            }

            22 -> {
                npc(Chathead.HAPPY, "Completing the ritual before the phoenix takes its last", "breath will ensure its revival, and continue the", "potentially eternal life of this magnificent beast.")
                stage++
            }

            23 -> {
                player(Chathead.FRIENDLY, "If you know the ritual, why can't you venture forth", "and help the phoenix yourself?")
                stage++
            }

            24 -> {
                npc(Chathead.HALF_GUILTY, "Because I am an old man whose mind and fingers lack", "the necessary skill to complete the ritual...")
                stage++
            }

            25 -> {
                npc(Chathead.HALF_GUILTY, "...and whose body lacks the necessary heat-resistance.")
                stage++
            }

            26 -> {
                player(Chathead.FRIENDLY, "...")
                stage++
            }

            27 -> {
                npc(Chathead.HALF_GUILTY, "The task I ask of you will not take long, and you will", "be well rewarded for your efforts. Will you please", "complete the phoenix's ritual?")
                stage++
            }

            28 -> {
                options("Yes, I will help.", "No, I have other things to do.")
                stage++
            }

            29 -> when (buttonID) {
                1 -> {
                    player("Yes, I will help.")
                    setAttribute(player!!, GameAttributes.TALK_WITH_PRIEST, 0)
                    setVarbit(player!!, Vars.VARBIT_QUEST_IN_PYRE_NEED_PROGRESS_5761, 1, true)
                    setQuestStage(player!!, Quests.IN_PYRE_NEED.questName, 2)
                    stage = 31
                }

                2 -> {
                    player("No, I have other things to do.")
                    stage++
                }
            }

            30 -> {
                npcl(Chathead.STRUGGLE, "Well, I can't force you. If you change your mind, hurry back. The phoenix's life could fade at any moment.")
                stage++
            }

            31 -> {
                npc(Chathead.HAPPY, "You'll help? Oh, praise be to Guthix! I knew I could", "trust you from the moment I saw you.")
                stage++
            }

            32 -> {
                npc(Chathead.FRIENDLY, "What is your name, adventurer?")
                stage++
            }

            33 -> {
                player(Chathead.FRIENDLY, "You can call me " + player?.username + ".")
                stage++
            }

            34 -> {
                npc(Chathead.FRIENDLY, "Well, " + player?.username + ", it's nice to meet you. No doubt you", "have questions about the task at hand.")
                stage++
            }

            35 -> {
                npc(Chathead.HALF_ASKING, "What would you like to ask about?")
                stage++
            }

            36 -> {
                options("The phoenix.", "The ritual.", "The phoenix's lair.", "No more questions.")
                stage++
            }

            37 -> when (buttonID) {
                1 -> {
                    player(Chathead.FRIENDLY, "Could you tell me about the phoenix?")
                    player?.incrementAttribute(GameAttributes.TALK_WITH_PRIEST)
                    stage++
                }

                2 -> {
                    player(Chathead.FRIENDLY, "Could you tell me about the phoenix's rebirth ritual?")
                    player?.incrementAttribute(GameAttributes.TALK_WITH_PRIEST)
                    stage = 44
                }

                3 -> {
                    player(Chathead.FRIENDLY, "Could you tell me about the phoenix's lair?")
                    player?.incrementAttribute(GameAttributes.TALK_WITH_PRIEST)
                    stage = 72
                }

                4 -> {
                    player("That's all the information I need for now.")
                    stage = 79
                }
            }

            38 -> {
                npc(Chathead.FRIENDLY, "The phoenix is an ancient creature - older than either", "of us can comprehend.")
                stage++
            }

            39 -> {
                npc(Chathead.FRIENDLY, "It is a large, powerful avian creature, surrounded by", "flames and covered in a fiery plumage. It also has", "strong magical abilities.")
                stage++
            }

            40 -> {
                npc(Chathead.FRIENDLY, "Every five hundred years, as it reaches the limits of its", "lifespan, it returns to its roost to complete a ritual and", "be reborn.")
                stage++
            }

            41 -> {
                npc(Chathead.FRIENDLY, "You see, while not truly immortal, the phoenix can be", "reborn any number of times, so long as it completes its", "rebirth ritual.")
                stage++
            }

            42 -> {
                npc(Chathead.SAD, "But, thanks to its wounds, the phoenix could soon be", "gone from this world forever.")
                stage++
            }

            43 -> {
                player(Chathead.HALF_ASKING, "Thanks for the information. Now, back to my other", "questions.")
                stage = 35
            }

            44 -> {
                npc(
                    Chathead.FRIENDLY,
                    "The ritual is not that complicated, really; it just requires",
                    "certain ingredients and a set of dexterous hands."
                )
                stage++
            }

            45 -> {
                npc(
                    Chathead.FRIENDLY,
                    "In order to be reborn, the phoenix must be burnt alive",
                    "on a funeral pyre woven from the wood of five",
                    "particular trees."
                )
                stage++
            }

            46 -> {
                npc(
                    Chathead.FRIENDLY,
                    "You must weave a basket from the fletched twigs of",
                    "cinnamon, sassafras, ailanthus, cedar and mastic trees."
                )
                stage++
            }

            47 -> {
                npc(
                    Chathead.FRIENDLY,
                    "This basket must be placed on the base of the pyre in",
                    "the phoenix's roost, and then it must be lit."
                )
                stage++
            }

            48 -> {
                npc(
                    Chathead.FRIENDLY,
                    "Usually, you would also need to best the phoenix in",
                    "combat to weaken it, so that it can succumb to the",
                    "flames."
                )
                stage++
            }

            49 -> {
                npc(Chathead.FRIENDLY, "This time, however, the phoenix is already weak and", "dying.")
                stage++
            }

            50 -> {
                npc(
                    Chathead.FRIENDLY,
                    "The phoenix will enter the pyre and be burnt to ashes.",
                    "From these ashes, it will be reborn - young and strong",
                    "again."
                )
                stage++
            }

            51 -> if (getVarbit(player!!, Vars.VARBIT_QUEST_IN_PYRE_NEED_PROGRESS_5761) < 2) {
                // First time
                player(
                    "Oh, I see. I need to search the four corners of the",
                    "world for five trees. Well, I suppose I'd best get",
                    "packing-"
                )
                stage++
            } else {
                // Second time
                npcl(
                    Chathead.HAPPY,
                    "There are specimens of each tree growing inside the phoenix's lair, tended to by the phoenix's thralls in its absence and revived from the trees ashes whenever they die."
                )
                stage++
            }

            52 -> {
                npc(Chathead.HAPPY, "While I understand your concern, that won't be a", "problem at all.")
                stage++
            }

            53 -> {
                player("How so?")
                stage++
            }

            54 -> {
                npc(
                    Chathead.FRIENDLY,
                    "As I have said, the phoenix is an ancient creature with",
                    "some limited power over life and death."
                )
                stage++
            }

            55 -> {
                npc(
                    Chathead.FRIENDLY,
                    "The trees you require are growing inside its very lair,",
                    "and have been for millenia! The phoenix revives them",
                    "from their own ashes each time they die."
                )
                stage++
            }

            56 -> {
                player("That's amazing. What a foresighted creature the", "phoenix is!")
                setVarbit(player!!, Vars.VARBIT_QUEST_IN_PYRE_NEED_PROGRESS_5761, 2, true)
                stage = 58
            }

            58 -> {
                npc(
                    Chathead.FRIENDLY,
                    "Each tree is on a separate level of the lair. You must",
                    "collect the twigs before moving on. It's pointless to",
                    "continue on to a deeper level without having the twigs",
                    "from all the levels before it."
                )
                stage++
            }

            59 -> {
                npc(
                    Chathead.FRIENDLY,
                    "Only fresh twigs will suffice for the ritual. If you leave",
                    "the lair at any time, you will have to go through and",
                    "collect fresh twigs from every tree."
                )
                stage++
            }

            60 -> {
                npc(
                    Chathead.FRIENDLY,
                    "There are some other items required for the ritual that",
                    "you cannot get from inside the lair."
                )
                stage++
            }

            61 -> {
                player("Oh? What would those be then?")
                stage++
            }

            62 -> {
                npc(
                    Chathead.FRIENDLY,
                    "Tools. Secateurs, to prune the trees and gather the",
                    "twigs, a knife to fletch them and a tinderbox to light the",
                    "pyre."
                )
                stage++
            }

            63 -> {
                npc(
                    Chathead.SAD,
                    "Given the circumstances, I'd be happy to give you the",
                    "necessary tools for free. I brought a set to complete the",
                    "ritual myself, but...I'm too old."
                )
                stage++
            }

            64 -> {
                options("Yes, please give me the tools I need.", "No thank you, I will gather the tools myself.")
                stage++
            }

            65 -> when (buttonID) {
                1 -> {
                    player(Chathead.FRIENDLY, "Yes, please give me the tools I need.")
                    stage++
                }

                2 -> {
                    player(Chathead.FRIENDLY, "No thank you, I will gather the tools myself.")
                    stage = 71
                }
            }

            66 -> {
                sendItemDialogue(player!!, Items.SECATEURS_5329, "The priest hands you some secateurs.")
                addItemOrDrop(player!!, Items.SECATEURS_5329, 1)
                stage++
            }

            67 -> {
                sendItemDialogue(player!!, Items.KNIFE_946, "The priest hands you a knife.")
                addItemOrDrop(player!!, Items.KNIFE_946, 1)
                stage++
            }

            68 -> {
                sendItemDialogue(player!!, Items.TINDERBOX_590, "The priest hands you a tinderbox.")
                addItemOrDrop(player!!, Items.TINDERBOX_590, 1)
                stage++
            }

            69 -> {
                npc(Chathead.FRIENDLY, "You should now have all the tools you need for the", "ritual")
                stage++
            }

            70 -> {
                player("Thank you!")
                stage++
            }

            71 -> {
                player("Now, back to my other questions.")
                stage = 35
            }

            72 -> {
                npc(Chathead.FRIENDLY, "The phoenix's lair is a lava-filled cave, guarded by its", "thralls.")
                stage++
            }

            73 -> {
                npc(
                    Chathead.FRIENDLY,
                    "You see, the phoenix has power over life and death that",
                    "is not limited to itself. It has the ability to resurrect",
                    "lesser creatures."
                )
                stage++
            }

            74 -> {
                npc(
                    Chathead.FRIENDLY,
                    "These revived creatures now roam the phoenix's lair,",
                    "guarding it from interlopers during the phoenix's long",
                    "absences."
                )
                stage++
            }

            75 -> {
                npc(
                    Chathead.FRIENDLY,
                    "They usually attack anyone who enters, weeding out",
                    "the weaklings to ensure only the worthy reach the",
                    "phoenix in its roost, deep inside the lair."
                )
                stage++
            }

            76 -> {
                npc(
                    Chathead.FRIENDLY,
                    "I have had a peek inside, however, and the creatures",
                    "seem unusually passive at the moment."
                )
                stage++
            }

            77 -> {
                npc(Chathead.SAD, "Standing out here, I occasionally hear them cry out, as", "if in pain.")
                stage++
            }

            78 -> {
                player("Thanks for the information. Now, back to my other", "questions.")
                stage = 35
            }

            79 -> {
                npc(Chathead.HALF_GUILTY, "Please, help the phoenix. Such a wondrous creature", "should not be taken from this world in this way.")
                stage++
            }

            80 -> {
                player("I'll try my best. I'll be back soon.")
                setVarbit(player!!, Vars.VARBIT_QUEST_IN_PYRE_NEED_PROGRESS_5761, 4, true)
                stage = END_DIALOGUE
            }

            81 -> {
                playerl(Chathead.HALF_ASKING, "I'm a little unsure on what I have to do next. Could I ask you some questions?")
                stage = 35
            }

            100 -> {
                player("Yes, I have!")
                stage++
            }

            101 -> {
                npc(Chathead.FRIENDLY, "The phoenix is saved and you, " + player?.username + ", are a hero", "of nature! As an added bonus, I got to see it. My 50", "years of waiting were not in vain after all!")
                stage++
            }

            102 -> {
                player("Yes, I'm glad you watched all my hard work from a", "comfortable vantage point outside of the lair.")
                stage++
            }

            103 -> {
                npc(Chathead.SAD, "Come now, Player. It wasn't like that. I'm a frail", "old man! What possible good could I have done?")
                stage++
            }

            104 -> {
                player("I suppose you're right.")
                stage++
            }

            105 -> {
                npc(Chathead.FRIENDLY, "Besides, the most important point is that the phoenix is", "saved!")
                stage++
            }

            106 -> {
                player("Oh, that reminds me - she also said to thank you for", "the shrine, and asks when you plan to return her", "trinkets.")
                stage++
            }

            107 -> {
                npc(Chathead.HALF_ASKING, "She...she knew about me?")
                stage++
            }

            108 -> {
                npc(Chathead.SAD, "I should have known. Had I not been welcome in the", "lair, I would have ended up like the rest of them. I was", "a fool to think it was my skill that kept me alive.")
                stage++
            }

            109 -> {
                npc(Chathead.FRIENDLY, "Anyway, " + player?.username + ", I wouldn't expect you to help for", "mere thanks. Here is your reward!")
                stage++
            }

            110 -> {
                end()
                finishQuest(player!!, Quests.IN_PYRE_NEED.questName)
                updateQuestTab(player!!)
            }

            111 -> playerl(Chathead.HALF_ASKING, "I'm a little unsure on what I have to do next. Could I ask you some questions?").also { stage = 36 }


            112 -> playerl(Chathead.NEUTRAL, "I'm doing okay, thanks. Could I ask you some questions?").also { stage++ }

            113 -> npcl(Chathead.HALF_ASKING, "What would you like to ask about?").also { stage++ }

            114 -> options("The phoenix.", "The ritual.", "The phoenix's lair.", "Going back inside.", "No more questions.").also { stage++ }

            115 -> when (buttonID) {
                1 -> {
                    npcl(Chathead.FRIENDLY, "The phoenix is an ancient creature - older than either of us can comprehend.")
                    stage++
                }

                2 -> {
                    npcl(Chathead.FRIENDLY, "The ritual is not that complicated, really; it just requires certain ingredients and a set of dexterous hands.")
                    stage = 121
                }

                3 -> {
                    npcl(Chathead.FRIENDLY, "The phoenix's lair is a lava-filled cave, guarded by its thralls.")
                    stage = 134
                }

                4 -> {
                    npcl(Chathead.FRIENDLY, "Yes, she told me about this a short while ago. I was quite shocked; I didn't realise she was telepathic!")
                    stage = 140
                }

                5 -> {
                    npcl(Chathead.FRIENDLY, "Good day, " + player?.username + ", saviour of the phoenix, hero of Guthix!")
                    stage = 151
                }
            }

            116 -> {
                npcl(Chathead.FRIENDLY, "It is a large, powerful avian creature, surrounded by flames and covered in a fiery plumage. It also has strong magical abilities.")
                stage++
            }

            117 -> {
                npcl(Chathead.FRIENDLY, "Every five hundred years, as it reaches the limits of its lifespan, it returns to its roost to complete a ritual and be reborn.")
                stage++
            }

            118 -> {
                npcl(Chathead.FRIENDLY, "You see, while not truly immortal, the phoenix can be reborn any number of times, so long as it completes its rebirth ritual.")
                stage++
            }

            119 -> {
                npcl(Chathead.HAPPY, "Thanks to you, the phoenix will live on!")
                stage++
            }

            120 -> {
                playerl(Chathead.SUSPICIOUS, "Thanks for the information. Now, back to my other questions.")
                stage++
            }

            121 -> {
                npcl(Chathead.FRIENDLY, "In order to be reborn, the phoenix must be burnt alive on a funeral pyre woven from the wood of five particular trees.")
                stage++
            }

            122 -> {
                npcl(Chathead.FRIENDLY, "You must weave a basket from the fletched twigs of cinnamon, sassafras, ailanthus, cedar and mastic trees.")
                stage++
            }

            123 -> {
                npcl(Chathead.FRIENDLY, "This basket must be placed on the base of the pyre in the phoenix's roost, and then it must be lit.")
                stage++
            }

            124 -> {
                npcl(Chathead.FRIENDLY, "You will need to best the phoenix in combat to weaken it so that it can succumb to the flames.")
                stage++
            }

            125 -> {
                npcl(Chathead.FRIENDLY, "The phoenix will enter the pyre and be burnt to ashes. From these ashes, it will be reborn - young and strong again.")
                stage++
            }

            126 -> {
                npcl(Chathead.FRIENDLY, "There are specimens of each tree growing inside the phoenix's lair, tended to by the phoenix's thralls in its absence and revived from the trees' ashes whenever they die.")
                stage++
            }

            127 -> {
                npcl(Chathead.FRIENDLY, "Each tree is on a separate level of the lair. You must collect the twigs before moving on. It's pointless to continue on to a deeper level without having the twigs from all the levels before it.")
                stage++
            }

            128 -> {
                npcl(Chathead.FRIENDLY, "Only fresh twigs will suffice for the ritual. If you leave the lair at any time, you will have to go through and collect fresh twigs from every tree.")
                stage++
            }

            129 -> {
                npcl(Chathead.FRIENDLY, "There are some other items required for the ritual that you cannot get from inside the lair.")
                stage++
            }

            130 -> {
                playerl(Chathead.SUSPICIOUS, "Oh? What would those be then?")
                stage++
            }

            131 -> {
                npcl(Chathead.FRIENDLY, "Tools. Secateurs, to prune the trees and gather the twigs, a knife to fletch them and a tinderbox to light the pyre.")
                stage++
            }

            132 -> {
                npcl(Chathead.FRIENDLY, "I did bring a bunch of the necessary tools with me, but I sold them to a passing trader once the phoenix was saved...")
                stage++
            }

            133 -> {
                playerl(Chathead.HAPPY, "Thanks for the information. Now, back to my other questions.")
                stage++
            }

            134 -> {
                npcl(Chathead.FRIENDLY, "The phoenix's lair is a lava-filled cave, guarded by its thralls.")
                stage++
            }

            135 -> {
                npcl(Chathead.FRIENDLY, "You see, the phoenix has power over life and death that is not limited to itself. It has the ability to resurrect lesser creatures.")
                stage++
            }

            136 -> {
                npcl(Chathead.FRIENDLY, "These revived creatures now roam the phoenix's lair, guarding it from interlopers during the phoenix's long absences.")
                stage++
            }

            137 -> {
                npcl(Chathead.FRIENDLY, "They attack all who enter, to weed out the weaklings and ensure only the worthy reach the phoenix in its roost, deep inside the cave.")
                stage++
            }

            138 -> {
                playerl(Chathead.HAPPY, "Thanks for the information. Now, back to my other questions.")
                stage++
            }

            139 -> {
                npcl(Chathead.HALF_ASKING, "What would you like to ask about?")
                stage = 114
            }

            140 -> {
                playerl(Chathead.THINKING, "I see. I'm afraid I've forgotten the terms of our agreement.")
                stage++
            }

            141 -> {
                npcl(Chathead.FRIENDLY, "Worry not, " + player?.username + "! I shall remind your tired brain.")
                stage++
            }

            142 -> {
                npcl(Chathead.FRIENDLY, "Once a day, you may enter into the phoenix's lair, and if you make it to the phoenix's roost you may challenge her to combat.")
                stage++
            }

            143 -> {
                npcl(Chathead.FRIENDLY, "You'll need to complete the same ritual as you did when you first helped the phoenix in order for her to appear before you; she will only allow you to fight her if her rebirth is assured.")
                stage++
            }

            144 -> {
                npcl(Chathead.FRIENDLY, "If you defeat the phoenix, she will give you another five quills, which you can use to create Summoning pouches for summoning the phoenix's essence.")
                stage++
            }

            145 -> {
                npcl(Chathead.FRIENDLY, "You should take care on your way through the lair, though; the phoenix's guardians will try their best to defeat you now that their mistress is safe.")
                stage++
            }

            146 -> {
                npcl(Chathead.FRIENDLY, "Once the duel with the phoenix is over and you have said your farewells, you must leave the lair and you will be unable to return until the next day.")
                stage++
            }

            147 -> {
                npcl(Chathead.FRIENDLY, "Immediately after rebirth, the phoenix is small and exhausted. It will quickly regain its former size and strength though, and this is the reason for the day's respite.")
                stage++
            }

            148 -> {
                npcl(Chathead.FRIENDLY, "I think that's everything.")
                stage++
            }

            149 -> {
                playerl(Chathead.HAPPY, "Yes, you covered everything, and in detail. Thank you. Now, back to my other questions.")
                stage++
            }

            150 -> {
                npcl(Chathead.HALF_ASKING, "What would you like to ask about?")
                stage = 114
            }

            151 -> {
                playerl(Chathead.FRIENDLY, "Farewell!")
                stage = END_DIALOGUE
            }
        }
    }
}
