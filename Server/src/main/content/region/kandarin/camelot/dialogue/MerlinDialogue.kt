package content.region.kandarin.camelot.dialogue

import content.data.Quests

import content.data.GameAttributes
import content.data.RespawnPoint
import content.region.kandarin.camelot.camelot_training_room.MerlinNPC
import content.region.kandarin.camelot.quest.merlins_crystal.dialogue.MerlinDialogueFile
import core.ServerConstants
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Merlin dialogue.
 */
class MerlinDialogue(player: Player? = null) : Dialogue(player) {
    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        // Merlin Crystal: Freeing Merlin: Finishing.
        if (!isQuestComplete(player, Quests.MERLINS_CRYSTAL.questName)) {
            openDialogue(player, MerlinDialogueFile(false))
        } else {
            when (stage) {
                0 -> {
                    val questStage = getQuestStage(player!!, Quests.HOLY_GRAIL.questName)
                    val kwComplete = getAttribute(player, GameAttributes.KW_COMPLETE, false)
                    val hasGrail = player.hasItem(Item(Items.HOLY_GRAIL_19, 1))

                    if (npc is MerlinNPC && (npc as MerlinNPC).session?.player === player) {
                        // Knight Waves training ground: Upon completion of Knight Waves.
                        if (kwComplete) {
                            npc(Chathead.HAPPY, "Well done, young adventurer. You truly are a worthy", "knight.")
                            stage = 100
                        } else {
                            player("Hello.")
                            stage = 203
                        }
                    } else {
                        when {
                            // Knight Waves training ground: after completion.
                            kwComplete -> {
                                npc(Chathead.HAPPY, "Well done, young adventurer. You truly are a worthy", "knight.")
                                stage = 200
                            }

                            // Holy Grail: Post-quest dialogue.
                            isQuestComplete(player, Quests.HOLY_GRAIL.questName) -> {
                                npcl(Chathead.NEUTRAL, "Congratulations, brave knight, on aiding Camelot in so many ways! If we ever require help again, I will make sure to call upon you!")
                                stage = 20
                            }

                            // Holy Grail: Returning to Camelot.
                            questStage >= 50 && hasGrail -> {
                                npcl(Chathead.NEUTRAL, "My magic powers tell me that you have discovered the Grail! Take it to Arthur immediately!")
                                stage = END_DIALOGUE
                            }

                            // Holy Grail: Speaking to Merlin.
                            else -> {
                                playerl(Chathead.NEUTRAL, "Hello. King Arthur has sent me on a quest for the Holy Grail. He thought you could offer some assistance.")
                                stage++
                            }
                        }
                    }
                }
                1 -> npcl(Chathead.NEUTRAL, "Ah yes... the Holy Grail...").also {
                    if (getQuestStage(player!!, Quests.HOLY_GRAIL.questName) == 10) {
                        setQuestStage(player!!, Quests.HOLY_GRAIL.questName, 20)
                    }
                    stage++
                }

                2 -> npcl(Chathead.NEUTRAL, "That is a powerful artefact indeed. Returning it here would help Camelot a lot.").also { stage++ }
                3 -> npcl(Chathead.NEUTRAL, "Due to its nature the Holy Grail is likely to reside in a holy place.").also { stage++ }
                4 -> playerl(Chathead.HALF_ASKING, "Any suggestions?").also { stage++ }
                5 -> npcl(Chathead.NEUTRAL, "I believe there is a holy island somewhere not far away... I'm not entirely sure... I spent too long inside that crystal! Anyway, go and talk to someone over there.").also { stage++ }
                6 -> npcl(Chathead.NEUTRAL, "I suppose you could also try speaking to Sir Galahad?").also { stage++ }
                7 -> npcl(Chathead.NEUTRAL, "He returned from the quest many years after everyone else. He seems to know something about it, but he can only speak about those experiences cryptically.").also { stage++ }
                8 -> showTopics(
                    Topic(Chathead.NEUTRAL, "Thank you for the advice.", END_DIALOGUE),
                    Topic(Chathead.HALF_ASKING, "Where can I find Sir Galahad?", 15),
                )
                15 -> npcl(Chathead.NEUTRAL, "Galahad now lives a life of religious contemplation. He lives somewhere west of McGrubor's Wood I think.").also { stage = END_DIALOGUE }
                20 -> playerl(Chathead.NEUTRAL, "Thanks!").also { stage = END_DIALOGUE }
                100 -> {
                    end()
                    sendDialogueLines(player!!, "You receive access to the prayers Chivalry and Piety and 20,000", "XP in your Hitpoints, Strength, Attack, and Defence skills. You may", "also speak to Merlin to set your respawn point to Camelot.")
                    stage = END_DIALOGUE
                }
                // Changing the Respawn point.
                200 -> if (player.getRespawnLocation() == ServerConstants.HOME_LOCATION) {
                    playerl(Chathead.HALF_ASKING, "I was wondering, can I change my respawn point to Camelot?").also { stage++ }
                } else {
                    playerl(Chathead.HALF_ASKING, "Can I change my respawn point back to Lumbridge?").also {
                        stage = 202
                    }
                }

                201 -> {
                    npcl(Chathead.NEUTRAL, "You have chosen...sensibly")
                    sendMessage(player, "Merlin set your respawn point to Camelot.")
                    player.setRespawnLocation(RespawnPoint.CAMELOT)
                    stage = END_DIALOGUE
                }

                202 -> {
                    npcl(Chathead.NEUTRAL, "You have chosen...sensibly")
                    sendMessage(player, "Merlin set your respawn point back to Lumbridge.")
                    player.setRespawnLocation(RespawnPoint.LUMBRIDGE)
                    stage = END_DIALOGUE
                }

                203 -> npcl(Chathead.NEUTRAL, "Excuse me for rushing off like this, but I must get back to my workroom.").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.MERLIN_213, NPCs.MERLIN_249)
}
