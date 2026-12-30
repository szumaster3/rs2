package content.region.underground.keldagrim.dialogue

import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.interaction.QueueStrength
import core.game.node.item.Item
import core.game.world.map.Location
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.Components
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Dwarven Ferryman (Keldagrim) dialogue.
 */
class DwarvenFerrymanDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        val player = player ?: return
        val npc = npc ?: return

        when (stage) {
            START_DIALOGUE -> npcl(Chathead.OLD_DEFAULT, "Hello there, want a ride?").also { stage++ }
            1 -> playerl(Chathead.FRIENDLY, "A ride, where to?").also { stage++ }
            2 -> npcl(Chathead.OLD_DEFAULT, "Across the river, across the river! It's just a short ride!").also { stage++ }
            3 -> playerl(Chathead.FRIENDLY, "How much will that cost me?").also { stage++ }
            4 -> npcl(Chathead.OLD_DEFAULT, "Haha, you understand us dwarves well, human!").also { stage++ }
            5 -> npcl(Chathead.OLD_DEFAULT, "It's just 2 gold pieces! Want to go?").also { stage++ }
            6 -> showTopics(
                Topic(Chathead.FRIENDLY, "I'd like to go further downstream.", 7),
                Topic(Chathead.FRIENDLY, "Yes please.", 12),
                Topic(Chathead.FRIENDLY, "No thanks.", END_DIALOGUE),
            )
            7 -> npcl(Chathead.OLD_DEFAULT, "You mean to the city of Keldagrim?").also { stage++ }
            8 -> playerl(Chathead.FRIENDLY, "Ehm, yes, I think so.").also { stage++ }
            9 -> npcl(Chathead.OLD_DEFAULT, "Sorry, I'm just a simple ferryman, I only go across.").also { stage++ }
            10 -> npcl(Chathead.OLD_DEFAULT, "But talk to my friend here, he sometimes goes to the city in his ship.").also { stage++ }
            11 -> playerl(Chathead.FRIENDLY, "Thanks.").also { stage = END_DIALOGUE }
            12 -> {
                if (!inInventory(player, Items.COINS_995, 2) || !removeItem(player, Item(Items.COINS_995, 2))) {
                    npcl(Chathead.OLD_DEFAULT, "You don't even have 2 gold coins, humans!").also { stage++ }
                } else {
                    end()
                    lock(player, 10)
                    queueScript(player, 1, QueueStrength.SOFT) { stage: Int ->
                        when (stage) {
                            0 -> {
                                openInterface(player, Components.FADE_TO_BLACK_120)
                                return@queueScript delayScript(player, 3)
                            }

                            1 -> {
                                teleport(
                                    player,
                                    if (npc.id == NPCs.DWARFROCK_FERRYMAN2_1844) {
                                        Location.create(2864, 10133, 0)
                                    } else {
                                        Location.create(2836, 10143, 0)
                                    }
                                )
                                return@queueScript delayScript(player, 1)
                            }

                            2 -> {
                                unlock(player)
                                closeInterface(player)
                                openInterface(player, Components.FADE_FROM_BLACK_170)
                                return@queueScript stopExecuting(player)
                            }

                            else -> return@queueScript stopExecuting(player)
                        }
                    }
                }
            }

            13 -> if (npc.id == NPCs.DWARFROCK_FERRYMAN1_1843) {
                npcl(Chathead.OLD_DEFAULT, "Come back later.").also { stage = END_DIALOGUE }
            } else {
                npcl(Chathead.OLD_DEFAULT, "Come back later.").also { stage++ }
            }

            14 -> playerl(Chathead.FRIENDLY, "But... that means I'm stuck here.").also { stage++ }
            15 -> npcl(Chathead.OLD_DEFAULT, "Hmm. I suppose I could make an exception for you this time.").also { stage++ }

            16 -> playerl(Chathead.FRIENDLY, "Thanks a lot!").also { stage++ }
            17 -> {
                end()
                lock(player, 10)
                queueScript(player, 1, QueueStrength.SOFT) { stage: Int ->
                    when (stage) {
                        0 -> {
                            openInterface(player, Components.FADE_TO_BLACK_120)
                            return@queueScript delayScript(player, 3)
                        }

                        1 -> {
                            teleport(player, Location.create(2864, 10133, 0))
                            return@queueScript delayScript(player, 1)
                        }

                        2 -> {
                            unlock(player)
                            closeInterface(player)
                            openInterface(player, Components.FADE_FROM_BLACK_170)
                            return@queueScript stopExecuting(player)
                        }

                        else -> return@queueScript stopExecuting(player)
                    }
                }
            }
        }
    }
}
