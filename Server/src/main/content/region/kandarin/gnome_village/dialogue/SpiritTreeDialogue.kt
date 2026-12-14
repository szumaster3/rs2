package content.region.kandarin.gnome_village.dialogue

import content.data.Quests
import content.global.activity.eviltree.EvilTree
import content.region.kandarin.gnome_village.plugin.SpiritTreeDestination
import content.region.kandarin.gnome_village.plugin.SpiritTreeNetwork
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.FaceAnim
import core.game.dialogue.Topic
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.tools.END_DIALOGUE
import shared.consts.Animations
import shared.consts.NPCs
import shared.consts.Graphics as Gfx

/**
 * Spirit Tree Dialogue (Travel System).
 */
internal class SpiritTreeDialogue(
    private val tree: Scenery,
    private val source: SpiritTreeDestination,
    private val showIntro: Boolean
) : DialogueFile() {

    private var page = 0
    private var eventId: Long? = null

    override fun handle(componentID: Int, buttonID: Int) {
        val p = player ?: return
        when (stage) {
            0 -> {
                npc = NPC(NPCs.TREEVILLAGE_SMALL_SPIRITTREE_3636)
                if (showIntro) {
                    val greeting = when {
                        !canAskAboutEvilTree() -> "Where do you wish to travel, whisperer?"
                        EvilTree.matureId() != null -> "Do you wish to travel, or are you here to help dispatch the evil tree?"
                        EvilTree.hasSapling() -> "Do you wish to travel, or are you interested in the strange sapling?"
                        else -> "If you are a friend of the gnome people, you are a friend of mine. Do you wish to travel, or do you wish to ask about the evil tree?"
                    }
                    npcl(FaceAnim.CHILD_NEUTRAL, greeting)
                    stage = 1
                } else {
                    showDestinations()
                }
            }
            1 -> {
                if (canAskAboutEvilTree()) {
                    showTopics(Topic("Travel.", 4, true), Topic("Evil tree.", 5, true),
                        Topic("Nothing.", END_DIALOGUE, true))
                } else showDestinations()
            }
            4 -> showDestinations()
            5, 9 -> discussEvilTree()
            6 -> showTopics(
                Topic("Yes please.", 7, true),
                Topic("What is this 'evil tree'?", 8, true),
                Topic("I've changed my mind, I want to stay here.", END_DIALOGUE, true),
            )
            7 -> travelToEvilTree(p)
            8 -> {
                npcl(FaceAnim.CHILD_NEUTRAL, "An evil tree threatens the land. Chop its trunk or cut its roots for kindling and light fires at its base. You may help with two trees a day.")
                stage = 5
            }
            2 -> {
                page++
                showDestinations()
            }
            3 -> {
                page = (page - 1).coerceAtLeast(0)
                showDestinations()
            }
            END_DIALOGUE -> end()
            else -> {
                val destination = SpiritTreeDestination.values().getOrNull(stage - DESTINATION_STAGE)
                if (destination == null || destination !in SpiritTreeNetwork.destinations(p, source)) {
                    end()
                    return
                }
                travel(destination)
            }
        }
    }

    private fun canAskAboutEvilTree(): Boolean {
        val p = player ?: return false
        return GameWorld.settings?.isMembers != false && isQuestComplete(p, Quests.TREE_GNOME_VILLAGE.questName)
    }

    private fun discussEvilTree() {
        if (!canAskAboutEvilTree()) {
            end()
            return
        }
        eventId = EvilTree.matureId()
        val hint = EvilTree.saplingHint()
        when {
            eventId != null -> {
                npcl(FaceAnim.CHILD_NEUTRAL, "Would you like me to teleport you directly there?")
                stage = 6
            }
            hint == null -> {
                npcl(FaceAnim.CHILD_NEUTRAL, waitingMessage(EvilTree.timeUntilSpawn()))
                stage = END_DIALOGUE
            }
            stage == 9 -> {
                npcl(FaceAnim.CHILD_NEUTRAL, "It can be found $hint.")
                stage = END_DIALOGUE
            }
            else -> {
                npcl(FaceAnim.CHILD_NEUTRAL, "I can help you find the sapling, but my knowledge of your human geography is limited.")
                stage = 9
            }
        }
    }

    private fun showDestinations() {
        val p = player ?: return
        val destinations = SpiritTreeNetwork.destinations(p, source)
        if (destinations.isEmpty()) {
            end()
            return
        }
        val pages = destinations.chunked(PAGE_SIZE)
        page = page.coerceIn(pages.indices)
        val topics = pages[page].map { Topic(it.label, DESTINATION_STAGE + it.ordinal, true) }.toMutableList()
        if (page > 0) topics.add(Topic("Previous destinations", 3, true))
        if (page < pages.lastIndex) topics.add(Topic("More destinations", 2, true))
        if (topics.size < 5) topics.add(Topic("Nevermind.", END_DIALOGUE, true))
        showTopics(*topics.toTypedArray())
    }

    private fun travelToEvilTree(p: Player) {
        val id = eventId
        if (id == null || !canAskAboutEvilTree() || !isWithinReach(p, tree) || !SpiritTreeNetwork.canDepart(p, source)) {
            end()
            return
        }
        val location = EvilTree.arrival(p, id)
        if (location == null) {
            end()
            sendDialogue(p, "I cannot take you there. The tree may have fallen, or you may lack access to the area.")
            return
        }
        animateTravel(p, location, ordinaryJourney = false) {
            SpiritTreeNetwork.canDepart(p, source) && EvilTree.arrival(p, id) == location
        }
    }

    private fun travel(destination: SpiritTreeDestination) {
        val p = player ?: return
        if (!isWithinReach(p, tree)) {
            end()
            return
        }
        val location = SpiritTreeNetwork.arrival(destination)
        if (location == null) {
            end()
            sendDialogue(p, "The spirit tree cannot take you there at the moment.")
            return
        }
        animateTravel(p, location, ordinaryJourney = true) {
            destination in SpiritTreeNetwork.destinations(p, source)
        }
    }

    private fun animateTravel(p: Player, location: Location, ordinaryJourney: Boolean, stillAvailable: () -> Boolean) {
        val start = Location(p.location.x, p.location.y, p.location.z)
        end()
        p.lock(8)
        submitWorldPulse(object : Pulse(1, p) {
            var count = 0
            override fun pulse(): Boolean {
                when (count++) {
                    0 -> visualize(p, Animation(Animations.POG_PLAYER_ORGANIC_TELEPORT_7082),
                        Graphics(Gfx.POG_ORGANIC_TELEPORT_SPOTANIM_1228))
                    3 -> {
                        if (p.location != start) return true
                        if (!stillAvailable()) {
                            sendMessage(p, "The spirit tree can no longer take you there.")
                            return true
                        }
                        teleport(p, location)
                    }
                    5 -> {
                        if (p.location == location) {
                            visualize(p, Animation(Animations.POG_PLAYER_ORGANIC_TELEPORT_REVERSED_7084),
                                Graphics(Gfx.POG_ORGANIC_TELEPORT_SPOTANIM_REVERSED_1229))
                            p.face(null)
                            if (ordinaryJourney && source == SpiritTreeDestination.GRAND_EXCHANGE) {
                                finishDiaryTask(p, DiaryType.VARROCK, 1, 5)
                            }
                        }
                        return true
                    }
                }
                return false
            }
        })
    }

    companion object {
        private const val PAGE_SIZE = 3
        private const val DESTINATION_STAGE = 10

        fun waitingMessage(remainingMs: Long): String {
            val prediction = when {
                remainingMs > 60 * 60_000L -> "There won't be another evil tree for over an hour."
                remainingMs > 30 * 60_000L -> "There won't be another evil tree for over half an hour."
                remainingMs > 15 * 60_000L -> "There will be another evil tree in just under half an hour."
                remainingMs > 4 * 60_000L -> "There will be another evil tree in less than 15 minutes."
                else -> "Another strange sapling is about to sprout."
            }
            return "The taint of the evil tree is not currently on the land. $prediction"
        }
    }
}
