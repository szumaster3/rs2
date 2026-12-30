package content.region.kandarin.feldip_hills.quest.zogre_flesh_eaters.dialogue

import content.data.Quests

import content.data.GameAttributes
import content.region.kandarin.feldip_hills.quest.zogre_flesh_eaters.plugin.ZogreUtils
import content.region.kandarin.yanille.quest.hand_in_the_sand.SandpitCutscene
import content.region.kandarin.yanille.miniquest.returning_clarence.FuneralCutscene
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.IfTopic
import core.game.dialogue.Topic
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.link.TeleportManager
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.map.Location
import core.game.world.repository.Repository
import core.game.world.update.flag.context.Animation
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.*

/**
 * Represents the Zavistic Rarve dialogue file (Zogre flesh eaters).
 */
class ZavisticRarveDialogues : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        val p = player!!
        npc = NPC(NPCs.ZOGRE_HUMAN_ZAVISTIC_RARVE_2059)
        val questComplete = getVarbit(p, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 14 || getQuestStage(p, Quests.ZOGRE_FLESH_EATERS.questName) == 100
        val zogreProgress = isQuestInProgress(p, Quests.ZOGRE_FLESH_EATERS.questName, 1, 99)
        val canStartMiniQuest = questComplete && isQuestComplete(p, Quests.THE_HAND_IN_THE_SAND.questName)
        val miniquestComplete = getVarbit(p, Vars.VARBIT_MINIQUEST_RETURNING_CLARENCE_PROGRESS_4054) == 1
        val hasMiniQuestDiaryItem = inInventory(p, Items.UNLOCKED_DIARY_11762)
        val hasBlackPrism = inInventory(p, Items.BLACK_PRISM_4808) && !getAttribute(p, ZogreUtils.TALK_ABOUT_BLACK_PRISM, false)
        val hasTornPage = inInventory(p, Items.TORN_PAGE_4809) && !getAttribute(p, ZogreUtils.TALK_ABOUT_TORN_PAGE, false)
        val usedTankard = inInventory(p, Items.DRAGON_INN_TANKARD_4811) && !getAttribute(p, ZogreUtils.TALK_ABOUT_TANKARD, false)
        val hasOrLostStrangePotion = getAttribute(p, ZogreUtils.TALK_WITH_ZAVISTIC_DONE, false)
        val saleBlackPrism = questComplete && inInventory(p, Items.BLACK_PRISM_4808)
        val handProgress = getQuestStage(player!!, Quests.THE_HAND_IN_THE_SAND.questName)
        val handVarbit = getVarbit(player!!, Vars.VARBIT_QUEST_THE_HAND_IN_THE_SAND_PROGRESS_1527)
        val hasScryingOrb = inInventory(player!!, Items.MAGICAL_ORB_6950) || inBank(player!!, Items.MAGICAL_ORB_6950)
        val hasScryingOrbA = inInventory(player!!, Items.MAGICAL_ORB_A_6951) || inBank(player!!, Items.MAGICAL_ORB_A_6951)
        val hasVisitedEntrana = inInventory(player!!, Items.WIZARDS_HEAD_6957) || inBank(player!!, Items.WIZARDS_HEAD_6957)

        when (stage) {
            START_DIALOGUE -> if(getAttribute(player!!, ZogreUtils.NPC_ACTIVE, false)) {
                if (isQuestComplete(player!!, Quests.THE_HAND_IN_THE_SAND.questName)) {
                    npcl(Chathead.NEUTRAL, "What are you doing... Oh, it's you... sorry... didn't realise... what can I do for you?"). also { stage = 3 }
                } else {
                    npcl(Chathead.NEUTRAL, "What are you doing ringing that bell?! Don't you think some of us have work to do?").also { stage = 1 }
                }
            } else {
                npcl(Chathead.NEUTRAL, "What are you doing bothering me? Don't you think some of us have work to do?").also { stage = 2 }
            }
            1 -> playerl("I thought you were here to help?").also { stage = 3 }
            2 -> playerl("But I was told to ring the bell if I wanted some attention.").also { stage = 4 }

            3 -> npcl("Well... I am, I suppose, anyway... we're very busy here, hurry up, what do you want?").also { stage = 5 }
            4 -> npcl("Well...anyway...we're very busy here, hurry up what do you want?").also { stage = 5 }
            5 -> when {

                // MINIQUEST

                canStartMiniQuest -> showTopics(
                    Topic("I'm here about the sicks...err Zogres", 13, true),
                    Topic("I have a rather sandy problem that I'd like to palm off on you.",  if (miniquestComplete) 18 else 16)
                )

                hasMiniQuestDiaryItem -> {
                    playerl(Chathead.HALF_ASKING, "I have a rather sandy problem that I'd like to palm off on you.")
                    stage = 57
                }

                // HAND IN THE SAND

                handProgress == 2 -> if(!inInventory(player!!, Items.BEER_SOAKED_HAND_6946)){
                    sendDialogue(player!!, "Maybe you should have the hand with you before speaking to Zavistic.").also { stage = END_DIALOGUE }
                } else {
                    sendItemDialogue(player!!, Items.BEER_SOAKED_HAND_6946, "You wave the hand at the wizard.")
                    stage = 145
                }

                handProgress == 3 -> {
                    npcl(Chathead.HALF_GUILTY, "Did you find out who killed Clarence yet?")
                    stage = 156
                }

                handProgress == 6 || handVarbit == 3 -> {
                    if(!hasScryingOrb) {
                        player("I've lost my magical scrying orb!")
                        stage = 165
                    } else {
                        playerl(Chathead.NEUTRAL, "I talked to Bert and found something very strange about his hours.")
                        stage = 157
                    }
                }

                handVarbit == 5 -> {
                    npcl(Chathead.HALF_ASKING, "Have you made the serum and talked to Sandy yet?")
                    stage = 173
                }

                handProgress in 7..10 -> if(!hasScryingOrbA) {
                    playerl("I got the whole story from Sandy... but I lost the orb.")
                    stage = 174
                } else {
                    sendItemDialogue(player!!, Items.MAGICAL_ORB_A_6951, "You hand the magical scrying orb to the Wizard and watch as the recording is played back.")
                    stage = 177
                }

                handProgress == 11 -> if(!inInventory(player!!, Items.BUCKET_OF_SAND_1783) && !inInventory(player!!, Items.EARTH_RUNE_557, 5)) {
                    npcl(Chathead.THINKING, "You really mean you forgot? Bring me 5 earth runes and 1 bucket of sand to help stop that moneygrabbing Sandy!").also { stage = END_DIALOGUE }
                } else {
                    removeItem(player!!, Items.BUCKET_OF_SAND_1783)
                    removeItem(player!!, Item(Items.EARTH_RUNE_557, 5))
                    playerl(Chathead.HAPPY, "I've brought what you wanted, what are you going to do?")
                    stage = 180
                }

                handProgress == 13 -> if(!hasVisitedEntrana) {
                    npcl(Chathead.HALF_ASKING, "Did you visit the Entrana sandpit yet? Ask the worker there if he's found an arm or a leg.")
                    stage = 182
                } else {
                    removeItem(player!!, Items.WIZARDS_HEAD_6957)
                    sendItemDialogue(player!!, Items.WIZARDS_HEAD_6957, "You show the wizard the head.")
                    stage = 183
                }

                // ZOGRE FLESH EATERS & RETURNING CLARENCE

                usedTankard -> {
                    player(Chathead.HALF_GUILTY, "Well, I found this...")
                    stage = 109
                }

                hasBlackPrism && hasTornPage -> {
                    playerl(Chathead.HALF_GUILTY, "There's some undead ogre activity over at Jiggig, I've found some clues, I wondered if you'd have a look at them.")
                    stage = 112
                }

                hasBlackPrism -> if (getAttribute(player!!, ZogreUtils.TALK_WITH_ZAVISTIC_DONE, false)) {
                    playerl(Chathead.FRIENDLY, "I found this black prism at Jiggig where the undead ogre activity was happening?")
                    stage = 131
                } else {
                    playerl(Chathead.HALF_GUILTY, "There's some undead ogre activity over at 'Jiggig', and the ogres have asked me to look into it. I think I've found a clue and I wonder if you could take a look at it for me?")
                    stage = 128
                }

                saleBlackPrism -> {
                    sendDialogue(player!!, "You show the black prism to Zavistic.")
                    stage = 134
                }

                hasTornPage -> {
                    playerl(Chathead.HALF_GUILTY, "There's some undead ogre activity over at Jiggig, I've found a clue that you may be able to help with.")
                    stage = 142
                }

                hasOrLostStrangePotion && !getAttribute(p, ZogreUtils.SITHIK_TURN_INTO_OGRE, false) -> if (!inInventory(player!!, ZogreUtils.STRANGE_POTION) && !inBank(p, ZogreUtils.STRANGE_POTION)) {
                    playerl(Chathead.FRIENDLY, "Well, actually, I've lost it, could I have another one please?")
                    stage = 104
                } else {
                    playerl(Chathead.FRIENDLY, "No, not yet, what was I supposed to do again?")
                    stage = 106
                }

                zogreProgress -> {
                    val opts = if (getAttribute(player!!, ZogreUtils.TALK_ABOUT_SIGN_PORTRAIT, false)) {
                        listOf("What did you say I should do?", "Where is Sithik?", "I have some items that I'd like you to look at.", "I want to ask about the Magic Guild.", "Sorry, I have to go.")
                    } else {
                        listOf("What did you say I should do?", "Where is Sithik?", "I want to ask about the Magic Guild.", "Sorry, I have to go.")
                    }
                    options(*opts.toTypedArray())
                    stage = 70
                }

                else -> {
                    showTopics(
                        Topic("What is there to do in the Wizards' Guild?", 8, false),
                        Topic("What are the requirements to get in the Wizards' Guild?", 10, false),
                        Topic("What do you do in the Guild?", 11, false),
                        IfTopic(Chathead.HALF_ASKING, "Can you help me more?", 166, handProgress == 7, false),
                        Topic("Ok, thanks.", END_DIALOGUE, false)
                    )
                }
            }

            // 6 -> options("What is there to do in the Wizards' Guild?", "What are the requirements to get in the Wizards' Guild?", "What do you do in the Guild?", "Ok, thanks.").also { stage++ }

            7 -> when (buttonID) {
                1 -> playerl(Chathead.HALF_GUILTY, "What is there to do in the Wizards' Guild?").also { stage++ }
                2 -> playerl(Chathead.HALF_GUILTY, "What are the requirements to get in the Wizards' Guild?").also { stage = 10 }
                3 -> playerl(Chathead.HALF_GUILTY, "What do you do in the Guild?").also { stage = 11 }
                4 -> playerl(Chathead.HALF_GUILTY, "Ok, thanks.").also { stage = END_DIALOGUE }
            }

            8 -> npcl(Chathead.HALF_GUILTY, "This is the finest wizards' establishment in the land. We have magic portals to the other towers of wizardry around Gielinor. We have a particularly wide collection of runes in our rune shop.").also { stage++ }
            9 -> npcl(Chathead.HALF_GUILTY, "We sell some of the finest mage robes in the land and we have a training area full of zombies for you to practice your magic on.").also { stage = 5 }
            10 -> npcl(Chathead.HALF_GUILTY, "You need a Magic level of 66, the high magic energy level is too dangerous for anyone below that level.").also { stage = 5 }
            11 -> npcl(Chathead.HALF_GUILTY, "I'm the Grand Secretary for the Wizards' Guild, I have lots of correspondence to keep up with, as well as attending to the discipline of the more problematic guild members.").also { stage = 5 }

            // 12 -> showTopics(
            //     Topic("I'm here about the sicks...err Zogres", 13, true),
            //     Topic("I have a rather sandy problem that I'd like to palm off on you.",
            //         if(miniquestComplete) 18 else 16, true
            //     )
            // )
            13 -> npcl(Chathead.FRIENDLY, "Don't you worry about Sithik, he's not likely to be moving from his bed for a long time. When he eventually does get better, he's going to be sent before a disciplinary tribunal, then we'll sort out what's what.").also { stage++ }
            14 -> playerl(Chathead.FRIENDLY, "Thank you for your help with all of this.").also { stage++ }
            15 -> npcl(Chathead.FRIENDLY, "Ooohh, no thanks required. It's I who should be thanking you my friend...your investigative mind has shown how vigilant we really should be for this type of evil use of the magical arts.").also { stage = 5 }
            16 -> if(!inInventory(player!!, Items.HAND_11763)) {
                npc(Chathead.FRIENDLY, "Thank you so much for helping to bring Clarence home", "and lock up his murderer! I only wish we could find", "the rest of him to truly put him to rest.").also { stage++ }
            } else if(hasRequirement(player!!, Quests.BACK_TO_MY_ROOTS.questName, false)) {
                npc(Chathead.FRIENDLY, "Thank you so much for helping to bring Clarence home", "and lock up his murderer! I only wish we could find", "the rest of him to truly put him to rest.").also { stage = 41 }
            } else if(getAttribute(player!!,GameAttributes.RETURNING_CLARENCE_CHECKPOINT, false)) {
                npc(Chathead.FRIENDLY, "Thank you so much for helping to bring Clarence home", "and lock up his murderer! I only wish we could find", "the rest of him to truly put him to rest.").also { stage = 49 }
            } else {
                player("I think...that I might have found something.").also { stage = 26 }
            }
            17 -> player(Chathead.HALF_ASKING, "I'll see what I can do, I'm sure I saw a hand", "somewhere...If I find it I'll give it to you.").also { stage = 5 }
            18 -> npcl(Chathead.FRIENDLY, "It's so good to have Clarence back in mostly one piece.").also { stage++ }
            19 -> player(Chathead.HALF_ASKING, "Back?").also { stage++ }
            20 -> npcl(Chathead.FRIENDLY, "Yes indeed: he may not be alive, but he is buried in the grounds of the Wizards' Guild here. So he is back with us. All thanks to you.").also { stage++ }
            21 -> player(Chathead.HALF_ASKING, "Pleased I could lend a hand.").also { stage++ }
            22 -> npcl(Chathead.FRIENDLY, "That was an incredibly bad pun. You know that puns are the lowest form of wheat?").also { stage++ }
            23 -> playerl(Chathead.HALF_ASKING, "Sorry, I don't seem to be able to help myself... I appear to have lost my head.").also { stage++ }
            24 -> npcl(Chathead.FRIENDLY, "ARG! Another! Away with you!").also { stage++ }
            25 -> player(Chathead.HALF_ASKING, "But...").also { stage = 5 }
            26 -> npcl(Chathead.FRIENDLY, "Oh? What's that?").also { stage++ }
            27 -> {
                val items = listOf(
                    Items.TORSO_11765,
                    Items.LEFT_ARM_11766,
                    Items.RIGHT_ARM_11767,
                    Items.LEFT_LEG_11768,
                    Items.RIGHT_LEG_11769,
                    Items.FOOT_11764
                )

                for (item in items) {
                    if (inInventory(player!!, item)) {
                        player!!.inventory.remove(Item(item, 1))
                        val message = when(item) {
                            Items.LEFT_ARM_11766 -> "You give the left arm to Zavistic."
                            Items.RIGHT_ARM_11767 -> "You pass the right arm to Zavistic."
                            Items.LEFT_LEG_11768 -> "You present the left leg to Zavistic."
                            Items.RIGHT_LEG_11769 -> "You thrust the right leg at Zavistic who almost doesn't catch it"
                            Items.TORSO_11765 -> "You bodily heave the torso out of your pack to the wizard's astonishment."
                            Items.FOOT_11764 -> "You wave the foot in an amusing manner at Zavistic who turns a satisfying shade of pale until you foot the bill and hand it over."
                            else -> ""
                        }
                        if (message.isEmpty()) continue
                        sendDialogue(player!!, message)
                    }
                }
                setAttribute(player!!, GameAttributes.RETURNING_CLARENCE_CHECKPOINT, true)
                stage = 34
            }
            28 -> npc(Chathead.NEUTRAL, "In the sand?").also { stage++ }
            29 -> player(Chathead.NEUTRAL, "No.").also { stage++ }
            30 -> npc(Chathead.NEUTRAL, "On your arm?").also { stage++ }
            31 -> player("Err, no, I mean, yes...but...no.").also { stage++ }
            32 -> npc(Chathead.NEUTRAL, "Oh my, it really does sound like you've lost your head", "and are a bit shaken up!").also { stage++ }
            33 -> player("Wouldn't you be? It was in a package in the RPDT in", "Ardougne. But I have it here with me.").also { stage++ }
            34 -> sendItemDialogue(player!!, Items.HAND_11763, "You show the hand to Zavistic.").also { stage++ }
            35 -> npc(Chathead.EXTREMELY_SHOCKED, "It's...It's Clarence. I shall keep it with the rest of him...if", "we can find enough, we can finally put him to rest.").also { stage++ }
            36 -> player("You mean, you didn't already burn him...or, at least,", "what y ou had of him?").also { stage++ }
            37 -> npc(Chathead.EXTREMELY_SHOCKED, "Oh no, that would be terrible! We must find as much", "as we can before we bury him so that he go whole", "to the Wizards' Great Hall.").also { stage++ }
            38 -> player("Right. Are all wizards a little potty?").also { stage++ }
            39 -> player!!.dialogueInterpreter.sendItemMessage(Items.HAND_11763, "You hand over the hand and get a weird sense of déja", "vu.").also { stage++ }
            40 -> if(removeItem(player!!, Items.HAND_11763)) {
                npc("Thank you for helping us, please see if you can find", "any more of him.")
                stage = END_DIALOGUE
            } else end()
            41 -> player("I'll see what I can do, I'm sure I saw some other body", "parts somewhere...If I find any I'll give them to you.").also { stage = 5 }

            42 -> npcl(Chathead.FRIENDLY, "Than you so much for returning Clarence to us. Despite the lack of his foot we shall go ahead with the burial soon. We must find some more evidence against that scoundrel Sandy first, though. Take a look around his office, would you? See what you can dig up.").also { stage++ }
            43 -> playerl(Chathead.HALF_ASKING, "You're welcome ... but why on earth do we need more evidence? Surely we solved that when he got arrested?").also { stage++ }
            44 -> npcl(Chathead.FRIENDLY, "I would agree with you, but the courts want more evidence to have a trial.").also { stage++ }
            45 -> player(Chathead.HALF_ASKING, "Is this the court in Seer's Village?").also { stage++ }
            46 -> npcl(Chathead.FRIENDLY, "Yes indeed, we have heard good things of them.").also { stage++ }
            47 -> player(Chathead.HALF_ASKING, "Yes, they appeared to be very fair.").also { stage++ }
            48 -> npcl(Chathead.FRIENDLY, "A very fair one ... so prove us right, find that evidence! There must be something. We need time to prepare the burial anyway: digging a hole for a coffin is a grave matter. I can teleport you there if you're ready, but only once as I'm very busy.").also { stage++ }
            49 -> options("Yes, I'm ready to go.", "I'm not ready yet. I'll be back.").also { stage++ }
            50 -> when(buttonID) {
                1 -> player(Chathead.HALF_ASKING, "Yes, I'm ready to go.").also { stage++ }
                2 -> player("I'm not ready yet. I'll be back.").also { stage = END_DIALOGUE }
            }
            51 -> npcl(Chathead.FRIENDLY, "Okay, just click your heels three times and you'll be there.").also { stage++ }
            52 -> player(Chathead.SCARED, "Err ... what?").also { stage++ }
            53 -> npcl(Chathead.LAUGH, "Only joking, there was a girl last week who believed me, but she disappeared before I could teleport her!").also { stage++ }
            54 -> {
                end()
                val rarve = Repository.findNPC(NPCs.ZOGRE_HUMAN_ZAVISTIC_RARVE_2059)
                rarve?.face(player)
                rarve?.animate(Animation(Animations.HUMAN_CASTZAP_707))
                teleport(player!!, Location.create(2789, 3175, 0), TeleportManager.TeleportType.RANDOM_EVENT_OLD, 2)
            }

            // 55 -> npcl(Chathead.FRIENDLY, "What are you doing... Oh, it's you ... sorry ... didn't realise. What can I do for you?").also { stage++ }
            // 56  -> player(Chathead.HALF_ASKING, "I have a rather sandy problem that I'd like to palm off on you.").also { stage++ }
            57  -> npcl(Chathead.FRIENDLY, "Do you have anything we can use against that rotten murderer Sandy?").also { stage++ }
            58  -> player(Chathead.HALF_ASKING, "I'm sure I could find a sword somewhere ...").also { stage++ }
            59  -> npcl(Chathead.FRIENDLY, "No, no. I mean evidence!").also { stage++ }
            60  -> player(Chathead.HALF_ASKING, "As a matter of fact, yes. I have his diary!").also { stage++ }
            61  -> npcl(Chathead.FRIENDLY, "How does that help us? Surely you wouldn't record that kind of thing in your diary? 'Dear Diary, today I killed a wonderful, talented wizard ... ' that would be silly!").also { stage++ }
            62  -> playerl(Chathead.HALF_ASKING, "Actually, he did! I think he was a few buckets short of a full sandpit.").also { stage++ }
            63  -> npcl(Chathead.FRIENDLY, "Well, that's the evidence we need then!").also { stage++ }
            64 -> sendItemDialogue(player!!, Items.UNLOCKED_DIARY_11762, "You hand over the diary and Zavistic hands you some runes as a reward.").also {
                removeItem(player!!, Items.UNLOCKED_DIARY_11762)
                stage++
            }
            65 -> npcl(Chathead.FRIENDLY, "This will definitely put Sandy away. Now that we have this we can bury Clarence. For all your hard work you are invited to the ceremony.").also { stage++ }
            66 -> options("Sure. I'd be honoured to attend.", "I'll be back in a bit.").also { stage++ }
            67 -> when(buttonID){
                1 -> player(Chathead.FRIENDLY, "Sure. I'd be honoured to attend.").also { stage++ }
                2 -> player("I'll be back in a bit.").also { stage = END_DIALOGUE }
            }

            68 -> player?.let { p ->
                if (!getAttribute(p, GameAttributes.RETURNING_CLARENCE_COMPLETE, false)) {
                    setAttribute(p, GameAttributes.RETURNING_CLARENCE_COMPLETE, true)
                    rewardXP(p, Skills.MAGIC, 10000.0)
                    addItemOrBank(p, Items.BLOOD_RUNE_565, 200)
                    addItemOrBank(p, Items.LAW_RUNE_563, 100)
                }
                FuneralCutscene(p).start(true)
            }

            // 69 -> if (getAttribute(player!!, ZogreUtils.TALK_ABOUT_SIGN_PORTRAIT, false)) {
            //     options("What did you say I should do?", "Where is Sithik?", "I have some items that I'd like you to look at.", "I want to ask about the Magic Guild.", "Sorry, I have to go.").also { stage++ }
            // } else {
            //     options("What did you say I should do?", "Where is Sithik?", "I want to ask about the Magic Guild.", "Sorry, I have to go.").also { stage++ }
            // }

            70 -> if (getAttribute(player!!, ZogreUtils.TALK_ABOUT_SIGN_PORTRAIT, false)) {
                when (buttonID) {
                    1 -> playerl(Chathead.HALF_GUILTY, "What did you say I should do?").also { stage++ }
                    2 -> playerl(Chathead.HALF_GUILTY, "Where is Sithik?").also { stage = 71 }
                    3 -> player("I have some items that I'd like you to look at.").also { stage = 75 }
                    4 -> playerl(Chathead.HALF_GUILTY, "I want to ask about the Magic Guild.").also { stage = 5 }
                    5 -> playerl(Chathead.HALF_GUILTY, "Sorry, I have to go.").also { stage = END_DIALOGUE }
                }
            } else {
                when (buttonID) {
                    1 -> playerl(Chathead.HALF_GUILTY, "What did you say I should do?").also { stage++ }
                    2 -> playerl(Chathead.HALF_GUILTY, "Where is Sithik?").also { stage = 71 }
                    3 -> playerl(Chathead.HALF_GUILTY, "I want to ask about the Magic Guild.").also { stage = 5 }
                    4 -> playerl(Chathead.HALF_GUILTY, "Sorry, I have to go.").also { stage = END_DIALOGUE }
                }
            }

            71 -> npcl(Chathead.HALF_GUILTY, "You should go and have a chat with Sithik Ints, he's in that house just to the north.").also { stage++ }
            72 -> npcl(Chathead.HALF_GUILTY, "He's a lodger and has a room upstairs. Just tell him that I sent you to see him. He should be fine once you've mentioned my name.").also { stage = END_DIALOGUE }
            73 -> npcl(Chathead.HALF_GUILTY, "He's in that house just to the north, less than a few seconds walk away. He's a lodger and has a room upstairs...he's not very well though.").also { stage = END_DIALOGUE }
            74 -> playerl(Chathead.HALF_GUILTY, "Sure...I mean, I'll try if I remember.").also { stage = END_DIALOGUE }

            75 -> when {
                inInventory(player!!, Items.NECROMANCY_BOOK_4837) && !getAttribute(player!!, ZogreUtils.TALK_AGAIN_1, false) ->
                    sendItemDialogue(player!!, Items.NECROMANCY_BOOK_4837, "You show the Necromancy book to Zavistic.").also { stage++ }

                inInventory(player!!, Items.BOOK_OF_H_A_M_4829) && !getAttribute(player!!, ZogreUtils.TALK_AGAIN_2, false) ->
                    sendItemDialogue(player!!, Items.BOOK_OF_H_A_M_4829, "You show the HAM book to Zavistic.").also { stage = 80 }

                inInventory(player!!, Items.DRAGON_INN_TANKARD_4811) && !getAttribute(player!!, ZogreUtils.TALK_AGAIN_3, false) ->
                    sendItemDialogue(player!!, Items.DRAGON_INN_TANKARD_4811, "You show the dragon Inn Tankard to Zavistic.").also { stage = 82 }

                inInventory(player!!, ZogreUtils.UNREALIST_PORTRAIT) && !getAttribute(player!!, ZogreUtils.TALK_AGAIN_4, false) ->
                    player("Look, I made a portrait of Sithik.").also { stage = 84 }

                inInventory(player!!, ZogreUtils.REALIST_PORTRAIT) && !getAttribute(player!!, ZogreUtils.TALK_AGAIN_5, false) ->
                    sendItemDialogue(player!!, ZogreUtils.REALIST_PORTRAIT, "You show the portrait of Sithik to Zavistic.").also { stage = 86 }

                inInventory(player!!, ZogreUtils.SIGNED_PORTRAIT) && !getAttribute(player!!, ZogreUtils.TALK_AGAIN_6, false) ->
                    sendItemDialogue(player!!, ZogreUtils.SIGNED_PORTRAIT, "You show the signed portrait of Sithik to Zavistic.").also { stage = 87 }

                else -> {
                    end()
                    val evidence = intArrayOf(Items.NECROMANCY_BOOK_4837, Items.BOOK_OF_H_A_M_4829, Items.DRAGON_INN_TANKARD_4811, ZogreUtils.SIGNED_PORTRAIT)
                    if (getVarbit(p, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) !in 1..5 || evidence.any { !inInventory(p, it) }) {
                        sendDialogue(p, "You have not collected all the evidence yet.")
                        return
                    }
                    if (!p.inventory.remove(*evidence.map { Item(it) }.toTypedArray())) return
                    removeAttributes(
                        player!!,
                        ZogreUtils.TALK_AGAIN_1,
                        ZogreUtils.TALK_AGAIN_2,
                        ZogreUtils.TALK_AGAIN_3,
                        ZogreUtils.TALK_AGAIN_4,
                        ZogreUtils.TALK_AGAIN_5,
                        ZogreUtils.TALK_AGAIN_6
                    )
                    sendItemDialogue(
                        player!!,
                        ZogreUtils.STRANGE_POTION,
                        "Zavistic hands you a strange looking potion bottle and takes all the evidence you've accumulated so far."
                    )
                    setAttribute(player!!, ZogreUtils.TALK_WITH_ZAVISTIC_DONE, true)
                    setVarbit(player!!, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487, 6, true)
                    addItemOrDrop(player!!, ZogreUtils.STRANGE_POTION)
                }
            }

            76 -> player("I have this necromancy book as evidence that Sithik is", "involved with the undead ogres at Jiggig.").also { stage++ }
            77 -> if (getAttribute(player!!, ZogreUtils.TALK_ABOUT_NECRO_BOOK, false)) {
                npcl(Chathead.FRIENDLY, "Yeah, you've shown me this before...if this is all the evidence you have?").also { stage = 92 }
            } else {
                npc("Ok, so he's researching necromancy...it doesn't mean", "anything in itself.").also { stage++ }
            }

            78 -> player("Yes, but if you look, you can see that there is a half", "torn page which matches the page I found at Jiggig.").also { stage++ }
            79 -> npc("Hmm, yes, but someone could have stolen that from him", "and then gone and cast it without his permission or to", "try and deliberately implicate him.").also {
                setAttribute(player!!, ZogreUtils.TALK_AGAIN_1, true)
                setAttribute(player!!, ZogreUtils.TALK_ABOUT_NECRO_BOOK, true)
                stage = 75
            }

            80 -> playerl(Chathead.FRIENDLY, "Look, this book proves that Sithik hates all monsters and most likely Ogres with a passion.").also { stage++ }
            81 -> if (getAttribute(player!!, ZogreUtils.TALK_ABOUT_NECRO_BOOK, false)) {
                npcl(Chathead.FRIENDLY, "Yeah, you've shown me this before...if this is all the evidence you have?").also { stage = 95 }
            } else {
                npcl(Chathead.FRIENDLY, "So what, hating monsters isn't a crime in itself...although I suppose that it does give a motive if Sithik was involved. On its own, it's not enough evidence though.").also {
                    setAttribute(player!!, ZogreUtils.TALK_AGAIN_2, true)
                    setAttribute(player!!, ZogreUtils.TALK_AGAIN_ABOUT_HAM_BOOK, true)
                    stage = 75
                }
            }

            82 -> player("This is the tankard I found on the remains of Brentle", "Vahn!").also { stage++ }
            83 -> if (getAttribute(player!!, ZogreUtils.TALK_ABOUT_TANKARD_AGAIN, false)) {
                npcl(Chathead.FRIENDLY, "Yeah, you've shown me this before...if this is all the evidence you have?").also { stage = 99 }
            } else {
                npc("That doesn't mean anything in itself, you could have", "gotten that from anywhere. Even from the Dragon Inn", "tavern! There isn't anything to link Brentle Vahn with", "Sithik Ints.").also {
                    setAttribute(player!!, ZogreUtils.TALK_AGAIN_3, true)
                    stage = 75
                }
            }

            84 -> sendItemDialogue(player!!, ZogreUtils.UNREALIST_PORTRAIT, "You show the sketch...").also { stage++ }
            85 -> npcl(Chathead.FRIENDLY, "Who the demonikin is that? Is it meant to be a portrait of Sithik, it doesn't look anything like him!").also {
                setAttribute(player!!, ZogreUtils.TALK_AGAIN_4, true)
                stage = 75
            }

            86 -> npcl(Chathead.FRIENDLY, "Hmm, great...but I already know what he looks like!").also {
                setAttribute(player!!, ZogreUtils.TALK_AGAIN_5, true)
                stage = 75
            }

            87 -> playerl(Chathead.FRIENDLY, "This is a portrait of Sithik, signed by the landlord of the Dragon Inn saying that he saw Sithik and Brentle Vahn together.").also {
                setAttribute(player!!, ZogreUtils.TALK_AGAIN_5, true)
                stage++
            }

            88 -> npcl(Chathead.FRIENDLY, "Hmmm, well that is interesting.").also { stage++ }
            89 -> npcl(Chathead.FRIENDLY, "However, there isn't enough evidence for me to take the issue further at this point. If you find any further evidence bring it to me.").also { stage++ }
            90 -> npcl(Chathead.FRIENDLY, "And I'm starting to think that Sithik may be involved. Here, take this potion and give some to Sithik.").also { stage++ }
            91 -> npcl(Chathead.FRIENDLY, "It'll bring on a change which should solicit some answers - tell him the effects won't revert until he's told the truth.").also {
                setAttribute(player!!, ZogreUtils.TALK_AGAIN_6, true)
                stage = 75
            }

            92 -> playerl(Chathead.FRIENDLY, "Please just look at it again...").also { stage++ }
            93 -> npcl(Chathead.FRIENDLY, "Ok, let me look then.").also { stage++ }
            94 -> npc(Chathead.FRIENDLY, "Ok, so he's researching necromancy...it doesn't mean", "anything in itself.").also { stage = 78 }
            95 -> playerl(Chathead.FRIENDLY, "Please just look at it again...").also { stage++ }
            96 -> npcl(Chathead.FRIENDLY, "Ok, let me look then.").also { stage++ }
            97 -> sendItemDialogue(player!!, Items.BOOK_OF_H_A_M_4829, "You show the HAM book to Zavistic, he looks through it again.").also { stage++ }
            98 -> npcl(Chathead.FRIENDLY, "So what, hating monsters isn't a crime in itself...although I suppose that it does give a motive if Sithik was involved. On its own, it's not enough evidence though.").also {
                setAttribute(player!!, ZogreUtils.TALK_AGAIN_2, true)
                stage = 75
            }

            99 -> playerl(Chathead.FRIENDLY, "Please just look at it again...").also { stage++ }
            100 -> npcl(Chathead.FRIENDLY, "Ok, let me look then.").also { stage++ }
            101 -> sendItemDialogue(player!!, Items.DRAGON_INN_TANKARD_4811, "You show the tankard to Zavistic, he looks at it again.").also { stage++ }
            102 -> npc("That doesn't mean anything in itself, you could have", "gotten that from anywhere. Even from the Dragon Inn", "tavern! There isn't anything to link Brentle Vahn with", "Sithik Ints.").also {
                setAttribute(player!!, ZogreUtils.TALK_AGAIN_3, true)
                stage = 75
            }

            // 103 -> if (!inInventory(player!!, ZogreUtils.STRANGE_POTION)) {
            //     playerl(Chathead.FRIENDLY, "Well, actually, I've lost it, could I have another one please?").also { stage++ }
            // } else {
            //     playerl(Chathead.FRIENDLY, "No, not yet, what was I supposed to do again?").also { stage = 106 }
            // }

            104 -> npcl(Chathead.HALF_GUILTY, "Sure, but don't lose it this time.").also { stage++ }
            105 -> {
                end()
                if (inInventory(p, ZogreUtils.STRANGE_POTION) || inBank(p, ZogreUtils.STRANGE_POTION) || getAttribute(p, ZogreUtils.SITHIK_TURN_INTO_OGRE, false)) return
                if (freeSlots(player!!) < 1) {
                    sendItemDialogue(player!!, ZogreUtils.STRANGE_POTION, "Zavistic hands you a bottle of strange potion, but you don't have enough room to take it.")
                } else {
                    sendItemDialogue(player!!, ZogreUtils.STRANGE_POTION, "Zavistic hands you a bottle of strange potion.")
                    addItem(player!!, ZogreUtils.STRANGE_POTION)
                }
            }

            106 -> npcl(Chathead.FRIENDLY, "Try to use the potion on Sithik somehow, he should undergo an interesting transformation, though you'll probably want to leave the house in case there are any side effects. Then go back and question Sithik and tell").also { stage++ }
            107 -> npcl(Chathead.FRIENDLY, "him the effects won't wear off until he tells the truth. In fact, that's not exactly true, but I'm sure it'll be an extra incentive to get him to be honest.").also { stage = 5 }

            // 108 -> player(Chathead.HALF_GUILTY, "Well, I found this...").also { stage++ }

            109 -> sendItemDialogue(player!!, Items.DRAGON_INN_TANKARD_4811, "You show the tankard to Zavistic.").also { stage++ }
            110 -> npcl(Chathead.THINKING, "Hmmm, no, that's not really associated with this to be honest.").also {
                setAttribute(player!!, ZogreUtils.TALK_ABOUT_TANKARD, true)
                stage = 5
            }

            // 111 -> playerl(Chathead.HALF_GUILTY, "There's some undead ogre activity over at Jiggig, I've found some clues, I wondered if you'd have a look at them.").also { stage++ }

            112 -> sendDoubleItemDialogue(player!!, Items.BLACK_PRISM_4808, Items.TORN_PAGE_4809, "You show the prism and the necromantic half page to the aged wizard.").also { stage++ }
            113 -> npcl(Chathead.HALF_GUILTY, "Hmmm, now this is interesting! Where did you get these from?").also { stage++ }
            114 -> playerl(Chathead.HALF_GUILTY, "I got them from a nearby Ogre tomb, it's recently been infested with zombie ogres and I'm trying to work out what happened there.").also { stage++ }
            115 -> npcl(Chathead.HALF_GUILTY, "This is very troubling Player, very troubling indeed.").also { stage++ }
            116 -> npcl(Chathead.HALF_GUILTY, "While it's permitted for learned members of our order to research the 'dark arts', it's absolutely forbidden to make use of such magic.").also { stage++ }
            117 -> playerl(Chathead.HALF_GUILTY, "Do you have any leads on people that I might talk to regarding this?").also { stage++ }
            118 -> npcl(Chathead.HALF_GUILTY, "Well a wizard by the name of 'Sithik Ints' was doing some research in this area. He may know something about it.").also { stage++ }
            119 -> npcl(Chathead.HALF_GUILTY, "He's lodged at that guest house to the North, though he's ill and isn't able to leave his room.").also { stage++ }
            120 -> npcl(Chathead.HALF_GUILTY, "Why not go and talk to him, poke around a bit and see if anything comes up. Let me know how you get on. However,").also { stage++ }
            121 -> npcl(Chathead.HALF_GUILTY, "I doubt that 'Sithik' had anything to do with it. There's a severe penalty for using the 'dark arts'. If you find any evidence to the contrary, please bring it to me.").also { stage++ }
            122 -> {
                setAttribute(player!!, ZogreUtils.SITHIK_DIALOGUE_UNLOCK, true)
                setAttribute(player!!, ZogreUtils.TALK_ABOUT_BLACK_PRISM, true)
                setAttribute(player!!, ZogreUtils.TALK_ABOUT_TORN_PAGE, true)

                if (inInventory(player!!, Items.DRAGON_INN_TANKARD_4811)) {
                    npcl(Chathead.HALF_ASKING, "Did you find anything else there?").also { stage = 5 }
                } else {
                    playerl(Chathead.HALF_GUILTY, "Not really").also { stage++ }
                }
            }
            123 -> npcl(Chathead.HALF_GUILTY, "I don't know what to say then, there isn't enough to go on with the clues you've shown me so far.").also { stage++ }
            124 -> npcl(Chathead.THINKING, "I'd suggest going back to search a bit more, but you may just be wasting your time? Hmm, but this prism does seem to have some magical protection.").also { stage++ }
            125 -> npcl(Chathead.HALF_GUILTY, "Once you've finished with this item, bring it back to me would you? I may have a reward for you!").also { stage++ }
            126 -> playerl(Chathead.HALF_GUILTY, "Sure...I mean, I'll try if I remember.").also { stage = 5 }

            // 127 -> if (getAttribute(player!!, ZogreUtils.TALK_WITH_ZAVISTIC_DONE, false)) {
            //     playerl(Chathead.FRIENDLY, "I found this black prism at Jiggig where the undead ogre activity was happening?").also { stage = 131 }
            // } else {
            //     playerl(Chathead.HALF_GUILTY, "There's some undead ogre activity over at 'Jiggig', and the ogres have asked me to look into it. I think I've found a clue and I wonder if you could take a look at it for me?").also { stage++ }
            // }

            128 -> sendItemDialogue(player!!, Items.BLACK_PRISM_4808, "You show the black prism to the aged wizard.").also { stage++ }
            129 -> npcl(Chathead.FRIENDLY, "Hmmm, well this is an uncommon spell component. On it's own it's useless, but with certain necromantic spells it can be very powerful.").also { stage++ }
            130 -> {
                npcl(Chathead.HALF_ASKING, "Did you find anything else there?")
                stage = when {
                    inInventory(player!!, Items.TORN_PAGE_4809) &&
                            !getAttribute(player!!, ZogreUtils.SITHIK_DIALOGUE_UNLOCK, false) -> 0

                    inInventory(player!!, Items.DRAGON_INN_TANKARD_4811) &&
                            !getAttribute(player!!, ZogreUtils.SITHIK_DIALOGUE_UNLOCK, false) -> 0

                    else -> 5
                }
            }
            131 -> sendItemDialogue(player!!, Items.BLACK_PRISM_4808, "You show the black prism to the aged wizard.").also { stage++ }
            132 -> npcl(Chathead.FRIENDLY, "Yes, you've already showed me that, bring it to me when you've resolved the problems at Jiggig and I'll see what I can do.").also { stage = END_DIALOGUE }
            133 -> sendDialogue(player!!, "You show the black prism to Zavistic.").also { stage++ }
            134 -> npcl(Chathead.FRIENDLY, "Ah yes, I remember saying something about a reward didn't I? Well, I can offer you 2000 coins for it as it stands,").also { stage++ }
            135 -> npcl(Chathead.FRIENDLY,  "but I know that Yanni Salika in Shilo Village would offer you more than twice as much.").also { stage++ }
            136 -> {
                setTitle(player!!, 2)
                sendOptions(player!!, "WHO WOULD YOU LIKE TO SELL THE PRISM TO?", "Sell it to Zavistic for 2000", "Take it to Yanni for a greater reward.")
                stage++
            }
            137 -> when (buttonID) {
                1 -> player("I'll sell it to you for 2000 coins!").also { stage = 139 }
                2 -> playerl("I think I'm going to take it to Yanni for an even greater reward.").also { stage++ }
            }
            138 -> npc("Fair enough my friend, you deserve it!").also { stage = END_DIALOGUE }
            139 -> npc("Very well my friend.").also { stage++ }
            140 -> {
                end()
                if (removeItem(player!!, Items.BLACK_PRISM_4808)) {
                    sendMessage(player!!, "You sell the black prism for 2000 coins.")
                    addItemOrDrop(player!!, Items.COINS_995, 2000)
                    npc("Thanks!")
                }
            }

            // 141 -> playerl(Chathead.HALF_GUILTY, "There's some undead ogre activity over at Jiggig, I've found a clue that you may be able to help with.").also { stage++ }

            142 -> sendItemDialogue(player!!, Items.TORN_PAGE_4809, "You show the necromantic half page to the aged wizard.").also { stage++ }
            143 -> npcl(Chathead.HALF_ASKING, "Hmm, this is a half torn spell page, it requires another spell component to be effective.").also { stage++ }
            144 -> {
                npcl(Chathead.HALF_ASKING, "Did you find anything else there?")
                stage = when {
                    inInventory(player!!, Items.BLACK_PRISM_4808) &&
                            !getAttribute(player!!, ZogreUtils.SITHIK_DIALOGUE_UNLOCK, false) -> 133
                    else -> 5
                }
            }

            145 -> player("Ummm... Do you have all your wizards?").also { stage++ }
            146 -> npcl(Chathead.HALF_ASKING, "All my.... whatever do you mean...?").also { stage++ }
            147 -> playerl(Chathead.FRIENDLY, "The Guard Captain asked me to see if you have any... missing... wizards.").also { stage++ }
            148 -> npcl(Chathead.HALF_ASKING, "That's silly! No one would kill a wizard... would they?").also { stage++ }
            149 -> playerl(Chathead.FRIENDLY, "Erm... no...").also { stage++ }
            150 -> playerl(Chathead.FRIENDLY, "Well.. maybe, you see Bert found this hand and it might belong to.. a wizard!").also { stage++ }
            151 -> npcl(Chathead.HALF_ASKING, "Bert? Ahh yes, the sandman who seems to have been working very long hours recently. Let's see that hand...").also { stage++ }
            152 -> sendItemDialogue(player!!, Items.BEER_SOAKED_HAND_6946, "You hand it over.").also {
                removeItem(player!!, Items.BEER_SOAKED_HAND_6946)
                setQuestStage(player!!, Quests.THE_HAND_IN_THE_SAND.questName, 3)
                stage++
            }
            153 -> npcl(Chathead.HALF_ASKING, "Oh my! This is most definitely Clarence, my most able student! You must find out who did this!").also { stage++ }
            154 -> playerl(Chathead.FRIENDLY, "Do you have any input as to the matter at hand?").also { stage++ }
            155 -> npcl(Chathead.HALF_ASKING, "Well.... Ask Bert about the long hours he's been working, that sounds suspicious to me. Digging things up at all hours of the day isn't natural.").also { stage = END_DIALOGUE }

            156 -> player("Not yet, but don't lose your head over it.").also { stage = END_DIALOGUE }
            157 -> npcl(Chathead.HALF_ASKING, "Oh? Did he kill Clarence?").also { stage++ }
            158 -> playerl(Chathead.HALF_ASKING, "No, but he doesn't remember changing his hours, and his rota and the original that his boss Sandy had, are different!").also { stage++ }
            159 -> playerl(Chathead.HALF_ASKING, "... oh, and this scroll appeared when they changed - he gave it to me.").also { stage++ }
            160 -> npcl(Chathead.HALF_ASKING, "I recognise that type of scroll! It's used in a mind altering spell of some sort. Did you speak to this... Sandy guy? Perhaps he has a hand in this.").also { stage++ }
            161 -> playerl(Chathead.HALF_ASKING, "I took a look around his office. I don't know about a hand in it, I think he has both hands and feet in it!").also { stage++ }
            162 -> npcl(Chathead.HALF_ASKING, "Even more suspicious! Here, take this magical scrying orb and get some Truth Serum from Betty in Port Sarim, she owes me a favour, just tell her I sent you if she complains.").also { stage++ }
            163 -> npcl(Chathead.HALF_ASKING, "Then you will be equipped to ask Sandy a few questions. Oh Clarence, I will find your murderer!").also { stage++ }
            164 -> {
                if(!removeItem(player!!, Items.A_MAGIC_SCROLL_6949)) {
                    end()
                } else {
                    sendItemDialogue(player!!, Items.MAGICAL_ORB_6950,"You exchange the scroll for the magical scrying orb. Perhaps Zavistic can give you even more of a hand to find the murderer?")
                    setVarbit(player!!, Vars.VARBIT_QUEST_THE_HAND_IN_THE_SAND_PROGRESS_1527, 3, true)
                    setQuestStage(player!!, Quests.THE_HAND_IN_THE_SAND.questName, 7)
                    addItem(player!!, Items.MAGICAL_ORB_6950)
                    stage = END_DIALOGUE
                }
            }
            165 -> if(freeSlots(player!!) == 0) {
                npcl(Chathead.NEUTRAL, "I'd give you another magical scrying orb if you had some space in your inventory.").also { stage = END_DIALOGUE }
            } else {
                addItem(player!!, Items.MAGICAL_ORB_6950)
                npcl(Chathead.FRIENDLY, "No matter, here, have another and please hurry, whoever killed Clarence must pay!").also { stage = END_DIALOGUE }
            }

            166 -> npcl(Chathead.FRIENDLY, "Bring me a vial and I'll help you a little more.").also { stage++ }
            167 -> if(!inInventory(player!!, Items.VIAL_229)) {
                end()
                stage = END_DIALOGUE
            } else {
                player("I have a vial here for you.").also { stage++ }
            }
            168 -> npcl(Chathead.FRIENDLY, "Ok, would you like me to transport you to Port Sarim? I'm sticking my neck out a bit helping you like this and can only do it once though!").also { stage++ }
            169 -> showTopics(
                Topic("Yes, that would be great!", 171, false),
                Topic("No, I prefer using my legs, thanks all the same.", 170, false)
            )
            170 -> npcl(Chathead.NEUTRAL, "Ok, suit yourself!").also { stage = END_DIALOGUE }
            171 -> npcl(Chathead.FRIENDLY, "Off you go then, break a leg!").also { stage++ }
            172 -> {
                end()
                npc!!.animate(Animation(Animations.HUMAN_CASTZAP_707))
                teleport(player!!, Location.create(3014, 3259, 0), TeleportManager.TeleportType.RANDOM_EVENT_OLD)
                stage = END_DIALOGUE
            }
            173 -> playerl(Chathead.FRIENDLY, "ot yet, but don't bust a gut over it!").also { stage = END_DIALOGUE }
            174 -> npcl(Chathead.FRIENDLY, "It's ok, I saw the whole thing as the orb is connected via magic to me as I enchanted it.").also { stage++ }
            175 -> npcl(Chathead.HALF_THINKING, "I think this Sandy needs a lesson, please bring me 5 earth runes and a bucket of sand.").also { stage++ }
            176 -> playerl(Chathead.HAPPY, "Umm.. ok, I'll get you the 5 earth runes and bucket of sand.").also {
                setQuestStage(player!!, Quests.THE_HAND_IN_THE_SAND.questName, 11)
                stage = END_DIALOGUE
            }
            177 -> npcl(Chathead.THINKING, "Well, well...I think this Sandy needs a lesson, please bring me 5 earth runes and a bucket of sand.").also { stage++ }
            178 -> player(Chathead.ASKING, "Erm, why?").also { stage++ }
            179 -> npcl(Chathead.ANNOYED, "Don't question me or you'll end up as braindead as that legless Guard Captain!").also { stage = 176 }
            180 -> npcl(Chathead.FRIENDLY, "Ahh excellent, let's have those! Watch and learn...").also { stage++ }
            181 -> {
                end()
                SandpitCutscene(player!!).start(true)
                setQuestStage(player!!, Quests.THE_HAND_IN_THE_SAND.questName, 12)
            }
            182 -> playerl(Chathead.HALF_GUILTY, "Not yet no. I've been running around like a headless chicken, but I'll get to it!").also { stage = END_DIALOGUE }
            183 -> npcl(Chathead.HAPPY, "Alas poor Clarence. I knew him, ${player!!.username}.").also { stage++ }
            184 -> npcl(Chathead.FRIENDLY, "Thank you - we shall bury him today. I have sent word for the guards to arrest Sandy, so no one will ever see him again!").also { stage++ }
            185 -> {
                end()
                finishQuest(player!!, Quests.THE_HAND_IN_THE_SAND.questName)
            }

        }
    }
}