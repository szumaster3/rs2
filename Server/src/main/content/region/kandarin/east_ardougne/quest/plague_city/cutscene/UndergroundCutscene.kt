package content.region.kandarin.east_ardougne.quest.plague_city.cutscene

import content.data.Quests

import core.api.*
import core.game.activity.Cutscene
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.game.world.map.Direction
import core.game.world.map.Location
import shared.consts.Animations
import shared.consts.NPCs
import shared.consts.Vars

/**
 * Represents the Underground cutscene.
 *
 * # Relations
 * - [Plague City][content.region.kandarin.west_ardougne.west.quest.elena.PlagueCity]
 */
class UndergroundCutscene(player: Player) : Cutscene(player) {
    override fun setup() {
        setExit(Location.create(2514, 9740, 0))
        if (player.settings.isRunToggled) {
            player.settings.toggleRun()
        }
        loadRegion(10136)
        addNPC(EDMOND, 18, 13, Direction.SOUTH)
    }

    override fun runStage(stage: Int) {
        when (stage) {
            0 -> {
                fadeToBlack()
                timedUpdate(5)
            }

            1 -> {
                teleport(player, 18, 12)
                timedUpdate(1)
            }

            2 -> {
                fadeFromBlack()
                moveCamera(21, 16)
                rotateCamera(18, 13)
                timedUpdate(4)
            }

            3 -> {
                animate(getNPC(EDMOND)!!, ROPE_PULL)
                animate(player, ROPE_PULL)
                getScenery(base.transform(18, 11, 0))?.let { animateScenery(player, it, 3189) }
                getScenery(base.transform(18, 12, 0))?.let { animateScenery(player, it, 3188) }
                getScenery(base.transform(18, 13, 0))?.let { animateScenery(player, it, 3188) }
                sendChat(player, "1... 2... 3... Pull!")
                timedUpdate(6)
            }

            4 -> {
                setVarbit(player, Vars.VARBIT_QUEST_PLAGUE_CITY_TIED_ROPE_1787, 2, true)
                face(player, getNPC(EDMOND)!!.location)
                timedUpdate(2)
            }

            5 -> {
                dialogueUpdate(
                    EDMOND,
                    Chathead.FRIENDLY,
                    "Once you're in the city look for a man called Jethick, he's an old friend and should help you. Send",
                )
                sendChat(getNPC(EDMOND)!!, "Once you're in the city")
            }

            6 -> {
                sendChat(getNPC(EDMOND)!!, "look for a man called")
                timedUpdate(4)
            }

            7 -> {
                sendChat(getNPC(EDMOND)!!, "Jethick, he's an old friend")
                timedUpdate(4)
            }

            8 -> {
                sendChat(getNPC(EDMOND)!!, "and should help you. Send")
                timedUpdate(4)
            }

            9 -> {
                dialogueUpdate(
                    EDMOND,
                    Chathead.FRIENDLY,
                    "him my regards, I Haven't seen him since before Elena was born.",
                )
                sendChat(getNPC(EDMOND)!!, "him my regards, I haven't")
            }

            10 -> {
                sendChat(getNPC(EDMOND)!!, "seen him since before")
                timedUpdate(4)
            }

            11 -> {
                sendChat(getNPC(EDMOND)!!, "Elena was born.")
                timedUpdate(4)
            }

            12 -> {
                sendChat(player, "Alright, thanks I will.")
                timedUpdate(3)
            }

            13 -> {
                sendPlayerDialogue(player, "Alright, thanks I will.")
                timedUpdate(4)
            }

            14 -> {
                end {
                    setQuestStage(player, Quests.PLAGUE_CITY.questName, 7)
                }
            }
        }
    }

    companion object {
        private const val EDMOND = NPCs.EDMOND_714
        private const val ROPE_PULL = Animations.LIFT_AND_PULL_3187
    }
}
