package content.region.kandarin.camelot.camelot_training_room

import content.data.Quests

import content.data.GameAttributes
import core.api.getAttribute
import core.api.hasRequirement
import core.api.sendMessage
import core.api.setAttribute
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

@Initializable
class SquireDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        val male = player.isMale
        if (!hasRequirement(player, Quests.KINGS_RANSOM.questName, false)){
            npc("I'm sorry, my ${if(male) "lord" else "lady"}, but you cannot enter this area.")
            sendMessage(player, "You need to have completed the King's Ransom Quest to gain access to the Knight's Waves.")
            stage = END_DIALOGUE
            return true
        }
        when {
            getAttribute(player, GameAttributes.KW_COMPLETE, false) -> npc("Congratulations on succeeding in the Knight Waves,", "my ${if(male) "lord" else "lady"}.").also { stage = 29 }
            getAttribute(player, GameAttributes.KW_BEGIN, false) -> npc("Good day, my ${if(male) "lord" else "lady"}. Is there anything I can do", "for you?").also { stage = 14 }
            else -> npc(Chathead.HAPPY,"Greetings, brave knight!")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        val male = player.isMale
        when (stage) {
            0 -> player(Chathead.THINKING, "Hello. What's through that door?").also { stage++ }
            1 -> npc(Chathead.HAPPY, "That door leads to the training ground for the Knights", "of the Round Table.").also { stage++ }
            2 -> playerl(Chathead.FRIENDLY, "Can I go in there?").also { stage++ }
            3 -> npc("Of course, my ${if(male) "lord" else "lady"}. But I must tell you the rules first.", "Would you like to hear them now?").also { stage++ }
            4 -> options("Yes please.", "No, thank you.").also { stage++ }
            5 -> when (buttonId) {
                1 -> player("Yes please.").also { stage++ }
                2 -> player("No, thank you.").also { stage = END_DIALOGUE }
            }
            6 -> npc("The training ground is a melee combat area only.", "Merlin has cast a spell over the grounds to prevent", "anyone using Prayer, Ranged or Magic.").also { stage++ }
            7 -> npc("Upon entering the grounds, you will fight each of the", "Round Table Knights in turn. Each knight is more", "skilled than the last, out all have different attack styles", "that can be exploited. There are eight knights in all, and").also { stage++ }
            8 -> npc("each will do damage not only to your hitpoints, but also", "your combat stats. If you should die in the grounds", "Merlin will teleport you back here. You will not lose", "any of your items.").also { stage++ }
            9 -> npc("If you feel you cannot complete the battle, you may", "exit the training grounds. However, if you exit or die,", "you will have to start over with the first knight the next", "time you enter.").also { stage++ }
            10 -> npc("If you are a great warrior and defeat Sir Lancelot,", "mightiest of all knights, you will receive great rewards.", "Two new prayers will become available to you and your", "respawn point will be set to Camelot, as well as 20,000").also { stage++ }
            11 -> npc("XP in to each of your combat stats.").also { stage++ }
            12 -> npc("If you do not want your respawn point set to Camelot,", "Merlin can change it for you.").also { stage++ }
            13 -> npc("Would you like me to repeat any of that for you?").also {
                setAttribute(player, GameAttributes.KW_BEGIN, true)
                stage++
            }
            14 -> showTopics(
                Topic("Tell me about the training ground.", 16, true),
                Topic("Tell me about dying or leaving the grounds.", 20, true),
                Topic("Tell me about the rewards.", 26, true),
                Topic("No, thank you.", END_DIALOGUE, true),
            )
            16 -> npc("Only melee combat is allowed within the training", "grounds. Merlin will prevent the use of Prayer,", "Ranged and Magic.").also { stage++ }
            17 -> player("Why?").also { stage++ }
            18 -> npc("These grounds are for only the best knights of the", "land. It is not just testing your combat ability, but your", "honour and your chivalry. You must face your enemy", "head on, honourably and bravely.").also { stage++ }
            19 -> npc("Be watchful of your stats, as the Knights can do", "damage to your combat stats as well as your hitpoints.").also { stage = 14 }
            20 -> npc("As these are only training grounds, we keep our knights", "safe. If you should die, you will be teleported back", " to here and all of your items will be safe.").also { stage++ }
            21 -> npc("However, leaving the training grounds, in any way, will", "mean you will have to start from the beginning the next", "time you enter. These grounds do not favour cowards.").also { stage++ }
            22 -> player("I have to start again? What do you mean?").also { stage++ }
            23 -> npc("You fight each knight of the Round Table, starting with", "Sir Bedivere and finishing with Sir Lancelot. Leaving", "means you will have to begin fighting Sir Bedivere again", "and work your way back up.").also { stage++ }
            24 -> player("What if I log out during the fights?").also { stage++ }
            25 -> npc("If you log out during a fight, upon logging back in you", "will fight the knight you were fighting when you", "logged out.").also { stage = 14 }
            26 -> npc("If you are a great warrior and defeat Sir Lancelot,", "mightiest of all knights, you will receive great rewards.", "Two new prayers will become available to you and your", "respawn point will be set to Camelot, as well as 20,000").also { stage++ }
            27 -> npc("XP in to each of your combat stats.").also { stage++ }
            28 -> npc("If you do not want your respawn point set to Camelot,", "Merlin can change it for you.").also { stage = 14 }
            29 -> player(Chathead.HALF_ASKING, "Thank you. Can I go back inside?").also { stage++ }
            30 -> npcl(Chathead.NEUTRAL, "I'm afraid not. Once you have won, you cannot re-enter.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.KR_SQUIRE_6169)
}
