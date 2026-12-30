package content.region.kandarin.seers_village.quest.scorpion_catcher.dialogue

import content.data.Quests

import content.data.GameAttributes
import content.region.kandarin.seers_village.quest.scorpion_catcher.plugin.ScorpionCatcherPlugin
import core.api.*
import core.game.component.Component
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.skill.Skills
import core.game.world.GameWorld
import core.tools.END_DIALOGUE
import shared.consts.Components
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Thormac dialogue extension for [ScorpionCatcherPlugin] quest.
 */
class ThormacRequestDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        val questStage = getQuestStage(player!!, Quests.SCORPION_CATCHER.questName)
        val hasAnCage = hasAnItem(player!!, Items.SCORPION_CAGE_456, Items.SCORPION_CAGE_457, Items.SCORPION_CAGE_458, Items.SCORPION_CAGE_459, Items.SCORPION_CAGE_460, Items.SCORPION_CAGE_461, Items.SCORPION_CAGE_462, Items.SCORPION_CAGE_463).container != null
        npc = NPC(NPCs.THORMAC_389)
        when (questStage) {
            0 -> {
                when (stage) {
                    0 -> {
                        if (!hasLevelStat(player!!, Skills.PRAYER, 31)) {
                            sendMessage(player!!, "Thormac is not interested in talking.")
                            end()
                        } else if (getAttribute(player!!, ScorpionCatcherPlugin.ATTRIBUTE_CAGE, false)) {
                            npcl(Chathead.NEUTRAL, "If you go up to the village of Seers, to the North of here, one of them will be able to tell you where the scorpions are now.").also { stage = 21 }
                        } else {
                            npcl(Chathead.FRIENDLY, "Hello I am Thormac the sorcerer. I don't suppose you could be of assistance to me?").also { stage++ }
                        }
                    }
                    1 -> options("What do you need assistance with?", "I'm a little busy.").also { stage++ }
                    2 -> when (buttonID) {
                        1 -> playerl(Chathead.HALF_ASKING, "What do you need assistance with?").also { stage = 5 }
                        2 -> playerl(Chathead.NEUTRAL, "I'm a little busy.").also { stage = END_DIALOGUE }
                    }
                    5 -> npcl(Chathead.SAD, "I've lost my pet scorpions. They're lesser Kharid scorpions, a very rare breed.").also { stage++ }
                    6 -> npcl(Chathead.SAD, "I left their cage door open, now I don't know where they've gone.").also { stage++ }
                    7 -> npcl(Chathead.NEUTRAL, "There's three of them, and they're quick little beasties. They're all over" + GameWorld.settings!!.name + ".").also { stage++ }
                    8 -> options(
                        "So how would I go about catching them then?",
                        "What's in it for me?",
                        "I'm not interested then.",
                    ).also {
                        stage++
                    }
                    9 -> when (buttonID) {
                        1 -> playerl(Chathead.HALF_ASKING, "So how would I go about catching them then?").also { stage = 16 }
                        2 -> playerl(Chathead.HALF_ASKING, "What's in it for me?").also { stage = 13 }
                        3 -> playerl(Chathead.NEUTRAL, "I'm not interested then.").also { stage = 11 }
                    }
                    11 -> npcl(Chathead.NEUTRAL, "Blast, I suppose I'll have to find someone else then.").also { stage = END_DIALOGUE }
                    13 -> npcl(Chathead.NEUTRAL, "Well I suppose I can aid you with my skills as a staff sorcerer. Most battlestaves around here are a bit puny. I can beef them up for you a bit.").also { stage++ }
                    14 -> options("So how would I go about catching them then?", "I'm not interested then.").also { stage++ }
                    15 -> when (buttonID) {
                        1 -> playerl(Chathead.HALF_ASKING, "So how would I go about catching them then?").also { stage = 16 }
                        2 -> playerl(Chathead.NEUTRAL, "I'm not interested then.").also { stage = 11 }
                    }
                    16 -> npcl(Chathead.NEUTRAL, "Well I have a scorpion cage here which you can use to catch them in.").also { stage++ }
                    17 -> runTask(player!!, 0) {
                        lock(player!!, 6)
                        lockInteractions(npc!!, 6)
                        ScorpionCatcherPlugin.getCage(player!!)
                        player!!.interfaceManager.close(Component(Components.NPCCHAT1_241))
                    }
                    18 -> options(
                        "Ok, I will do it then",
                        "What's in it for me?",
                        "I'm not interested then.",
                    ).also { stage++ }

                    19 -> when (buttonID) {
                        1 -> playerl(Chathead.HALF_ASKING, "Ok, I will do it then").also { stage = END_DIALOGUE }
                        2 -> playerl(Chathead.HALF_ASKING, "What's in it for me?").also { stage = 20 }
                        3 -> playerl(Chathead.NEUTRAL, "I'm not interested then.").also { stage = 11 }
                    }

                    20 -> npcl(Chathead.NEUTRAL, "Well I suppose I can aid you with my skills as a staff sorcerer. Most battlestaves around here are a bit puny. I can beef them up for you a bit.").also { stage++ }
                    21 -> options("Ok, I will do it then", "I'm not interested then.").also {
                        removeAttribute(player!!, ScorpionCatcherPlugin.ATTRIBUTE_CAGE)
                        stage++
                    }
                    22 -> when (buttonID) {
                        1 -> playerl(Chathead.NEUTRAL, "Ok, I will do it then.").also {
                            setQuestStage(player!!, Quests.SCORPION_CATCHER.questName, 10)
                            stage = END_DIALOGUE
                        }
                        2 -> playerl(Chathead.NEUTRAL, "I'm not interested then.").also { stage = 11 }
                    }
                }
            }

            in 1..50 -> {
                when (stage) {
                    0 -> npcl(Chathead.HALF_ASKING, "How goes your quest?").also { stage++ }
                    1 -> if (!hasAnCage) {
                        playerl(Chathead.NEUTRAL, "I've lost my cage.").also { stage++ }
                    } else if (inInventory(player!!, Items.SCORPION_CAGE_463)) {
                        playerl(Chathead.NEUTRAL, "I have retrieved all your scorpions.").also { stage = 5 }
                    } else {
                        playerl(Chathead.NEUTRAL, "I've not caught all the scorpions yet.").also { stage = 4 }
                    }
                    2 -> npcl(Chathead.NEUTRAL, "Ok, here's another cage. You're almost as bad at losing things as me.").also { stage++ }
                    3 -> {
                        end()
                        removeAttributes(player!!, GameAttributes.LABEL_SCORPION_TAVERLEY, GameAttributes.LABEL_SCORPION_OUTPOST,GameAttributes.LABEL_SCORPION_MONASTERY)
                        addItemOrDrop(player!!, Items.SCORPION_CAGE_456)
                        stage = END_DIALOGUE
                    }
                    4 -> npc(Chathead.NEUTRAL, "Well remember to go speak to the Seers,", "North of here, if you need any help.").also {
                        setAttribute(player!!, GameAttributes.LABEL_THORMAC_INTERACTION, true)
                        stage = END_DIALOGUE
                    }
                    5 -> npcl(Chathead.NEUTRAL, "Aha, my little scorpions home at last!").also { stage++ }
                    6 -> {
                        end()
                        if (removeItem(player!!, Items.SCORPION_CAGE_463)) {
                            finishQuest(player!!, Quests.SCORPION_CATCHER.questName)
                            sendMessage(player!!, "You don't need that scorpion cage anymore.")
                        }
                        stage = END_DIALOGUE
                    }
                }
            }
        }
    }
}
