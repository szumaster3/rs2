package content.region.kandarin.seers_village.quest.scorpion_catcher.dialogue

import content.data.Quests

import content.data.GameAttributes
import content.region.kandarin.seers_village.quest.scorpion_catcher.plugin.ScorpionCatcherPlugin
import core.api.*
import core.game.component.Component
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.tools.END_DIALOGUE
import shared.consts.Components
import shared.consts.NPCs

/**
 * Represents the Seer's dialogue extension for [ScorpionCatcherPlugin] quest.
 */
class SeerMirrorDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.SEER_388)
        when (stage) {
            0 -> {
                // First scorpion - Help from a seer.
                if (getAttribute(player!!, ScorpionCatcherPlugin.ATTRIBUTE_MIRROR, false)) {
                    npcl(Chathead.FRIENDLY, "I can see a scorpion that you seek. It would appear to be near some nasty spiders. I can see two coffins there as well.").also { stage = 10 }
                }
                // Second and third scorpion - More help from a seer.
                else if(getAttribute(player!!, GameAttributes.LABEL_SCORPION_TAVERLEY, false) && !getAttribute(player!!,
                        ScorpionCatcherPlugin.ATTRIBUTE_NPC, false)) {
                    playerl(Chathead.NEUTRAL, "Hi, I've retrieved the scorpion from near the spiders.").also { stage = 16 }
                }
                // Subsequent dialogue.
                else if(getAttribute(player!!, ScorpionCatcherPlugin.ATTRIBUTE_NPC, false)) {
                    playerl(Chathead.HALF_ASKING, "Where did you say that scorpion was again?").also { stage = 5 }
                }
                // Non-quest dialogue.
                else {
                    options("I need to locate some scorpions.", "Your friend Thormac sent me to speak to you.", "I seek knowledge and power!").also { stage++ }
                }
            }

            1 -> when (buttonID) {
                1 -> playerl(Chathead.NEUTRAL, "I need to locate some scorpions.").also { stage = 13 }
                2 -> playerl(Chathead.NEUTRAL, "Your friend Thormac sent me to speak to you.").also { stage++ }
                3 -> playerl(Chathead.NEUTRAL, "I seek knowledge and power!").also { stage = 15 }
            }

            2 -> npcl(Chathead.HALF_ASKING, "What does the old fellow want?").also { stage++ }
            3 -> playerl(Chathead.FRIENDLY, "He's lost his valuable lesser Kharid scorpions.").also { stage++ }
            4 -> npcl(Chathead.FRIENDLY, "Well you have come to the right place. I am a master of animal detection.").also { stage++ }
            5 -> npcl(Chathead.NEUTRAL, "Let me look into my looking glass.").also { stage++ }
            6 -> {
                lock(player!!, 10)
                ScorpionCatcherPlugin.getScorpionLocation(player!!)
                player!!.interfaceManager.close(Component(Components.NPCCHAT1_241))
            }

            /*
             * Help from a seer (First scorpion).
             */

            10 -> npcl(Chathead.FRIENDLY, "The scorpion seems to be going through some crack in the wall. Its gone into some sort of secret room.").also { stage++ }
            11 -> npcl(Chathead.FRIENDLY, "Well see if you can find the scorpion then, and I'll try and get you some information on the others.").also { stage++ }
            12 -> {
                end()
                removeAttribute(player!!, ScorpionCatcherPlugin.ATTRIBUTE_MIRROR)
                setQuestStage(player!!, Quests.SCORPION_CATCHER.questName, 10)
            }
            13 -> npcl(Chathead.HALF_ASKING, "Do you need to locate any particular scorpion? Scorpions are a creature somewhat in abundance.").also { stage++ }
            14 -> playerl(Chathead.FRIENDLY, "I'm looking for some lesser Kharid scorpions. They belong to Thormac the sorcerer.").also { stage = 4 }
            15 -> npcl(Chathead.FRIENDLY, "Knowledge comes from experience, power comes from battleaxes.").also { stage = END_DIALOGUE }

            /*
             * More help from a seer (Second and third scorpions).
             */

            16 -> npc(Chathead.NEUTRAL, "Well, I've checked my looking glass. There seems to be", "a kharid scorpion in a little village in the east,", "surrounded by lots of uncivilized-looking warriors. Some", "kind of merchant there seems to have picked it up.").also { stage++ }
            17 -> npcl(Chathead.NEUTRAL, "That's all I can tell about that scorpion.").also { stage++ }
            18 -> playerl(Chathead.HALF_ASKING, "Any more scorpions?").also { stage++ }
            19 -> npcl(Chathead.NEUTRAL, "It's good that you should ask. I have information on the last scorpion for you.").also { stage++ }
            20 -> npcl(Chathead.NEUTRAL, "It seems to be in some sort of upstairs room. There seems to be some sort of brown clothing lying on a table.").also { stage++ }
            21 -> {
                end()
                setAttribute(player!!, ScorpionCatcherPlugin.ATTRIBUTE_NPC, true)
            }

            /*
             * Non-quest dialogue.
             */

            22 -> options("Many greetings.", "I seek knowledge and power!").also { stage++ }
            23 -> when (buttonID) {
                1 -> player("Many greetings.").also { stage = 24 }
                2 -> player("I seek knowledge and power!").also { stage = 25 }
            }
            24 -> npc("Remember, whenever you set out to do something,", "something else must be done first.").also { stage = END_DIALOGUE }
            25 -> npc("Knowledge comes from experience, power", "comes from battleaxes.").also { stage = END_DIALOGUE }
        }
    }
}
