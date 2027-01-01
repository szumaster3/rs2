package content.region.karamja.brimhaven.dialogue

import content.global.skill.agility.courses.brimhaven.BrimhavenArena
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.global.Skillcape
import core.game.node.entity.npc.NPC
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

class CapnIzzyDialogue(private val it: Int) : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        if ((it == 2 || (it == 0 && stage == 30)) && BrimhavenArena.freeEntry(player!!)) {
            npcl(Chathead.HAPPY, "Ye've earned free entry, matey! Go straight down the ladder.")
            stage = END_DIALOGUE
            return
        }
        when (it) {
            0 -> when (stage) {
                0 -> playerl(Chathead.HAPPY, "Ahoy Cap'n!").also { stage++ }
                1 -> npcl(Chathead.HAPPY, "Ahoy there!").also { stage++ }
                2 -> npcl(NPCs.LUNAR_CAPTAINS_PARROT_4535, Chathead.OLD_CALM_TALK2, "Avast ye scurvy swabs!").also { stage++ }
                3 -> playerl(Chathead.THINKING, "Huh?").also { stage++ }
                4 -> npcl(Chathead.HAPPY, "Don't mind me parrot, he's Cracked Jenny's Tea Cup!").also { stage++ }
                5 -> {
                    if (Skillcape.isMaster(player!!, Skills.AGILITY)) {
                        options("What is this place?", "What do I do in the arena?", "I'd like to use the Agility Arena, please.", "Is it true you sell the Skillcape of Agility?", "See you later.").also { stage++ }
                    } else {
                        options("What is this place?", "What do I do in the arena?", "I'd like to use the Agility Arena, please.", "Can you tell me a bit about the Skillcape of Agility, please?", "See you later.").also { stage = 7 }
                    }
                }
                6 -> when (buttonID) {
                    1 -> playerl(Chathead.HALF_ASKING, "What is this place?").also { stage = 10 }
                    2 -> playerl(Chathead.HALF_ASKING, "What do I do in the arena?").also { stage = 20 }
                    3 -> playerl(Chathead.NEUTRAL, "I'd like to use the Agility Arena, please.").also { stage = 30 }
                    4 -> playerl(Chathead.HALF_ASKING, "May I buy a Skillcape of Agility, please?").also { stage = 40 }
                    5 -> playerl(Chathead.NEUTRAL, "See you later.").also { stage = END_DIALOGUE }
                }
                7 -> when (buttonID) {
                    1 -> playerl(Chathead.HALF_ASKING, "What is this place?").also { stage = 10 }
                    2 -> playerl(Chathead.HALF_ASKING, "What do I do in the arena?").also { stage = 20 }
                    3 -> playerl(Chathead.NEUTRAL, "I'd like to use the Agility Arena, please.").also { stage = 30 }
                    4 -> playerl(Chathead.HALF_ASKING, "Can you tell me a bit about the Skillcape of Agility, please?").also { stage = 50 }
                    5 -> playerl(Chathead.NEUTRAL, "See you later.").also { stage = END_DIALOGUE }
                }
                10 -> npcl(Chathead.NEUTRAL, "This, me hearty, is the entrance to the Brimhaven, Agility Arena!").also { stage++ }
                11 -> npcl(Chathead.NEUTRAL, "I were diggin for buried treasure when I found it! Amazed I was! It was a sight to behold!").also { stage++ }
                12 -> npcl(Chathead.NEUTRAL, "It were the biggest thing I'd ever seen! it must've been at least a league from side to side!").also { stage++ }
                13 -> npcl(Chathead.NEUTRAL, "It made me list, I were that excited!").also { stage++ }
                14 -> npcl(Chathead.NEUTRAL, "I'd found a huge cave with all these platforms. I reckon it be an ancient civilisation that made it. I had " + "to be mighty careful as there was these traps everywhere! Dangerous it was!").also { stage++ }
                15 -> npcl(Chathead.NEUTRAL, if (BrimhavenArena.freeEntry(player!!)) "Ye can enter for free!" else "Entrance is only 200 coins!").also { stage = 5 }
                20 -> npcl(Chathead.NEUTRAL, "Well, me hearty, it's simple. Ye can cross between two platforms by using the traps or obstacles " + "strung across 'em. Try and make your way to the pillar that is indicated by the flashing arrow.").also { stage++ }
                21 -> npcl(Chathead.NEUTRAL, "Ye receive tickets for tagging more than one pillar in a row. So ye won't get a ticket from the " + "first pillar but ye will for every platform ye tag in a row after that.").also { stage++ }
                22 -> npcl(Chathead.NEUTRAL, "If ye miss a platform ye will miss out on the next ticket so try and get every platform you can! " + "When ye be done, take the tickets to Jackie over there and she'll exchange them for more stuff!").also { stage++ }
                23 -> playerl(Chathead.NEUTRAL, "Thanks!").also { stage = 5 }
                30 -> npcl(Chathead.NEUTRAL, "Aye, entrance be 200 coins.").also { stage++ }
                31 -> npcl(NPCs.LUNAR_CAPTAINS_PARROT_4535, Chathead.OLD_CALM_TALK2, "Pieces of eight!").also { stage++ }
                32 -> npcl(Chathead.AMAZED, "A word of warning me hearty! There are dangerous traps down there!").also { stage++ }
                33 -> options("Ok, here's 200 coins.", "Never mind.").also { stage++ }
                34 -> when (buttonID) {
                    1 -> playerl(Chathead.NEUTRAL, "Ok, here's 200 coins.").also { stage++ }
                    2 -> playerl(Chathead.NEUTRAL, "Never mind.").also { stage = END_DIALOGUE }
                }
                35 -> {
                    if (!getAttribute(player!!, "capn_izzy", false)) {
                        if (inInventory(player!!, Items.COINS_995, 200) && removeItem(player!!, Item(Items.COINS_995, 200))) {
                            sendItemDialogue(player!!, Items.COINS_6964, "You give Cap'n Izzy 200 coins.").also { stage = 36 }
                            sendMessage(player!!, "You give Cap'n Izzy 200 coins.")
                            setAttribute(player!!, "/save:capn_izzy", true)
                        } else {
                            end()
                            sendMessage(player!!, "You don't have the 200 coin entrance fee.")
                        }
                    } else {
                        npcl(Chathead.NEUTRAL, "Avast there, ye've already paid!").also { stage = END_DIALOGUE }
                    }
                }
                36 -> npcl(Chathead.HAPPY, "May the wind be in ye sails!").also { stage = END_DIALOGUE }
                40 -> npcl(Chathead.NEUTRAL, "Most certainly, I think it'll really suit you. All that remains to be done is pay me 99000 gold!").also { stage++ }
                41 -> options("I'm afraid I can't afford that.", "Certainly, here you go.").also { stage++ }
                42 -> when (buttonID) {
                    1 -> playerl(Chathead.NEUTRAL, "I'm afraid I can't afford that.").also { stage++ }
                    2 -> playerl(Chathead.HAPPY, "Certainly, here you go.").also { stage = 44 }
                }
                43 -> npcl(Chathead.NEUTRAL, "So sad, too bad. Go and pickpocket some wealthy people and come back here once you're richer.").also { stage = END_DIALOGUE }
                44 -> {
                    when {
                        !inInventory(player!!, Items.COINS_995, 99000) -> {
                            playerl(Chathead.NEUTRAL, "But, unfortunately, I don't have enough money with me.").also { stage = 45 }
                        }
                        freeSlots(player!!) < 2 -> {
                            npcl(Chathead.NEUTRAL, "Unfortunately all Skillcapes are only available with a free hood, it's part of a skill promotion deal; " + "buy one get one free, you know. So you'll need to free up some inventory space before I can sell you one.").also { stage = END_DIALOGUE }
                        }
                        else -> {
                            if (Skillcape.purchase(player!!, Skills.AGILITY)) {
                                npcl(Chathead.HAPPY, "Excellent! That cape really does suit you.")
                            }
                            stage = END_DIALOGUE
                        }
                    }
                }
                45 -> npcl(Chathead.NEUTRAL, "Well, come back and see me when you do.").also { stage = END_DIALOGUE }
                50 -> sendNormalDialogue(NPC(NPCs.CAPN_IZZY_NO_BEARD_437), Chathead.NEUTRAL, "Aye, to be sure! The Skillcape of Agility be the symbol", "of the master of dexterity! One who wears it can climb", "like a cat, run like the wind and jump like...err, well", "jump like a jumping thing!").also { stage++ }
                51 -> npcl(Chathead.HALF_ASKING, "Now, be there anything else ye'd like to know?").also { stage = 5 }
            }
            1 -> when (stage) {
                0 -> npcl(NPCs.LUNAR_CAPTAINS_PARROT_4535, Chathead.OLD_CALM_TALK2, "Clap him in irons!").also { stage++ }
                1 -> npcl(NPCs.CAPN_IZZY_NO_BEARD_437, Chathead.NEUTRAL, "Ahoy there! Pay up first!").also { stage = END_DIALOGUE }
            }
            2 -> {
                if (!getAttribute(player!!, "capn_izzy", false)) {
                    if (inInventory(player!!, Items.COINS_995, 200) && removeItem(player!!, Item(Items.COINS_995, 200))) {
                        sendItemDialogue(player!!, Items.COINS_6964, "You give Cap'n Izzy the 200 coin entrance fee.").also { stage = END_DIALOGUE }
                        sendMessage(player!!, "You give Cap'n Izzy the 200 coin entrance fee.")
                        setAttribute(player!!, "/save:capn_izzy", true)
                    } else {
                        end()
                        sendMessage(player!!, "You don't have the 200 coin entrance fee.")
                    }
                } else {
                    npcl(NPCs.CAPN_IZZY_NO_BEARD_437, Chathead.NEUTRAL, "Avast there, ye've already paid!").also { stage = END_DIALOGUE }
                }
            }
        }
    }
}
