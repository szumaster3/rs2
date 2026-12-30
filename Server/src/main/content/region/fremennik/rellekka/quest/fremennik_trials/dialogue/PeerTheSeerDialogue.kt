package content.region.fremennik.rellekka.quest.fremennik_trials.dialogue

import content.data.Quests
import content.data.GameAttributes
import content.region.fremennik.rellekka.quest.fremennik_trials.FremennikTrials
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.plugin.Initializable
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.NPCs
import kotlin.random.Random

/**
 * Represents the Peer The Seer dialogue.
 *
 * # Relations
 * - [FremennikTrials]
 */
@Initializable
class PeerTheSeerDialogue(player: Player? = null) : Dialogue(player) {

    val predictionOne = arrayOf("one", "two", "three", "four", "five", "six", "seven", "eight", "ten")
    val predictionTwo = arrayOf("black", "blue", "brown", "cyan", "green", "pink", "purple", "red", "yellow")
    val predictionThree = arrayOf("fire giant", "ghosts", "giant", "goblin", "green dragon", "hobgoblin", "lesser demon", "moss giant", "ogre", "zombie")
    val predictionFour = arrayOf("Al Kharid", "Ardougne", "Burthorpe", "Canifis", "Catherby", "Falador", "Karamja", "Varrock", "The Wilderness", "Yanille")
    val predictionFive = arrayOf("battleaxe", "crossbow", "dagger", "javelin", "long sword", "mace", "scimitar", "spear", "warhammer")
    val predictionSix = arrayOf("Agility", "Cooking", "Crafting", "Fishing", "Fletching", "Herblore", "Mining", "Runecrafting", "Thieving")
    val PREDICTIONS = arrayOf(
        "You will find luck today with the number ${predictionOne[RandomFunction.getRandom(8)]}.",
        "The colour ${predictionTwo[RandomFunction.getRandom(8)]} will bring you luck this day.",
        "The enemy called ${predictionThree[RandomFunction.getRandom(9)]} is your lucky totem this day.",
        "The place called ${predictionFour[RandomFunction.getRandom(9)]} will be worth your time to visit.",
        "The stars tell me that you should use a ${predictionFive[RandomFunction.getRandom(8)]} in combat today.",
        "You would be wise to train the skill ${predictionSix[RandomFunction.getRandom(8)]}"
    )
    var prediction = RandomFunction.getRandom(5)
    private var selectedArmour: BoneArmour? = null

    override fun open(vararg args: Any?): Boolean {
        val hasSkeletalPiece = hasAnItem(player, Items.SKULL_PIECE_6163, Items.RIBCAGE_PIECE_6165, Items.FIBULA_PIECE_6167).container == player.inventory

        if (inInventory(player, Items.WARRIORS_CONTRACT_3710, 1)) {
            playerl(Chathead.HAPPY, "Can I have a weather forecast now please?")
            stage = 15
            return true
        } else if (inInventory(player, Items.WEATHER_FORECAST_3705, 1)) {
            playerl(Chathead.ASKING, "So, about this forecast...")
            stage = 20
            return true
        } else if (getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_RETURN, false)) {
            playerl(Chathead.ASKING, "I've got an item to trade but I don't know if it's for you.")
            stage = 26
            return true
        } else if (getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_PROGRESS, 0) == 10) {
            playerl(Chathead.ASKING, "I don't suppose you have any idea where I could find a brave and powerful warrior to act as a bodyguard?")
            stage = 10
            return true
        } else if (getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_PROGRESS, 0) == 9) {
            playerl(Chathead.ASKING, "I don't suppose you have any idea where I could find a weather forecast from the Fremennik Seer do you?")
            return true
        } else if (getAttribute(player, GameAttributes.QUEST_VIKING_PEER_VOTE, false)) {
            playerl(Chathead.HALF_ASKING, "So you will vote for me at the council?")
            stage = 120
            return true
        } else if (getAttribute(player, GameAttributes.QUEST_VIKING_PEER_START, false) && (!player.inventory.isEmpty || !player.equipment.isEmpty)) {
            playerl(Chathead.ASKING, "So I can bring nothing with me when I enter your house?")
            stage = 100
            return true
        } else if (getAttribute(player, GameAttributes.QUEST_VIKING_PEER_START, false) && player.inventory.isEmpty && player.equipment.isEmpty) {
            playerl(Chathead.ASKING, "So I just have to enter by one door of your house, and leave by the other?")
            stage = 110
            return true
        } else if (isQuestComplete(player, Quests.THE_FREMENNIK_TRIALS.questName)) {
            if(!hasSkeletalPiece) {
                player(Chathead.HAPPY, "Hello Peer.")
                stage = 150
            } else {
                sendOptions(player!!, title = "What would you like to ask?", "Wallasalki Bone Armour", "The Fremennik Trials")
                stage = 159
            }
            return true
        } else if (player.questRepository.hasStarted(Quests.THE_FREMENNIK_TRIALS.questName)) {
            npcl(Chathead.SAD, "Hello outerlander. What do you want?")
            stage = 50
            return true
        }
        if (getQuestStage(player, Quests.THE_FREMENNIK_TRIALS.questName) == 0) {
            if (!hasSkeletalPiece) {
                npcl(Chathead.SAD, "I have no interest in talking to you just now outerlander.")
                stage = 1000
            } else {
                sendOptions(player!!, title = "What would you like to ask?", "Wallasalki Bone Armour", "The Fremennik Trials")
                stage = 167
            }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npcl(Chathead.ANNOYED, "Er.... Yes, because I AM the Fremennik Seer.").also { stage++ }
            1 -> playerl(Chathead.ASKING, "Can I have a weather forecast then please?").also { stage++ }
            2 -> npcl(Chathead.THINKING, "You require a divination of the weather? This is a simple matter for me, but I will require something in return from you for this small service.").also { stage++ }
            3 -> playerl(Chathead.ASKING, "I knew you were going to say that...").also { stage++ }
            4 -> npcl(Chathead.HAPPY, "Do not fret, outerlander; it is a fairly simple matter. I require a bodyguard for protection. Find someone willing to offer me this service.").also { stage++ }
            5 -> playerl(Chathead.ASKING, "That's all?").also { stage++ }
            6 -> npcl(Chathead.HAPPY, "That is all.").also {
                if (getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_PROGRESS, 0) == 9) {
                    setAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_PROGRESS, 10)
                }
                stage = 1000
            }
            10 -> npcl(Chathead.ANNOYED, "If I did, then I would simply have asked them myself now, wouldn't I, outerlander?").also { stage = 1000 }
            15 -> npcl(Chathead.ANNOYED, "I have already told you outerlander; You may have a reading from me when I have a signed contract from a warrior guaranteeing my protection.").also { stage++ }

            16 -> {
                if (!removeItem(player, Items.WARRIORS_CONTRACT_3710)) {
                    end()
                    return true
                }
                playerl(Chathead.HAPPY, "Yeah, I know; I have one right here from Thorvald.")
                addItemOrDrop(player, Items.WEATHER_FORECAST_3705, 1)
                stage++
            }
            17 -> npcl(Chathead.AMAZED, "You have not only persuaded one of the Fremennik to act as a servant to me, but you have enlisted the aid of mighty Thorvald himself???").also { stage++ }
            18 -> npcl(Chathead.HAPPY, "You may take this forecast with my blessing outerlander. You have offered me the greatest security I can imagine.").also { stage = 1000 }
            20 -> npcl(Chathead.THINKING, "Yes, outerlander?").also { stage++ }
            21 -> playerl(Chathead.ASKING, "I still don't know why you didn't just let me have one anyway in the first place. Surely it means nothing to you?").also { stage++ }
            22 -> npcl(Chathead.THINKING, "That is not true, outerlander. Although I see glimpses of the future all of the time, using my powers brings the attention of the gods to me.").also { stage++ }
            23 -> npcl(Chathead.THINKING, "Some of the gods are spiteful and cruel, and I fear if I use my powers too much then I will meet with unpredictable accidents.").also { stage++ }
            24 -> npcl(Chathead.HAPPY, "This is why I needed protection.").also { stage++ }
            25 -> playerl(Chathead.THINKING, "Okay... I... think I understand...").also { stage = 1000 }
            26 -> npcl(Chathead.ANNOYED, "Not me, I'm afraid.").also { stage = 1000 }
            50 -> playerl(Chathead.ASKING, "Hello. I'm looking for members of the council of elders to vote for me to become a Fremennik.").also { stage++ }
            51 -> npcl(Chathead.THINKING, "Are you now? Well that is interesting. Usually outerlanders do not concern themselves with our ways like that.").also { stage++ }
            52 -> npcl(Chathead.HAPPY, "I am one of the members of the council of elders, and should you be able to prove to me that you have something to offer my clan I will vote in your favour at the next meeting.").also { stage++ }
            53 -> playerl(Chathead.ASKING, "How can I prove that to you?").also { stage++ }
            54 -> npcl(Chathead.HAPPY, "Well, I have but a simple test. This building behind me is my house. Inside I have constructed a puzzle.").also { stage++ }
            55 -> npcl(Chathead.HAPPY, "As a Seer to the clan, I value intelligence very highly, so you may think of it as an intelligence test of sorts.").also { stage++ }
            56 -> playerl(Chathead.THINKING, "An intelligence test? I thought barbarians were stupid!").also { stage++ }
            57 -> npcl(Chathead.ANNOYED, "That is the opinion that outerlanders usually hold of my people, it is true. But that is because people often confuse knowledge with wisdom.").also { stage++ }
            58 -> npcl(Chathead.ANNOYED, "My puzzle tests not what you know, but what you can work out. All members of our clan have been tested when they took their trials.").also { stage++ }
            59 -> playerl(Chathead.ASKING, "So what exactly does this puzzle consist of, then?").also { stage++ }
            60 -> npcl(Chathead.HAPPY, "Well, firstly you must enter my house with no items, weapons or armour. Then it is a simple matter of entering through one door and leaving by the other.").also { stage++ }
            61 -> playerl(Chathead.ASKING, "I can't take anything in there with me?").also { stage++ }
            62 -> npcl(Chathead.HAPPY, "That is correct outerlander. Everything you need to complete the puzzle you will find inside the building. Nothing more.").also { stage++ }
            63 -> npcl(Chathead.HAPPY, "So what say you outerlander? You think you have the wit to earn yourself my vote?").also { stage++ }
            64 -> options("Yes", "No").also { stage++ }
            65 -> when (buttonId) {
                1 -> {
                    playerl(Chathead.HAPPY, "Yes, I accept your challenge, I have one small question, however...")
                    setAttribute(player, GameAttributes.QUEST_VIKING_PEER_START, true)
                    setAttribute(player, GameAttributes.QUEST_VIKING_PEER_RIDDLE, Random.nextInt(4))
                    stage = 70
                }
                2 -> {
                    playerl(Chathead.HAPPY, "No, thinking about stuff isn't really my 'thing'. I'd rather go kill something. I'll find someone else to vote for me")
                    stage++
                }
            }
            66 -> npcl(Chathead.HAPPY, "As you wish, outerlander.").also { stage = 1000 }
            70 -> npcl(Chathead.ASKING, "Yes outerlander?").also { stage++ }
            71 -> playerl(Chathead.THINKING, "Well... you say I can bring nothing with me when I enter your house...").also { stage++ }
            72 -> npcl(Chathead.ANNOYED, "Yes outerlander??").also { stage++ }
            73 -> playerl(Chathead.THINKING, "Well...").also { stage++ }
            74 -> npcl(Chathead.ANGRY, "Yes, outerlander???").also { stage++ }
            75 -> playerl(Chathead.ASKING, "Where is the nearest bank?").also { stage++ }
            76 -> npcl(Chathead.HAPPY, "Ah, I see your problem outerlander. The nearest bank to here is the place known to outerlanders as the Seers Village.").also { stage++ }
            77 -> npcl(Chathead.HAPPY, "It is some way South. I do however have an alternative, should you wish to take it.").also { stage++ }
            78 -> playerl(Chathead.ASKING, "And what is that?").also { stage++ }
            79 -> npcl(Chathead.HAPPY, "I can store all the weapons, armour and items that you have upon you directly into your bank account.").also { stage++ }
            80 -> npcl(Chathead.HAPPY, "This will tax what little magic I possess however, so you will have to travel to the bank to withdraw them again.").also { stage++ }
            81 -> npc(Chathead.HALF_ASKING, "What say you outerlander? you wish me to do this for", "you?").also { stage++ }
            82 -> options("Yes", "No").also { stage++ }
            83 -> when (buttonId) {
                1 -> player(Chathead.HAPPY, "Yes, thank you!").also { stage = 121 }
                2 -> playerl(Chathead.HAPPY, "No thanks. Nobody touches my stuff but me!").also { stage++ }
            }
            84 -> npcl(Chathead.HAPPY, "As you wish, outerlander.").also { stage++ }
            85 -> npcl(Chathead.NEUTRAL, "You may attempt my little task when you have deposited your equipment in the bank.").also { stage = 1000 }
            100 -> npcl(Chathead.HAPPY, "That is correct outerlander, but as I say, I can use my small skill in magic to send your items directly into your bank account from here.").also { stage++ }
            101 -> npcl(Chathead.HAPPY, "You will need to manually go to the bank to withdraw them again however.").also { stage++ }
            102 -> npcl(Chathead.HAPPY, "Would you like me to perform this small spell upon you, outerlander?").also { stage = 82 }
            110 -> npcl(Chathead.HAPPY, "That is correct outerlander. Be warned it is not as easy as it may at first sound...").also { stage = 1000 }
            120 -> npcl(Chathead.HAPPY, "Absolutely, outerlander. Your wisdom in passing my test marks you as worthy in my eyes.").also { stage = 1000 }
            121 -> {
                val requiredSlots = (player.inventory.toArray() + player.equipment.toArray())
                    .filterNotNull()
                    .map { unnote(it).id }
                    .distinct()
                    .count { !inBank(player, it) }
                if (requiredSlots <= player.bank.freeSlots()) {
                    dumpContainer(player, player.inventory)
                    dumpContainer(player, player.equipment)
                }
                if (player.inventory.isEmpty && player.equipment.isEmpty) {
                    npc(Chathead.CALM_TALK, "The task is done. I wish you luck with your test,", "outerlander.")
                } else {
                    npcl(Chathead.SAD, "I am sorry outerlander, the spell is not working.")
                }
                stage = 1000
            }

            /*
             * After quest dialogues.
             */

            150 -> npcl(Chathead.HAPPY, "Greetings to you, brother ${FremennikTrials.getFremennikName(player)}! What brings you to see me again?",).also { stage = 154 }
            154 -> options("Can you tell my future?", "Can you bank my stuff?", "Nothing really.").also { stage++ }
            155 -> when (buttonId) {
                1 -> playerl(Chathead.ASKING, "I was wondering if you could give me a reading on my future...?").also { stage = 157 }
                2 -> {
                    lock(player, 1)
                    player.bank.openDepositBox()
                    stage = 1000
                }
                3 -> playerl(Chathead.HAPPY, "Nothing really, I just stopped by to say hello.").also { stage++ }
            }
            156 -> npcl(Chathead.HAPPY, "Well, hello to you too!").also { stage = 1000 }
            157 -> npcl(Chathead.HAPPY, "Ah, you would like a prediction? I do not see that that would be so difficult... Wait a moment...").also { stage++ }
            158 -> npcl(Chathead.HAPPY, "Here is your prediction: ${PREDICTIONS[prediction]}").also { stage = 1000 }
            159 -> when(buttonId) {
                1 -> playerl(Chathead.HALF_ASKING, "Hello there. I have some wallasalki bone fragments, and I understand you may be able to use them to make some armour for me...?").also { stage = 161 }
                2 -> options("Can you tell my future?", "Can you bank my stuff?", "Nothing really.").also { stage = 155 }
            }
            161 -> npcl(Chathead.FRIENDLY, "As you wish, ${FremennikTrials.getFremennikName(player)}. What kind of armour were you thinking of exactly?").also { stage++ }
            162 -> options("A fine helm", "Sturdy bodyarmour", "Powerful leg armour", "Nothing").also { stage++ }
            163 -> {
                selectedArmour = when (buttonId) {
                    1 -> BoneArmour.HELM
                    2 -> BoneArmour.TOP
                    3 -> BoneArmour.LEGS
                    4 -> null
                    else -> null
                }

                val armour = selectedArmour
                if (armour == null) {
                    npcl(Chathead.FRIENDLY, "As you wish.")
                    stage = 1000
                } else {
                    npc(Chathead.HALF_ASKING, "I am afraid it will cost you ${armour.price} coins to make that for you... Is that okay?")
                    stage = 165
                }
            }
            165 -> options("YES", "NO") .also { stage++ }
            166 -> when (buttonId) {
                1 -> {
                    val armour = selectedArmour ?: run {
                        end()
                        return true
                    }
                    val hasMaterials = player!!.inventory.containsItems(
                        Item(Items.COINS_995, armour.price),
                        Item(Items.DAGANNOTH_HIDE_6155, armour.hideAmount),
                        Item(armour.boneItem, 1)
                    )
                    if (!hasMaterials) {
                        npc(Chathead.HALF_GUILTY, "My apologies ${FremennikTrials.getFremennikName(player!!)}. You need ${armour.hideAmount} daggermouth hides, 1 ${getItemName(armour.boneItem).lowercase()}, and ${armour.price} coins.")
                        stage = 1000
                    } else {
                        removeItem(player!!, Item(Items.COINS_995, armour.price))
                        removeItem(player!!, Item(Items.DAGANNOTH_HIDE_6155, armour.hideAmount))
                        removeItem(player!!, Item(armour.boneItem, 1))
                        addItem(player!!, armour.product, 1)
                        npc(Chathead.FRIENDLY, "Here is your ${armour.name.lowercase().replace('_',' ')}! Want me to make another?")
                        stage = 162
                    }
                }
                2 -> npc(Chathead.FRIENDLY, "As you wish, ${FremennikTrials.getFremennikName(player!!)}. What kind of armour were you thinking of exactly?").also { stage = 162 }
            }
            167 -> when(buttonId) {
                1 -> playerl(Chathead.HALF_ASKING, "Hello there. I have some wallasalki bone fragments, and I understand you may be able to use them to make some armour for me...?").also { stage++ }
                2 -> npcl(Chathead.NEUTRAL, "I have no interest in talking to you just now outerlander.").also { stage = 1000 }
            }
            168 -> npcl(Chathead.NEUTRAL, "I see great things in your future outerlander, but I will not go against the wishes of the tribe, and will not make armour for an outerlander.").also { stage++ }
            169 -> npcl(Chathead.SAD, "You may try and gain a dispensation from Chieftain Brundt, but I suspect you will be unsuccessful...").also { stage = 1000 }
            1000 -> end()
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.VIKING_PEER_1288)
}

private enum class BoneArmour(val product: Int, val hideAmount: Int, val boneItem: Int, val price: Int) {
    HELM(Items.SKELETAL_HELM_6137, 1, Items.SKULL_PIECE_6163, 5000),
    TOP(Items.SKELETAL_TOP_6139, 3, Items.RIBCAGE_PIECE_6165, 10000),
    LEGS(Items.SKELETAL_BOTTOMS_6141, 2, Items.FIBULA_PIECE_6167, 7500)
}
