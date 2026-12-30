package content.region.misthalin.lumbridge.quest.restless_ghost.dialogue

import content.data.Quests

import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * @author 'Vexia
 */
@Initializable
class FatherUhrneyDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc("Go away! I'm meditating!")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> {
                if (getQuestStage(player, Quests.THE_RESTLESS_GHOST.questName) == 0) {
                    options("Well, that's friendly.", "I've come to repossess your house.").also { stage++ }
                } else if (getQuestStage(player, Quests.THE_RESTLESS_GHOST.questName) == 10) {
                    options("Well, that's friendly.", "Father Aereck sent me to talk to you.", "I've come to repossess your house.").also { stage = 13 }
                } else {
                    options("Well, that's friendly.", "I've come to repossess your house.", "I've lost that ghostspeak amulet you gave me.").also { stage = 26 }
                }
            }
            1 -> when (buttonId) {
                1 -> player("Well, that's friendly.").also { stage++ }
                2 -> player("I've come to repossess your house.").also { stage = 4 }
            }
            2 -> npc(Chathead.ANNOYED, "I SAID go AWAY.").also { stage++ }
            3 -> player("Ok, ok... sheesh, what a grouch.").also { stage = END_DIALOGUE }
            4 -> npc("Under what grounds???").also { stage++ }
            5 -> options("Repeated failure on mortgage repayments.", "I don't know, I just wanted this house.").also { stage++ }
            6 -> when (buttonId) {
                1 -> player("Repeated failure on mortgage repayments.").also { stage++ }
                2 -> player("I don't know. I just wanted this house...").also { stage = 12 }
            }
            7 -> npc("What?").also { stage++ }
            8 -> npc("I don't have a mortgage! I built this house.").also { stage++ }
            9 -> player("Sorry. I must have got the wrong address. All the", "houses look the same around here.").also { stage++ }
            10 -> npc("What? What houses? What ARE you talking about???").also { stage++ }
            11 -> player("Never mind.").also { stage = END_DIALOGUE }
            12 -> npc("Oh... go away and stop wasting my time!").also { stage = END_DIALOGUE }
            13 -> when (buttonId) {
                1 -> player("Well, that's friendly.").also { stage = 2 }
                2 -> player("Father Aereck sent me to talk to you.").also { stage++ }
                3 -> player("I've come to repossess your house.").also { stage = 4 }
            }
            14 -> npc("I suppose I'd better talk to you then. What has he", "got himself into this time?").also { stage++ }
            15 -> options("A ghost is haunting his graveyard.", "You mean he gets into lots of problems?").also { stage = 32 }
            32 -> when (buttonId) {
                1 -> player("A ghost is haunting his graveyard.").also { stage = 16 }
                2 -> player("You mean he gets into lots of problems?").also { stage = 33 }
            }
            33 -> npc("Yeah. Even when we were trainee priests he kept", "getting stuck up bell ropes.").also { stage++ }
            34 -> npc("Anyway, I don't have time for chit-chat. What's his", "problem this time?").also { stage++ }
            35 -> player("A ghost is haunting his graveyard.").also { stage = 16 }
            16 -> npc("Oh, the silly fool.").also { stage++ }
            17 -> npc("I leave town for five months and he's already having", "problems.").also { stage++ }
            18 -> npc("*sigh*").also { stage++ }
            19 -> npc("Well, I can't go back and exorcise it - I vowed not to", "leave this place until I've spent a full two years", "praying and meditating.").also { stage++ }
            20 -> npcl(Chathead.NEUTRAL, "I'll tell you what I can do, though - take this amulet.").also { stage++ }
            21 -> {
                if (freeSlots(player) == 0) {
                    player("Sorry, that's not really possible. I don't have space", "to carry anything. I'll be right back!")
                    stage = END_DIALOGUE
                } else if (addItem(player, Items.GHOSTSPEAK_AMULET_552, 1)) {
                    sendItemDialogue(player, Items.GHOSTSPEAK_AMULET_552, "Father Urhney gives you an amulet.")
                    setQuestStage(player, Quests.THE_RESTLESS_GHOST.questName, 20)
                    stage++
                } else {
                    end()
                }
            }
            22 -> npc("It is a ghostspeak amulet.").also { stage++ }
            23 -> npc("It's called that because, when you wear it, you can speak", "to ghosts. Many ghosts are doomed to remain in this", "world because they have some important task left", "uncompleted.").also { stage++ }
            24 -> npc("If you know what this task is, you can get rid of the", "ghost. I'm not making any guarantees, mind you, but it's", "the best I can do right now.").also { stage++ }
            25 -> player("Thank you. I'll give it a try.").also { stage = END_DIALOGUE }
            26 -> when (buttonId) {
                1 -> player("Well, that's friendly.").also { stage = 2 }
                2 -> player("I've come to repossess your house.").also { stage = 4 }
                3 -> player("I've lost that ghostspeak amulet you gave me.").also { stage++ }
            }

            27 -> sendDialogue(player, "Father Urhney sighs.").also { stage++ }
            28 -> {
                val amulet = Items.GHOSTSPEAK_AMULET_552
                val check = inInventory(player, amulet, 1) || inEquipment(player, amulet, 1)
                val hasAmuletInBank = inBank(player, amulet, 1)
                when {
                    check -> {
                        npc("What are you talking about? I can see you've got it", "with you.")
                        stage = END_DIALOGUE
                    }

                    hasAmuletInBank -> {
                        npc("Why do you insist on wasting my time? Has it even", "occurred to you to look in your bank? Now go away!")
                        stage = END_DIALOGUE
                    }

                    else -> {
                        npc("How careless can you get? Those things aren't easy to", "come by, you know! It's a good job I've got a spare.")
                        stage++
                    }
                }
            }
            29 -> {
                if (freeSlots(player) == 0 || !addItem(player, Items.GHOSTSPEAK_AMULET_552, 1)) {
                    playerl(Chathead.NEUTRAL, "Sorry, I don't have space to carry anything. I'll be right back!")
                    stage = END_DIALOGUE
                } else {
                    sendItemDialogue(player, Items.GHOSTSPEAK_AMULET_552, "Father Urhney hands you an amulet.")
                    stage++
                }
            }
            30 -> npc("Be more careful this time.").also { stage++ }
            31 -> player("Okay, I'll try to be.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.FATHER_URHNEY_458)
}
