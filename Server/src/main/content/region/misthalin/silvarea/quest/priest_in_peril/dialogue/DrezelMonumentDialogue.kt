package content.region.misthalin.silvarea.quest.priest_in_peril.dialogue

import content.region.misthalin.silvarea.quest.priest_in_peril.PriestInPeril

import content.data.Quests

import content.region.morytania.mort_myre.quest.nature_spirit.dialogue.DrezelDialogueFile
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Drezel dialogue used in Priest in Peril quest.
 * @author 'Vexia
 */
@Initializable
class DrezelMonumentDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (getQuestStage(player, Quests.PRIEST_IN_PERIL.questName) == 17) {
            npc(Chathead.HALF_GUILTY, "Ah, " + player.username + ". I see you finally made it down here.", "Things are worse than I feared. I'm not sure if I will", "be able to repair the damage.")
            stage = 900
            return true
        }
        if (getQuestStage(player, Quests.PRIEST_IN_PERIL.questName) == 18) {
            if (PriestInPeril.remainingEssence(player) == 0) {
                npc(Chathead.HAPPY, "Excellent! You have brought all the essence I need.")
                stage = 152
                return true
            }
            stage =
                if (anyInInventory(player, Items.RUNE_ESSENCE_1436, Items.PURE_ESSENCE_7936)) {
                    player(Chathead.HALF_GUILTY, "I brought you some Rune Essence.")
                    100
                } else {
                    player(Chathead.HALF_GUILTY, "How many more essence do I need to bring you?")
                    120
                }
            return true
        }
        if (!isQuestComplete(player, Quests.PRIEST_IN_PERIL.questName)) {
            npcl(Chathead.HALF_GUILTY, "We still have to secure the temple and the Salve.")
            stage = END_DIALOGUE
            return true
        }
        if (getQuestStage(player, Quests.PRIEST_IN_PERIL.questName) == 100 && !player.getAttribute(PriestInPeril.TALKED_DREZEL, false)) {
            player(Chathead.HALF_GUILTY, "So can I pass through that barrier now?")
            stage = 400
            return true
        }
        if (getQuestStage(player, Quests.NATURE_SPIRIT.questName) <= 5) {
            npc(Chathead.HALF_GUILTY, "Greetings again adventurer, How go your travels in", "Morytania? Is it as evil as I have heard?")
            stage = 420
        } else if (getQuestStage(player, Quests.NATURE_SPIRIT.questName) < 100 ||
            hasAnItem(player, Items.WOLFBANE_2952).container == null &&
            getQuestStage(player, Quests.NATURE_SPIRIT.questName) == 100
        ) {
            openDialogue(player, DrezelDialogueFile(), npc)
        } else {
            npcl(Chathead.NEUTRAL, "I heard you finished your quest with Filliman! Great work!")
            stage = END_DIALOGUE
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            400 -> {
                npc(Chathead.HALF_GUILTY, "Ah, " + player.username + ". For all the assistance you have given", "both myself and Misthalin in your actions, I cannot let", "you pass without warning you.")
                stage = 401
            }

            401 -> {
                npc(Chathead.HALF_GUILTY, "Morytania is an evil land, filled with creatures and", "monsters more terrifying than any you have yet", "encountered. Although I will pray for you")
                stage = 402
            }

            402 -> {
                npc(Chathead.HALF_GUILTY, "you should take some basic precautions before heading", "over the Salve into it. The first place you will come", "across is the Werewolf trading post.")
                stage = 403
            }

            403 -> {
                npc(Chathead.HALF_GUILTY, "In many ways Werewolves are like you and me, except", "never forget that they are evil vicious beasts at heart.", "The dagger I have given you is named 'Wolfbane'")
                stage = 404
            }

            404 -> {
                npc(Chathead.HALF_GUILTY, "and it is a holy relic that prevents the werewolf people from", "changing form, I suggest if you battle with them", "that you keep it always equipped, for their")
                stage = 405
            }

            405 -> {
                npc(Chathead.HALF_GUILTY, "wolf form is incredibly powerful, and would savage you", "very quickly. Please adventurer, promise me this: I", "should hate for you to die foolishly.")
                stage = 406
            }

            406 -> {
                player(Chathead.HALF_GUILTY, "Okay, I will keep it equipped whenever I fight", "werewolves.")
                stage = 407
            }

            407 -> {
                player.setAttribute(PriestInPeril.TALKED_DREZEL, true)
                end()
            }

            420 -> {
                options("Well, I'm going to look around a bit more.", "Is there anything else interesting to do around here?")
                stage = 421
            }

            421 ->
                when (buttonId) {
                    1 -> {
                        playerl(Chathead.FRIENDLY, "Well, I'm going to look around a bit more.")
                        stage++
                    }

                    2 -> {
                        playerl(Chathead.HALF_THINKING, "Is there anything else interesting to do around here?")
                        stage = 425
                    }
                }

            422 -> {
                npc(Chathead.HALF_GUILTY, "Well, that sounds like a good idea. Don't get into any", "trouble though!")
                stage = 423
            }

            423 -> end()
            425 -> {
                npcl(Chathead.HALF_THINKING, "Well, not a great deal... but there is something you can do for me if you're interested. Though it is quite dangerous.")
                stage++
            }

            426 -> {
                openDialogue(player, DrezelDialogueFile(), npc)
            }

            120 -> {
                npc(Chathead.HALF_GUILTY, "I need ${PriestInPeril.remainingEssence(player)} more.")
                stage = 121
            }

            121 -> end()
            100 -> {
                npc(Chathead.HALF_GUILTY, "Quickly, give it to me!")
                stage = 101
            }

            101 -> {
                if (getQuestStage(player, Quests.PRIEST_IN_PERIL.questName) != 18) {
                    end()
                    return true
                }
                val requiredEssences = PriestInPeril.ESSENCE_REQUIRED
                var amountBrought = getAttribute(player, PriestInPeril.ESSENCE_ATTRIBUTE, 0).coerceIn(0, requiredEssences)

                val runeEssence = player.inventory.getAmount(Items.RUNE_ESSENCE_1436)
                val pureEssence = player.inventory.getAmount(Items.PURE_ESSENCE_7936)
                val totalInInventory = runeEssence + pureEssence

                var remaining = (requiredEssences - amountBrought).coerceAtLeast(0)
                if (totalInInventory == 0) {
                    if (remaining > 0) {
                        npc(Chathead.HALF_GUILTY, "I still need $remaining more.")
                        stage = END_DIALOGUE
                    } else {
                        npc(Chathead.HAPPY, "Excellent! You have brought all the essence I need.")
                        stage = 152
                    }
                    return true
                }

                val toGive = minOf(remaining, totalInInventory)

                val removeRune = minOf(runeEssence, toGive)
                val removePure = minOf(pureEssence, toGive - removeRune)

                if (removeRune > 0 && player.inventory.remove(Item(Items.RUNE_ESSENCE_1436, removeRune))) amountBrought += removeRune
                if (removePure > 0 && player.inventory.remove(Item(Items.PURE_ESSENCE_7936, removePure))) amountBrought += removePure
                setAttribute(player, PriestInPeril.ESSENCE_ATTRIBUTE, amountBrought)

                sendMessage(player, "You give the priest your blank runes.")

                remaining = (requiredEssences - amountBrought).coerceAtLeast(0)

                if (amountBrought >= requiredEssences) {
                    npc(Chathead.HAPPY, "Excellent! That should do it! I will bless these stones",
                        "and place them within the well, and Misthalin should be",
                        "protected once more!")
                    stage = 152
                } else {
                    npc(Chathead.HALF_GUILTY, "I still need $remaining more.")
                    stage = END_DIALOGUE
                }
            }

            152 -> {
                npc(Chathead.HALF_GUILTY, "Please take this dagger; it has been handed down within", "my family for generations and is filled with the power of", "Saradomin. You will find that")
                stage = 153
            }

            153 -> {
                npc(Chathead.HALF_GUILTY, "it has the power to prevent werewolves from adopting", "their wolf form in combat as long as you have it", "equipped.")
                stage = 154
            }

            154 -> {
                end()
                if (getQuestStage(player, Quests.PRIEST_IN_PERIL.questName) == 18 && PriestInPeril.remainingEssence(player) == 0) {
                    finishQuest(player, Quests.PRIEST_IN_PERIL.questName)
                }
            }

            900 -> {
                player(Chathead.HALF_GUILTY, "Why, what happened?")
                stage = 901
            }

            901 -> {
                npc(Chathead.HALF_GUILTY, "From what I can tell, after you killed the guard dog", "who protected the entrance to the monuments, those", "Zamorakians forced the door into the main chamber")
                stage = 902
            }

            902 -> {
                npc(Chathead.HALF_GUILTY, "and have used some kind of evil potion upon the well", "which leads to the source of the river Salve. As they", "have done this at the very mouth of the river")
                stage = 903
            }

            903 -> {
                npc(Chathead.HALF_GUILTY, "it will spread along the entire river, disrupting the", "blessing placed upon it and allowing the evil creatures of", "Morytania to invade at their leisure.")
                stage = 904
            }

            904 -> {
                player(Chathead.HALF_GUILTY, "What can we do to prevent that?")
                stage = 905
            }

            905 -> {
                npc(Chathead.HALF_GUILTY, "Well, as you can see, I have placed a holy barrier on", "the entrance to this room from the South, but it is not", "very powerful and required me to remain")
                stage = 906
            }

            906 -> {
                npc(Chathead.HALF_GUILTY, "here focussing upon it to keep it intact. Should an", "attack come, they would be able to breach this defence", "very quickly indeed. What we need to do is")
                stage = 907
            }

            907 -> {
                npc(Chathead.HALF_GUILTY, "find some kind of way of removing or counteracting the", "evil magic that has been put into the river source at the", "well, so that the river will flow pure once again.")
                stage = 908
            }

            908 -> {
                player(Chathead.HALF_GUILTY, "Couldn't you bless the river to purify it? Like you did", "with the water I took from the well?")
                stage = 909
            }

            909 -> {
                npc(Chathead.HALF_GUILTY, "No, that would not work, the power I have from", "Saradomin is not great enough to cleanse an entire", "river of this foul Zamorakian pollutant.")
                stage = 910
            }

            910 -> {
                npc(Chathead.HALF_GUILTY, "I have only one idea how we could possibly cleanse the", "river.")
                stage = 911
            }

            911 -> {
                player(Chathead.HALF_GUILTY, "What's that?")
                stage = 912
            }

            912 -> {
                npc(Chathead.HALF_GUILTY, "I have heard rumours recently that Mages have found", "some secret ore that absorbs magic into it and allows", "them to create runes.")
                stage = 913
            }

            913 -> {
                npc(Chathead.HALF_GUILTY, "Should you be able to collect enough of this ore, it is", "possible it will soak up the evil potion that has been", "poured into the river, and purify it.")
                stage = 914
            }

            914 -> {
                player(Chathead.HALF_GUILTY, "Kind of like a filter? Okay, I guess it's worth a try.", "How many should I get?")
                stage = 915
            }

            915 -> {
                npc(Chathead.HALF_GUILTY, "Well, I have no knowledge of these ores other than", "speculation and gossip, but if the things I hear are true", "around fifty should be sufficient for the task.")
                stage = 916
            }

            916 -> {
                setQuestStage(player, Quests.PRIEST_IN_PERIL.questName, 18)
                end()
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.DREZEL_7707)
}
