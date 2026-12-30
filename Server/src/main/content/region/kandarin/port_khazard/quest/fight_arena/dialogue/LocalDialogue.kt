package content.region.kandarin.port_khazard.quest.fight_arena.dialogue

import content.data.Quests

import core.api.getQuestStage
import core.api.isQuestComplete
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Local dialogue.
 *
 * # Relations
 * - [Fight Arena][content.region.kandarin.port_khazard.quest.fight_arena.FightArena]
 */
@Initializable
class LocalDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        val questStage = getQuestStage(player, Quests.FIGHT_ARENA.questName)

        when {
            isQuestComplete(player, Quests.FIGHT_ARENA.questName) -> {
                npcl(Chathead.FRIENDLY, "Hey, you're the guy from the arena! How'd you get out?")
                stage = END_DIALOGUE
            }

            questStage in 91..99 -> {
                playerl(Chathead.FRIENDLY, "Hello.")
                stage = 9
            }

            questStage >= 10 -> {
                playerl(Chathead.FRIENDLY, "Hello.")
            }

            else -> {
                playerl(Chathead.FRIENDLY, "Hello.")
                stage = 7
            }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npcl(Chathead.FRIENDLY, "I heard the Servil family are fighting soon. Should be very entertaining.").also { stage++ }
            1 -> npcl(Chathead.ASKING, "Hello stranger, are you new to these parts?").also { stage++ }
            2 -> playerl(Chathead.ASKING, "I suppose I am.").also { stage++ }
            3 -> npcl(Chathead.ASKING, "What's your business?").also { stage++ }
            4 -> playerl(Chathead.ASKING, "Just visiting friends in the cells.").also { stage++ }
            5 -> npcl(Chathead.LAUGH, "Visiting, that's funny.").also { stage++ }
            6 -> npcl(Chathead.FRIENDLY, "Only Khazard guards are allowed to see prisoners. Unless you know where to get some Khazard armour, you won't be visiting anyone.").also { stage = END_DIALOGUE }
            7 -> npcl(Chathead.ASKING, "Hello stranger, are you new to these parts? You look lost.").also { stage++ }
            8 -> npcl(Chathead.HALF_THINKING, "I suppose you're here for the fight arena? There are some rich folk fighting tomorrow. Should be entertaining.").also { stage = END_DIALOGUE }
            9 -> npcl(Chathead.FRIENDLY, "You're the guy who beat Bouncer! Amazing! That makes you a champion to many, but you'd better get out of here while you still can. General Khazard liked that brute and will be after you.").also { stage++ }
            10 -> playerl(Chathead.FRIENDLY, "He tried, but I killed him. You are safe now.").also { stage++ }
            11 -> npcl(Chathead.FRIENDLY, "Sadly, you can't kill what is already dead. He's probably still out there, somewhere.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.LOCAL_268)
}
