package content.region.kandarin.gnome_village.dialogue

import content.data.Quests
import content.global.activity.eviltree.EvilTree
import content.region.kandarin.gnome_village.plugin.SpiritTreeDestination
import content.region.kandarin.gnome_village.plugin.SpiritTreeNetwork
import content.region.kandarin.gnome_village.plugin.SpiritTreePlugin
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.node.entity.npc.NPC
import core.game.node.scenery.Scenery
import core.game.world.GameWorld
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Spirit Tree Dialogue (Travel System).
 */
internal class SpiritTreeDialogue(
    private val tree: Scenery,
    private val source: SpiritTreeDestination,
    private val showIntro: Boolean
) : DialogueFile() {
    // https://youtu.be/SxhdW-443lk?si=k6ajDsZR7c15A1gy&t=160
    private var eventId: Long? = null
    private var saplingTopic = false

    override fun handle(componentID: Int, buttonID: Int) {
        val p = player ?: return
        val canAskAboutEvilTree = GameWorld.settings?.isMembers != false && isQuestComplete(p, Quests.TREE_GNOME_VILLAGE.questName)
        when (stage) {
            0 -> {
                npc = NPC(NPCs.TREEVILLAGE_SMALL_SPIRITTREE_3636)
                if (!showIntro) {
                    stage = 4
                    handle(componentID, buttonID)
                    return
                }
                saplingTopic = false
                if (!canAskAboutEvilTree) {
                    npcl(Chathead.CHILD_NEUTRAL, "You can travel to the trees related to me. Where do you wish to travel, whisperer?")
                    stage = 4
                    return
                }
                val question = when {
                    EvilTree.matureId() != null -> "Do you wish to travel, or are you here to help dispatch the evil tree?"
                    EvilTree.saplingHint() != null -> {
                        saplingTopic = true
                        "Do you wish to travel, or are you interested in the strange sapling?"
                    }
                    else -> "Do you wish to travel, or are you here to ask about the evil tree?"
                }
                npcl(Chathead.CHILD_NEUTRAL, "If you are a friend of the gnome people, you are a friend of mine. $question")
                stage = 1
            }
            1 -> showTopics(
                Topic("Travel.", 2, true),
                Topic(if (saplingTopic) "Strange sapling." else "Evil tree.", 5, true),
                Topic("Nothing.", 3, true),
                title = "What would you like to ask about?",
            )
            2 -> {
                npcl(Chathead.CHILD_NEUTRAL, "You can travel to the trees related to me. Where do you wish to travel, whisperer?")
                stage = 4
            }
            3 -> {
                player("Nothing, thanks.")
                stage = END_DIALOGUE
            }
            4 -> {
                val destinations = SpiritTreeNetwork.destinations(p, source)
                if (destinations.isEmpty()) {
                    end()
                    return
                }
                // A tree restricted to the village hub cannot use 864: its CS2 always lists all ordinary trees.
                if (destinations == listOf(SpiritTreeDestination.VILLAGE)) {
                    showTopics(Topic(SpiritTreeDestination.VILLAGE.label, 10, true),
                        Topic("Nevermind.", END_DIALOGUE, true))
                    return
                }
                end()
                SpiritTreePlugin.openTravelInterface(p, tree, source)
            }
            5 -> {
                if (!canAskAboutEvilTree) {
                    end()
                    return
                }
                eventId = EvilTree.matureId()
                when {
                    eventId != null -> {
                        npcl(Chathead.CHILD_NEUTRAL, "Would you like me to teleport you directly there?")
                        stage = 6
                    }
                    EvilTree.saplingHint() != null -> {
                        npcl(Chathead.CHILD_NEUTRAL, "I can help you to find the strange sapling, but my knowledge outside of the anima mundi is limited.")
                        stage = 11
                    }
                    else -> {
                        val prediction = if (EvilTree.recentlyKilled()) {
                            "There won't be an evil tree for a long time."
                        } else {
                            val minutes = (EvilTree.timeUntilSpawn().coerceAtLeast(0L) + 59_999L) / 60_000L
                            val hours = minutes / 60
                            val remainder = minutes % 60
                            val time = listOfNotNull(
                                if (hours > 0) "$hours ${if (hours == 1L) "hour" else "hours"}" else null,
                                if (remainder > 0 || hours == 0L) "$remainder ${if (remainder == 1L) "minute" else "minutes"}" else null,
                            ).joinToString(" ")
                            "There will be an evil tree in approximately $time."
                        }
                        npcl(Chathead.CHILD_NEUTRAL, "The taint of the evil tree is not currently on the land. $prediction")
                        stage = 12
                    }
                }
            }
            6 -> showTopics(
                Topic("Yes, please.", 7, true),
                Topic("What is this 'evil tree'?", 8, true),
                Topic("I've changed my mind, I want to stay here.", 9, true),
            )
            7 -> {
                val id = eventId
                if (id == null || !canAskAboutEvilTree || !SpiritTreeNetwork.canUse(p, tree, source)) {
                    end()
                    return
                }
                val location = EvilTree.arrival(p, id)
                if (location == null) {
                    end()
                    sendDialogue(p, "I cannot take you there. The tree may have fallen, or you may lack access to the area.")
                    return
                }
                end()
                SpiritTreeNetwork.animateTravel(p, source, location, ordinaryJourney = false) {
                    SpiritTreeNetwork.canUse(p, tree, source) && EvilTree.arrival(p, id) == location
                }
            }
            8 -> {
                val hint = eventId?.let { EvilTree.matureHint(it) }
                if (hint == null) {
                    stage = 5
                    handle(componentID, buttonID)
                } else {
                    npcl(Chathead.CHILD_NEUTRAL, "It is an abomination of nature, which has appeared $hint. You should go there immediately to help out!")
                    stage = 5
                }
            }
            9 -> {
                npcl(Chathead.CHILD_NEUTRAL, "Suit yourself.")
                stage = END_DIALOGUE
            }
            10 -> {
                end()
                SpiritTreeNetwork.travel(p, tree, source, SpiritTreeDestination.VILLAGE)
            }
            11 -> {
                val hint = EvilTree.saplingHint()
                if (hint == null) {
                    stage = 5
                    handle(componentID, buttonID)
                } else {
                    npcl(Chathead.CHILD_NEUTRAL, "It can be found $hint.")
                    stage = END_DIALOGUE
                }
            }
            12 -> {
                if (EvilTree.matureId() != null || EvilTree.saplingHint() != null) {
                    stage = 5
                    handle(componentID, buttonID)
                } else {
                    npcl(Chathead.CHILD_NEUTRAL, "I can help you find the where it will spawn, but my knowledge outside of the anima mundi is limited.")
                    stage = 13
                }
            }
            13 -> {
                if (EvilTree.matureId() != null || EvilTree.saplingHint() != null) {
                    stage = 5
                    handle(componentID, buttonID)
                } else {
                    val hint = EvilTree.upcomingHint()
                    npcl(Chathead.CHILD_NEUTRAL, if (hint == null) "I cannot tell where it will spawn yet." else "It can be found $hint.")
                    stage = 14
                }
            }
            14 -> showTopics(
                Topic("What is the evil tree?", 15, true),
                Topic("Goodbye.", 16, true),
            )
            15 -> {
                npcl(Chathead.CHILD_NEUTRAL, "It is an abomination of nature that must be destroyed as quickly as possible. We do not know where it will appear, but, when it does, you should go to it immediately and help out!")
                stage = END_DIALOGUE
            }
            16 -> {
                npcl(Chathead.CHILD_NEUTRAL, "Goodbye.")
                stage = END_DIALOGUE
            }
            END_DIALOGUE -> end()
            else -> end()
        }
    }
}
