package content.region.kandarin.east_ardougne.quest.hazeel_cult.dialogue

import content.data.Quests

import core.api.getAttribute
import core.api.getQuestStage
import core.api.setQuestStage
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

@Initializable
class AlomoneDialogue(player: Player? = null) : Dialogue(player) {


    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        val questStage = getQuestStage(player, Quests.HAZEEL_CULT.questName)
        val hasMahjarrat = getAttribute(player, "hazeelcult:mahjarrat", false)
        val hasCarnillean = getAttribute(player, "hazeelcult:carnillean", false)

        when {
            questStage == 100 -> {
                playerl(Chathead.FRIENDLY, "Hello again.")
                stage = if (hasMahjarrat && !hasCarnillean) 1 else 2
            }
            questStage in 2..3 && hasCarnillean && !hasMahjarrat -> {
                npcl(Chathead.FRIENDLY, "How did YOU get in here?")
                stage = 1
            }
            hasMahjarrat && !hasCarnillean -> {
                playerl(Chathead.FRIENDLY, "Hello, Alomone.")
                stage = END_DIALOGUE
            }
            else -> {
                playerl(Chathead.FRIENDLY, "Hello again.")
                stage = END_DIALOGUE
            }
        }
        return true
    }

    override fun handle(
        componentID: Int,
        buttonID: Int,
    ): Boolean {
        if (stage == END_DIALOGUE) {
            end()
            return true
        }
        when (getQuestStage(player!!, Quests.HAZEEL_CULT.questName)) {
            2, 3 -> when (stage) {
                1 -> playerl(Chathead.FRIENDLY, "I've come for the Carnillean family armour. Hand it over, or face the consequences.").also { stage++ }
                2 -> npcl(Chathead.FRIENDLY, "I thought I made it clear to the butler you could not be allowed to interfere with our mission. The incompetent fool must be going soft.").also { stage++ }
                3 -> playerl(Chathead.FRIENDLY, "So, the butler's part of your sordid little cult, huh? Why is it ALWAYS butler? I should have known...").also { stage++ }
                4 -> npcl(Chathead.ANNOYED, "Well, you won't live long enough to tell anyone! Prepare to DIE!!!").also { stage++ }
                5 -> {
                    end()
                    setQuestStage(player, Quests.HAZEEL_CULT.questName, 3)
                    npc!!.attack(player!!)
                }
            }

            100 -> when (stage) {
                1 -> npcl(Chathead.NEUTRAL, "Welcome, adventurer. Know that as a friend to Hazeel, you are always welcome here.").also { stage = END_DIALOGUE }
                2 -> npcl(Chathead.ANNOYED, "You have crossed my path too many times intruder. Leave or face my wrath.").also { stage++ }
                3 -> playerl(Chathead.FRIENDLY, "Yeah, whatever.").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.ALOMONE_HAZEEL_CULTIST_891)
}
