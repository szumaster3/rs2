package content.region.desert.al_kharid.quest.desertrescue.dialogue

import content.data.Quests

import content.region.desert.al_kharid.quest.desertrescue.TouristTrap
import core.api.getQuestStage
import core.api.setQuestStage
import core.game.dialogue.Dialogue
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * @author 'Vexia
 * @author 'Vexia (original DesertGuardDialogue.DesertGuardNPC)
 */
class DesertGuardDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        when (npc.id) {
            5001 -> when (getQuestStage(player, Quests.THE_TOURIST_TRAP.questName)) {
                40 -> npc("Yeah, what do you want?")
                50, 51, 52, 53, 54 -> stage = if (player.inventory.containsItem(TouristTrap.TENTI_PINEAPPLE)) {
                    player("Hey... I have something for you!")
                    0
                } else {
                    npc("Do you have my tenti pineapple yet?")
                    10
                }

                60, 70, 80, 90, 100 -> {
                    if (stage == 60) {
                        end()
                        return true
                    }
                    npc(
                        "That pineapple was just delicious, many thanks. I don't",
                        "suppose you could get me another? <col=08088A>-- The guard looks at",
                        "<col=08088A>you pleadingly.",
                    )
                }

                else -> npc("What are you looking at?")
            }

            else -> when (getQuestStage(player, Quests.THE_TOURIST_TRAP.questName)) {
                else -> npc("What are you looking at?")
            }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (npc.id) {
            5001 -> when (getQuestStage(player, Quests.THE_TOURIST_TRAP.questName)) {
                51, 52, 53, 54 -> when (stage) {
                    0 -> {
                        interpreter.sendItemMessage(
                            TouristTrap.TENTI_PINEAPPLE,
                            "You show the Tenti pineapple to the guard.",
                        )
                        stage++
                    }

                    1 -> if (player.inventory.remove(TouristTrap.TENTI_PINEAPPLE)) {
                        setQuestStage(player, Quests.THE_TOURIST_TRAP.questName, 60)
                        npc(
                            "Great! Just what I've been looking for! Mmmmmmm...",
                            "Delicious! This is so nice! Mmmmm, *SLURP*",
                            "Yummmm... Oh yes, this is great.",
                        )
                        stage = 10
                    }

                    -10 -> {
                        player("Sorry, I don't have it yet.")
                        stage = END_DIALOGUE
                    }

                    -11 -> end()
                    10 -> {
                        player("So, can I go through now please?")
                        stage++
                    }

                    11 -> {
                        npc("Yes, yes, of course... a deal's a deal!")
                        stage++
                    }

                    12 -> end()
                }

                50 -> when (stage) {
                    0 -> {
                        interpreter.sendItemMessage(
                            TouristTrap.TENTI_PINEAPPLE,
                            "You show the Tenti pineapple to the guard.",
                        )
                        stage++
                    }

                    1 -> if (player.inventory.remove(TouristTrap.TENTI_PINEAPPLE)) {
                        setQuestStage(player, Quests.THE_TOURIST_TRAP.questName, 60)
                        npc(
                            "Great! Just what I've been looking for! Mmmmmmm...",
                            "Delicious!! This is so nice! Mmmmm, *SLURP*",
                            "Yummmm... Oh yes, this is great.",
                        )
                        stage = 10
                    }

                    10 -> {
                        player("Sorry, I don't have it yet.")
                        stage++
                    }

                    11 -> end()
                }

                40 -> when (stage) {
                    0 -> {
                        player("I'd like to mine in a different area.")
                        stage++
                    }

                    1 -> {
                        npc(
                            "Oh, you want to work in another area of the mine eh?",
                            "<col=08088A>-- The guard seems pleased with his rhetorical question.--",
                            "Well, I can understand that! A change is as good as a",
                            "rest they say.",
                        )
                        stage++
                    }

                    2 -> {
                        player("Yes sir, you're quite right sir.")
                        stage++
                    }

                    3 -> {
                        npc(
                            "Of course I'm right. And what goes around comes",
                            "around as they say. And it's been absolutely ages since",
                            "I've had anything different to eat.",
                        )
                        stage++
                    }

                    4 -> {
                        npc(
                            "What I wouldn't give for some whole, fresh, ripe and",
                            "juicy pineapple for a change. And those Tenti's have the",
                            "best pineapple in this entire area.",
                        )
                        stage++
                    }

                    5 -> {
                        interpreter.sendDialogue("The guard winks at you.")
                        stage++
                    }

                    6 -> {
                        npc("I'm sure you get my meaning...")
                        stage++
                    }

                    7 -> {
                        player("Yes sir, we understand each other perfectly.")
                        stage++
                    }

                    8 -> {
                        npc(
                            "Okay, good the. And remember, I prefer my",
                            "pineapples whole, not chopped up with all the juice gone.",
                        )
                        stage++
                    }

                    9 -> {
                        interpreter.sendDialogue("The guard moves back to his post and winks at you knowingly.")
                        stage++
                    }

                    10 -> {
                        setQuestStage(player, Quests.THE_TOURIST_TRAP.questName, 50)
                        end()
                    }
                }

                100, 60 -> when (stage) {
                    0 -> {
                        player(
                            "You must be joking! The last one I got you cost me",
                            "double shifts working copper ore! You should be",
                            "grateful you got one at all.",
                        )
                        stage++
                    }

                    1 -> end()
                    10 -> {
                        player("So, can I go through now please?")
                        stage++
                    }

                    11 -> {
                        npc("Yes, yes, of course... a deal's a deal!")
                        stage++
                    }

                    12 -> end()
                }

                else -> end()
            }

            else -> when (getQuestStage(player, Quests.THE_TOURIST_TRAP.questName)) {
                else -> end()
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(
        NPCs.TOURTRAP_QIP_DESERT_MINING_GUARD_1_4993,
        NPCs.TOURTRAP_QIP_DESERT_MINING_GUARD_2_4994,
        NPCs.TOURTRAP_QIP_DESERT_MINING_GUARD_3_4995,
        NPCs.TOURTRAP_QIP_DESERT_MINING_GUARD_4_4996,
        NPCs.TOURTRAP_QIP_DESERT_MINING_GUARD_5_4997,
        NPCs.TOURTRAP_QIP_DESERT_MINING_GUARD_6_4998,
        NPCs.TOURTRAP_QIP_DESERT_MINING_GUARD_STILL_1_4999,
        NPCs.TOURTRAP_QIP_DESERT_MINING_GUARD_STILL_2_5000,
        NPCs.TOURTRAP_QIP_DESERT_MINING_GUARD_STILL_3_5001
    )
}
