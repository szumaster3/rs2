package content.region.fremennik.waterbirth_island.waterbirth_dungeon.plugin

import content.data.Quests

import content.region.fremennik.rellekka.quest.fremennik_trials.FremennikTrials
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.world.map.Location
import core.plugin.ClassScanner
import core.tools.END_DIALOGUE
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.NPCs

class BardurPlugin : InteractionListener {

    override fun defineListeners() {
        ClassScanner.definePlugin(BardurDialogue())
        ClassScanner.definePlugin(BardurNPC())

        /*
         * Handles interaction with Bardur NPCs.
         */

        onUseWith(IntType.NPC, exchangeItemIDs, NPCs.BARDUR_2879) { player, _, node ->
            val npc = node.asNpc()
            if (npc.inCombat()) {
                sendMessage(player, "He's busy right now.")
                return@onUseWith false
            }

            if (!isQuestComplete(player, Quests.THE_FREMENNIK_TRIALS.questName)) {
                sendNPCDialogue(player, NPCs.BARDUR_2879, "I do not trust you outerlander, I will not accept your gifts, no matter what your intention...")
            } else {
                npc.impactHandler.disabledTicks = 60
                openDialogue(player, BardurExchangeDialogue())
            }
            return@onUseWith true
        }

    }

    companion object {
        val exchangeItemIDs =
            intArrayOf(Items.FREMENNIK_HELM_3748, Items.FREMENNIK_BLADE_3757, Items.FREMENNIK_SHIELD_3758)
    }

    /**
     * Represents Bardur dialogue.
     */
    class BardurDialogue(player: Player? = null) : Dialogue(player) {

        override fun open(vararg args: Any?): Boolean {
            npc = args[0] as NPC
            if (!isQuestComplete(player, Quests.THE_FREMENNIK_TRIALS.questName)) {
                npcl(Chathead.ANNOYED, "Ah! Outlander! Do not interrupt me in my business! I must cull these fiends!")
                return true
            }

            val name = FremennikTrials.getFremennikName(player)
            if(name.equals(npc.name, true)) {
                npcl(
                    Chathead.HAPPY, if (!player.isMale) {
                    "Ah, Bardur my sister-in-name! It is good fortune that we meet here like this!"
                } else {
                    "Ah, Bardur my brother-in-name! It is good fortune that we meet here like this!" }
                )
                stage = 4
            } else {
                npcl(Chathead.FRIENDLY, "Hello there Bardur. How's it going?")
                stage = 4
            }
            return true
        }

        override fun handle(interfaceId: Int, buttonId: Int): Boolean {
            when (stage) {
                0 -> playerl(Chathead.HALF_ASKING, "What are you doing down here?").also { stage++ }
                1 -> npcl(Chathead.NEUTRAL, "Only an Outlander would ask such a question! Is it not obvious what I am doing?").also { stage++ }
                2 -> npcl(Chathead.FRIENDLY, "I kill the daggermouths for glory and for sport! When I have had my fill, I move on to the daggermouths' lair!").also { stage++ }
                3 -> playerl(Chathead.FRIENDLY, "Erm... okay then. I'll leave you to it.").also { stage = END_DIALOGUE }
                4 -> npcl(Chathead.NEUTRAL, "Listen, ${FremennikTrials.getFremennikName(player)}. I'm sorry about the way I acted while you were exiled.").also { stage++ }
                5 -> sendDialogue(player!!, "Bardur gets hostile around outerlanders.").also { stage++ }
                6 -> playerl(Chathead.FRIENDLY, "Don't worry about it, I understand! All's well that ends well! How've you been?").also { stage++ }
                7 -> npcl(Chathead.NEUTRAL, "I have been here all the long day, slaughtering the daggermouth spawns so that none may pass!").also { stage++ }
                8 -> npcl(Chathead.NEUTRAL, "My sword arm grows weary, and the blood of my foes hangs heavy upon my clothing!").also { stage++ }
                9 -> playerl(Chathead.FRIENDLY, "Can you tell me anything about the caves down here?").also { stage++ }
                10 -> npcl(Chathead.NEUTRAL, "Aye, that I can ${FremennikTrials.getFremennikName(player)}! Yonder lies the lair of the daggermouth kings, the three beasts of legend!").also { stage++ }
                11 -> npcl(Chathead.NEUTRAL, "I train my skills upon its foul brood, to prepare myself for the fight ahead!").also { stage++ }
                12 -> playerl(Chathead.HALF_ASKING, "Okay, thanks Bardur. Do you have any food with you?").also { stage++ }
                13 -> npcl(Chathead.NEUTRAL, "Ah, you did not come prepared ${FremennikTrials.getFremennikName(player)}?").also { stage++ }
                14 -> npcl(Chathead.NEUTRAL, "I have nothing to spare, but my equipment grows weaker under the onslaught of the dagger-mouth spawns!").also { stage++ }
                15 -> npcl(Chathead.FRIENDLY, "I will trade you a finely cooked shark if you have a replacement for my helm, my shield or my blade...").also { stage++ }
                16 -> if (!anyInInventory(player, *exchangeItemIDs)) {
                    playerl(Chathead.SAD, "Sorry, I don't have anything you'd be after...").also { stage = END_DIALOGUE }
                } else {
                    npcl(Chathead.NEUTRAL, "Give me any equipment you wish to trade, and I will pay you a shark for it.").also { stage = END_DIALOGUE }
                }
            }
            return true
        }

        override fun newInstance(player: Player?): Dialogue = BardurDialogue(player)

        override fun getIds(): IntArray = intArrayOf(NPCs.BARDUR_2879)
    }

    /**
     * Represents Bardur exchange dialogue.
     */
    class BardurExchangeDialogue : DialogueFile() {

        private val FREMENNIK_EQUIPMENT_IDS = listOf(
            Items.FREMENNIK_HELM_3748,
            Items.FREMENNIK_BLADE_3757,
            Items.FREMENNIK_SHIELD_3758
        )

        override fun handle(componentID: Int, buttonID: Int) {
            val player = player ?: return
            npc = NPC(NPCs.BARDUR_2879)
            when (stage) {
                0 -> npcl(Chathead.FRIENDLY, "Ah, just what I was looking for! You wish to trade me that for a cooked shark?").also { stage++ }
                1 -> sendOptions(player, "Trade with Bardur?", "YES", "NO").also { stage++ }
                2 -> when (buttonID) {
                    1 -> {
                        var tradedCount = 0

                        for (item in FREMENNIK_EQUIPMENT_IDS) {
                            val amount = amountInInventory(player, item)
                            if (amount > 0) {
                                val amountTrade = amount.coerceAtMost(28 - tradedCount)
                                removeItem(player, Item(item, amountTrade))
                                tradedCount += amountTrade
                                if (tradedCount >= 28) break
                            }
                        }

                        if (tradedCount > 0) {
                            addItemOrDrop(player, Items.SHARK_385, tradedCount)
                            npcl(Chathead.FRIENDLY, "Ah, this will serve me well as a backup! My thanks to you ${FremennikTrials.getFremennikName(player)}, I trust we will one day sing songs together of glorious battles in the Rellekka longhall!")
                        } else {
                            npcl(Chathead.FRIENDLY, "It seems you have nothing I can trade for, ${FremennikTrials.getFremennikName(player)}.")
                        }

                        stage = 3
                    }
                    2 -> npcl(Chathead.FRIENDLY, "As you wish, ${FremennikTrials.getFremennikName(player)}. My weapons have lasted me this long, I will keep my trust in them yet.").also { stage = 3 }
                }
                3 -> end()
            }
        }
    }

    /**
     * Handles BardurNPC.
     */
    class BardurNPC(id: Int = 0, location: Location? = null) : AbstractNPC(id, location) {
        private var ticks = 0
        override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC = BardurNPC(id, location)

        override fun tick() {
            ticks++
            if (ticks < 5) {
                super.tick()
                return
            }
            ticks = 0

            if (isActive && !inCombat() && RandomFunction.roll(10)) {
                val localFledglings = findLocalNPCs(this, intArrayOf(NPCs.DAGANNOTH_FLEDGELING_2880))
                for (fledgling in localFledglings) {
                    if (fledgling.location.withinDistance(location, 6)) {
                        attack(fledgling)
                        return super.tick()
                    }
                }
            }

            if (!isActive) {
                properties.combatPulse.stop()
            }
            super.tick()
        }

        override fun getIds(): IntArray = intArrayOf(NPCs.BARDUR_2879)
    }
}