package content.region.fremennik.dialogue

import content.data.Quests

import content.region.fremennik.rellekka.plugin.FremennikBoat
import content.region.fremennik.rellekka.plugin.Travel
import content.region.fremennik.rellekka.quest.fremennik_trials.FremennikTrials
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Vars

/**
 * Handles travel options for Jarvald NPC.
 */
class JarvaldTravelDialogue : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        val traveller = player ?: return
        val jarvald = npc ?: return
        val returning = jarvald.id == NPCs.JARVALD_2438
        val free = returning || isQuestComplete(traveller, Quests.THE_FREMENNIK_TRIALS.questName)
        val firstTrip = getVarbit(traveller, Vars.VARBIT_MET_JARVALD_WHILE_NOT_FREMENNIK_814) == 0
        when (stage) {
            0 -> if (!free) {
                npcl(Chathead.HALF_ASKING, "So do you have the 1000 coins for my service, and are you ready to leave now?")
                stage = 4
            } else {
                confirm(returning)
            }
            1 -> when {
                returning -> {
                    npcl(Chathead.FRIENDLY, "Then let us away; There will be death to bring here another day!")
                    stage = 5
                }
                !free && !inInventory(traveller, Items.COINS_995, FARE) -> refusePassage()
                firstTrip -> {
                    if (free) {
                        npcl(Chathead.FRIENDLY, "I would head straight for the cave and not tarry too long ${FremennikTrials.getFremennikName(traveller)}, the cold winds on this island can cut right through you should you spend too long in them.")
                    } else {
                        npcl(Chathead.NEUTRAL, "I suggest you head to the cave with some urgency outerlander, the cold air out here might be too much for the likes of you...")
                    }
                    stage = 5
                }
                else -> depart(traveller, returning, free)
            }
            2 -> npcl(Chathead.LAUGH, "Ha Ha Ha! A true huntsman at heart!").also { stage++ }
            3 -> npcl(Chathead.HAPPY, "I myself have killed over a hundred of the daggermouths, and did not think it too many!").also { stage = END_DIALOGUE }
            4 -> confirm(returning)
            5 -> depart(traveller, returning, free)
            6 -> playerl(Chathead.NEUTRAL, "No, actually I have some stuff to do here first.").also { stage++ }
            7 -> npcl(Chathead.NEUTRAL, "As you wish. Come and see me when your bloodlust needs sating.").also { stage = END_DIALOGUE }
        }
    }

    private fun confirm(returning: Boolean) {
        showTopics(
            Topic("YES", 1, true),
            Topic("NO", if (returning) 2 else 6, true),
            title = if (returning) "Leave island?" else "Select an Option"
        )
    }

    private fun refusePassage() {
        sendMessage(player!!, "You cannot afford that.")
        npcl(Chathead.NEUTRAL, "Ah, outerlander... I go beyond my duty to allow you to accompany me, and you attempt to swindle me out of a reasonable fee? This is no way even for an outerlander to behave...")
        stage = END_DIALOGUE
    }

    private fun depart(traveller: Player, returning: Boolean, free: Boolean) {
        if (!free && !removeItem(traveller, Item(Items.COINS_995, FARE))) {
            refusePassage()
            return
        }
        end()
        if (!returning) setVarbit(traveller, Vars.VARBIT_MET_JARVALD_WHILE_NOT_FREMENNIK_814, 1, true)
        val route = if (returning) Travel.WATERBIRTH_TO_RELLEKKA else Travel.RELLEKKA_TO_WATERBIRTH
        FremennikBoat.sail(traveller, route) { p ->
            if (!free) addItem(p, Items.COINS_995, FARE)
        }
    }

    companion object {
        private const val FARE = 1000
    }
}
